package modelo;

import java.time.LocalDate;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import pruebas.PostgresTemporal;

import static org.junit.jupiter.api.Assertions.*;

class ArticuloIT {
    private static final String CLAVE = "QAW0001";
    private final CatalogoRepositorio repo = new CatalogoRepositorio();

    @BeforeAll
    static void verificarEntorno() throws Exception {
        PostgresTemporal.verificar();
    }

    @AfterEach
    void retirarFilaMutadaDeLaBaseTemporal() throws Exception {
        try (var conexion = PostgresTemporal.conectar();
             var consulta = conexion.prepareStatement("DELETE FROM articulo WHERE clave = ?")) {
            consulta.setString(1, CLAVE);
            consulta.executeUpdate();
        }
    }

    @Test
    void altaEsVisibleEnAmbasConsultasYGuardaUnaFechaBisiesta() throws Exception {
        Articulo nuevo = insertarArticulo();
        assertEquals(1, repo.buscar(CLAVE, "", "", 1, 5).total());
        Articulo guardado = buscarArticulo();
        assertEquals(nuevo.getNombre(), guardado.getNombre());
        assertEquals(LocalDate.of(2024, 2, 29), guardado.getFechaSalida());
        assertEquals(nuevo.getFechaSalida(), consultarFila().fecha());
        assertEquals(CLAVE, guardado.getImagen());
        assertEquals(0, consultarFila().baja());
    }

    @Test
    void modificarDatosSinEditarFechaConservaLaFechaOriginal() throws Exception {
        insertarArticulo();
        Articulo articulo = buscarArticulo();
        articulo.setNombre("Editor persistente editado");
        articulo.setExistencia(17);
        assertEquals(1, articulo.modificar());

        Articulo guardado = buscarArticulo();
        assertEquals("Editor persistente editado", guardado.getNombre());
        assertEquals(17, guardado.getExistencia());
        assertEquals(LocalDate.of(2024, 2, 29), consultarFila().fecha());
        assertEquals(0, consultarFila().baja());
    }

    @Test
    void modificarFechaPersisteElCambioEntreFinEInicioDeAnio() throws Exception {
        insertarArticulo();
        Articulo articulo = buscarArticulo();
        for (LocalDate fecha : new LocalDate[]{LocalDate.of(2025, 12, 31), LocalDate.of(2026, 1, 1)}) {
            articulo.setFechaSalida(fecha);
            assertEquals(1, articulo.modificar());
            assertEquals(fecha, consultarFila().fecha());
            assertEquals(fecha, buscarArticulo().getFechaSalida());
        }
    }

    @Test
    void bajaLogicaConservaLaFilaYLaExcluyeDeLasConsultasActivas() throws Exception {
        insertarArticulo();
        Articulo articulo = buscarArticulo();
        assertEquals(1, articulo.eliminar());

        assertEquals(new Fila(LocalDate.of(2024, 2, 29), 1), consultarFila());
        assertEquals(0, repo.buscar(CLAVE, "", "", 1, 5).total());
        assertFalse(articulo.buscar());
        assertEquals(12, articulo.buscarTodos().length);
    }

    @Test
    void altaEdicionYLecturaConservanCaracteresLiterales() throws Exception {
        Articulo nuevo = prepararArticulo();
        nuevo.setNombre("Edición d'Ávila 50%_Pro");
        nuevo.setMarca("Taller O'Connor");
        nuevo.setDescripcion("Guía \"rápida\"; versión de prueba");
        assertEquals(1, nuevo.insertar());

        Articulo guardado = buscarArticulo();
        assertEquals(nuevo.getNombre(), guardado.getNombre());
        assertEquals(nuevo.getMarca(), guardado.getMarca());
        assertEquals(nuevo.getDescripcion(), guardado.getDescripcion());

        guardado.setDescripcion("Manual d'Ávila; \"segunda edición\"");
        guardado.setRequisitosSW("Complemento O'Connor");
        assertEquals(1, guardado.modificar());
        Articulo publicado = repo.buscar("d'Ávila", nuevo.getMarca(), nuevo.getTipo(), 1, 5).articulos()[0];
        assertEquals(guardado.getDescripcion(), publicado.getDescripcion());
        assertEquals(guardado.getRequisitosSW(), publicado.getRequisitosSW());
        assertEquals(guardado.getDescripcion(), buscarArticulo().getDescripcion());
    }

    @Test
    void unaClaveConPuntuacionNoModificaNiEliminaOtroArticulo() throws Exception {
        Articulo nuevo = insertarArticulo();
        Articulo inexistente = buscarArticulo();
        inexistente.setClave("QAW'001");
        inexistente.setNombre("Nombre que no debe guardarse");
        assertFalse(inexistente.buscar());
        assertEquals(0, inexistente.modificar());
        assertEquals(0, inexistente.eliminar());
        assertEquals(nuevo.getNombre(), buscarArticulo().getNombre());
        assertEquals(0, consultarFila().baja());
    }

    @Test
    void elAltaDuplicadaConservaElArticuloAnterior() throws Exception {
        Articulo primero = insertarArticulo();
        Articulo duplicado = prepararArticulo();
        duplicado.setNombre("Nombre duplicado");
        var error = assertThrows(java.sql.SQLException.class, duplicado::insertar);
        assertEquals("23505", error.getSQLState());
        assertEquals(primero.getNombre(), buscarArticulo().getNombre());
        assertEquals(1, repo.buscar(CLAVE, "", "", 1, 5).total());
    }

    private Articulo insertarArticulo() throws Exception {
        Articulo articulo = prepararArticulo();
        assertEquals(1, articulo.insertar());
        return articulo;
    }

    private Articulo prepararArticulo() {
        Articulo articulo = new Articulo();
        articulo.setClave(CLAVE);
        articulo.setNombre("Editor persistente");
        articulo.setMarca("Marca QA");
        articulo.setTipo("Edición");
        articulo.setPrecio(225.5f);
        articulo.setExistencia(8);
        articulo.setFechaSalida(LocalDate.of(2024, 2, 29));
        articulo.setRequisitosHW("4 GB RAM");
        articulo.setRequisitosSW("Linux");
        articulo.setDescripcion("Alta de prueba");
        return articulo;
    }

    private Articulo buscarArticulo() throws Exception {
        Articulo articulo = new Articulo();
        articulo.setClave(CLAVE);
        assertTrue(articulo.buscar());
        return articulo;
    }

    private Fila consultarFila() throws Exception {
        try (var conexion = PostgresTemporal.conectar();
             var consulta = conexion.prepareStatement(
                     "SELECT fechasalida, bajalogica FROM articulo WHERE clave = ?")) {
            consulta.setString(1, CLAVE);
            try (var resultado = consulta.executeQuery()) {
                assertTrue(resultado.next());
                return new Fila(resultado.getObject(1, LocalDate.class), resultado.getInt(2));
            }
        }
    }

    private record Fila(LocalDate fecha, int baja) {
    }
}
