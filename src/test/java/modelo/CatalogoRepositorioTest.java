package modelo;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class CatalogoRepositorioTest {
    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 6, 100, Integer.MAX_VALUE})
    void rechazaTamanosFueraDelContratoAntesDeConectar(int tamano) {
        var repo = new CatalogoRepositorio();
        var error = assertThrows(IllegalArgumentException.class,
                () -> repo.buscar(null, null, null, 1, tamano));
        assertEquals("Tamaño de página no permitido", error.getMessage());
    }
}
