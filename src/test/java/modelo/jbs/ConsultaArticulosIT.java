package modelo.jbs;

import java.util.Arrays;
import java.util.List;
import modelo.Articulo;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pruebas.PostgresTemporal;
import pruebas.Serializacion;

import static org.junit.jupiter.api.Assertions.*;

class ConsultaArticulosIT {
    private final ConsultaArticulos vista = new ConsultaArticulos();

    @BeforeAll
    static void verificarEntorno() throws Exception {
        PostgresTemporal.verificar();
    }

    @BeforeEach
    void iniciarVista() {
        vista.inicializar();
        assertFalse(vista.isErrorCarga());
    }

    @Test
    void cargaOpcionesYPrimeraPaginaDesdePostgres() {
        assertEquals(12, vista.getTotalResultados());
        assertEquals(3, vista.getTotalPaginas());
        assertEquals(1, vista.getPaginaActual());
        assertEquals(List.of("Marca QA", "Marca QB", "Marca QC"), vista.getMarcas());
        assertTrue(vista.getCategorias().contains("Edición"));
        assertFalse(vista.isHayAnterior());
        assertTrue(vista.isHaySiguiente());
        assertFalse(vista.isSinResultados());
        assertEquals(5, vista.getLista().length);
    }

    @Test
    void respetaLosLimitesLaPaginaFinalYElRetorno() {
        vista.anterior();
        assertEquals(1, vista.getPaginaActual());
        vista.siguiente();
        assertTrue(vista.isHayAnterior());
        assertEquals(2, vista.getPaginaActual());
        vista.siguiente();
        vista.siguiente();
        assertEquals(3, vista.getPaginaActual());
        assertEquals(List.of("QA00011", "QA00012"), claves(vista));
        assertFalse(vista.isHaySiguiente());
        vista.anterior();
        assertEquals(2, vista.getPaginaActual());
        assertEquals("QA00006", vista.getLista()[0].getClave());
    }

    @Test
    void filtrarReiniciaLaPaginaYLimpiarRecuperaElCatalogo() {
        vista.siguiente();
        assertEquals(2, vista.getPaginaActual());
        vista.setBusqueda("editor");
        vista.setMarca("Marca QA");
        vista.setCategoria("Edición");
        vista.setTamPagina(10);
        vista.buscar();

        assertEquals(1, vista.getPaginaActual());
        assertEquals(List.of("QA00001", "QA00010"), claves(vista));
        assertFalse(vista.isHaySiguiente());
        vista.limpiar();
        assertEquals("", vista.getBusqueda());
        assertEquals("", vista.getMarca());
        assertEquals("", vista.getCategoria());
        assertEquals(5, vista.getTamPagina());
        assertEquals(1, vista.getPaginaActual());
        assertEquals(12, vista.getTotalResultados());
    }

    @Test
    void ceroCoincidenciasOcultaControlesDePaginacion() {
        vista.setBusqueda("sin coincidencias");
        vista.buscar();
        assertTrue(vista.isSinResultados());
        assertFalse(vista.isErrorCarga());
        assertEquals(0, vista.getPaginaActual());
        assertEquals(0, vista.getTotalPaginas());
        assertFalse(vista.isHayAnterior());
        assertFalse(vista.isHaySiguiente());
    }

    @Test
    void laVistaSerializadaPuedeVolverAPaginarConLosFiltrosAplicados() throws Exception {
        vista.setMarca("Marca QA");
        vista.buscar();
        vista.siguiente();
        assertEquals(2, vista.getPaginaActual());
        var copia = Serializacion.copiar(vista, ConsultaArticulos.class);
        assertEquals(List.of("QA00010"), claves(copia));
        assertEquals("Marca QA", copia.getMarca());

        copia.anterior();
        assertEquals(1, copia.getPaginaActual());
        assertEquals(List.of("QA00001", "QA00002", "QA00004", "QA00006", "QA00008"), claves(copia));
        assertEquals(6, copia.getTotalResultados());
    }

    @Test
    void unaConsultaBloqueadaInformaElErrorYPermiteReintentar() throws Exception {
        vista.siguiente();
        assertEquals(2, vista.getPaginaActual());

        try (var conexion = PostgresTemporal.conectar();
             var sentencia = conexion.createStatement()) {
            conexion.setAutoCommit(false);
            sentencia.execute("LOCK TABLE articulo IN ACCESS EXCLUSIVE MODE");
            vista.buscar();
            assertTrue(vista.isErrorCarga());
            assertEquals(0, vista.getPaginaActual());
            assertEquals(0, vista.getTotalResultados());
            assertEquals(0, vista.getLista().length);
            assertFalse(vista.isSinResultados());
            assertFalse(vista.isHayAnterior());
            assertFalse(vista.isHaySiguiente());
            conexion.rollback();
        }

        vista.buscar();
        assertFalse(vista.isErrorCarga());
        assertEquals(1, vista.getPaginaActual());
        assertEquals(12, vista.getTotalResultados());
    }

    @Test
    void unFalloAlCargarOpcionesDejaLaVistaEnEstadoDeError() throws Exception {
        var nuevaVista = new ConsultaArticulos();
        try (var conexion = PostgresTemporal.conectar();
             var sentencia = conexion.createStatement()) {
            conexion.setAutoCommit(false);
            sentencia.execute("LOCK TABLE articulo IN ACCESS EXCLUSIVE MODE");
            nuevaVista.inicializar();
            assertTrue(nuevaVista.isErrorCarga());
            assertTrue(nuevaVista.getMarcas().isEmpty());
            assertTrue(nuevaVista.getCategorias().isEmpty());
            conexion.rollback();
        }

        nuevaVista.inicializar();
        assertFalse(nuevaVista.isErrorCarga());
        assertEquals(12, nuevaVista.getTotalResultados());
        assertEquals(3, nuevaVista.getMarcas().size());
    }

    private static List<String> claves(ConsultaArticulos pagina) {
        return Arrays.stream(pagina.getLista()).map(Articulo::getClave).toList();
    }
}
