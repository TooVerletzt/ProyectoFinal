package modelo;

import java.time.LocalDate;
import java.util.function.Consumer;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import pruebas.Serializacion;

import static org.junit.jupiter.api.Assertions.*;

class ArticuloTest {
    private final Articulo articulo = new Articulo();

    @Test
    void sinFechaNoSePublicaAunqueTengaExistencias() {
        articulo.setExistencia(5);
        assertFalse(articulo.isPublicado());
        assertFalse(articulo.isDisponible());
    }

    @Test
    void fechaFuturaPermiteApartar() {
        articulo.setFechaSalida(LocalDate.now().plusDays(7));
        articulo.setExistencia(5);
        assertFalse(articulo.isPublicado());
        assertFalse(articulo.isDisponible());
        assertEquals("Apartar", articulo.getMsg());
        assertEquals("cbApartado", articulo.getChk());
    }

    @Test
    void elDiaDeSalidaYaSePuedeAgregarAlCarrito() {
        articulo.setFechaSalida(LocalDate.now());
        articulo.setExistencia(1);
        assertTrue(articulo.isPublicado());
        assertTrue(articulo.isDisponible());
        assertEquals("Agregar al carrito", articulo.getMsg());
        assertEquals("cbCantidad", articulo.getChk());
    }

    @Test
    void publicadoConExistenciaCeroNoEstaDisponible() {
        articulo.setFechaSalida(LocalDate.now().minusDays(1));
        articulo.setExistencia(0);
        assertTrue(articulo.isPublicado());
        assertFalse(articulo.isDisponible());
        assertEquals("Apartar", articulo.getMsg());
    }

    @Test
    void laSesionConservaUnaFechaBisiestaYLosDatosDelArticulo() throws Exception {
        articulo.setClave("QA00001");
        articulo.setNombre("Editor Alfa");
        articulo.setMarca("Marca QA");
        articulo.setFechaSalida(LocalDate.of(2024, 2, 29));
        articulo.setTipo("Edición");
        articulo.setPrecio(350.5f);
        articulo.setExistencia(8);
        articulo.setRequisitosHW("4 GB RAM");
        articulo.setRequisitosSW("Linux");
        articulo.setDescripcion("Dato de prueba");
        articulo.setImagen("QA00001");
        articulo.setBajaLogica(1);

        var copia = Serializacion.copiar(articulo, Articulo.class);
        assertAll(
                () -> assertEquals("QA00001", copia.getClave()),
                () -> assertEquals("Editor Alfa", copia.getNombre()),
                () -> assertEquals("Marca QA", copia.getMarca()),
                () -> assertEquals(LocalDate.of(2024, 2, 29), copia.getFechaSalida()),
                () -> assertEquals("Edición", copia.getTipo()),
                () -> assertEquals(350.5f, copia.getPrecio()),
                () -> assertEquals(8, copia.getExistencia()),
                () -> assertEquals("4 GB RAM", copia.getRequisitosHW()),
                () -> assertEquals("Linux", copia.getRequisitosSW()),
                () -> assertEquals("Dato de prueba", copia.getDescripcion()),
                () -> assertEquals("QA00001", copia.getImagen()),
                () -> assertEquals(1, copia.getBajaLogica()));
    }

    @Test
    void buscarYEliminarRechazanClaveVaciaAntesDeConectar() {
        articulo.setClave("");
        assertTrue(assertThrows(Exception.class, articulo::buscar).getMessage().contains("clave"));
        assertTrue(assertThrows(Exception.class, articulo::eliminar).getMessage().contains("faltan datos"));
    }

    @Test
    void guardarRechazaDatosIncompletosAntesDeConectar() {
        articulo.setClave("QA00001");
        articulo.setNombre("Editor Alfa");
        articulo.setMarca("Marca QA");
        assertTrue(assertThrows(Exception.class, articulo::insertar).getMessage().contains("faltan datos"));
        assertTrue(assertThrows(Exception.class, articulo::modificar).getMessage().contains("faltan datos"));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("camposInvalidos")
    void altaYEdicionValidanCamposObligatorios(String campo, Consumer<Articulo> quitarValor) {
        completarArticulo();
        quitarValor.accept(articulo);
        assertTrue(assertThrows(Exception.class, articulo::insertar).getMessage().contains("faltan datos"));
        assertTrue(assertThrows(Exception.class, articulo::modificar).getMessage().contains("faltan datos"));
    }

    private static Stream<Arguments> camposInvalidos() {
        return Stream.of(
                invalido("nombre ausente", a -> a.setNombre(null)),
                invalido("marca vacía", a -> a.setMarca("")),
                invalido("fecha ausente", a -> a.setFechaSalida(null)),
                invalido("categoría vacía", a -> a.setTipo("")),
                invalido("precio cero", a -> a.setPrecio(0)),
                invalido("requisitos de hardware vacíos", a -> a.setRequisitosHW("")),
                invalido("requisitos de software vacíos", a -> a.setRequisitosSW("")),
                invalido("descripción vacía", a -> a.setDescripcion("")));
    }

    private static Arguments invalido(String nombre, Consumer<Articulo> quitarValor) {
        return Arguments.of(nombre, quitarValor);
    }

    @Test
    void altaRechazaEstadoDeBajaFueraDelRango() {
        completarArticulo();
        articulo.setBajaLogica(2);
        assertTrue(assertThrows(Exception.class, articulo::insertar).getMessage().contains("faltan datos"));
    }

    @Test
    void modificarRechazaExistenciaCeroSegunLaReglaActual() {
        completarArticulo();
        articulo.setExistencia(0);
        assertTrue(assertThrows(Exception.class, articulo::modificar).getMessage().contains("faltan datos"));
    }

    private void completarArticulo() {
        articulo.setClave("QA00001");
        articulo.setNombre("Editor Alfa");
        articulo.setMarca("Marca QA");
        articulo.setTipo("Edición");
        articulo.setFechaSalida(LocalDate.of(2024, 2, 29));
        articulo.setPrecio(350.5f);
        articulo.setExistencia(8);
        articulo.setRequisitosHW("4 GB RAM");
        articulo.setRequisitosSW("Linux");
        articulo.setDescripcion("Dato de prueba");
        articulo.setImagen("QA00001");
    }
}
