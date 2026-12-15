package modelo.jbs;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import pruebas.Serializacion;

import static org.junit.jupiter.api.Assertions.*;

class ConsultaArticulosTest {
    private final ConsultaArticulos consulta = new ConsultaArticulos();

    @Test
    void unaVistaNuevaTieneCatalogoVacioYPaginacionInactiva() {
        assertEquals(5, consulta.getTamPagina());
        assertEquals(0, consulta.getTotalResultados());
        assertEquals(0, consulta.getPaginaActual());
        assertEquals(0, consulta.getTotalPaginas());
        assertEquals(0, consulta.getLista().length);
        assertTrue(consulta.isSinResultados());
        assertFalse(consulta.isErrorCarga());
        assertFalse(consulta.isHayAnterior());
        assertFalse(consulta.isHaySiguiente());
    }

    @Test
    void losBotonesEnLosLimitesNoCambianUnaVistaSinResultados() {
        assertNull(consulta.anterior());
        assertNull(consulta.siguiente());
        assertEquals(0, consulta.getPaginaActual());
        assertEquals(0, consulta.getTotalPaginas());
        assertFalse(consulta.isErrorCarga());
    }

    @ParameterizedTest
    @ValueSource(ints = {5, 10, 20})
    void admiteLosTamanosOfrecidosPorLaVista(int tamano) {
        consulta.setTamPagina(tamano);
        assertEquals(tamano, consulta.getTamPagina());
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 6, 100})
    void unTamanoInvalidoConservaElTamanoAnterior(int tamano) {
        consulta.setTamPagina(10);
        consulta.setTamPagina(tamano);
        assertEquals(10, consulta.getTamPagina());
    }

    @Test
    void laVistaSerializadaRetieneLosFiltrosIngresados() throws Exception {
        consulta.setBusqueda("Café & Diseño");
        consulta.setMarca("Marca QA");
        consulta.setCategoria("Edición");
        consulta.setTamPagina(20);
        var copia = Serializacion.copiar(consulta, ConsultaArticulos.class);

        assertEquals("Café & Diseño", copia.getBusqueda());
        assertEquals("Marca QA", copia.getMarca());
        assertEquals("Edición", copia.getCategoria());
        assertEquals(20, copia.getTamPagina());
        assertFalse(copia.isHaySiguiente());
    }
}
