package modelo.validadores;

import java.time.LocalDate;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.validator.ValidatorException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class ValidadoresTest {
    @ParameterizedTest
    @ValueSource(strings = {"aZ9", "abcdefghijABCDEFGHIJ"})
    void nombreAceptaLosLimitesAlfanumericos(String nombre) {
        assertDoesNotThrow(() -> new ValidarUsuarioNombre().validate(null, null, nombre));
    }

    @ParameterizedTest
    @ValueSource(strings = {"ab", "abcdefghijABCDEFGHIJ0", "ana maria", "Niño", "abc_"})
    void nombreRechazaLongitudesYCaracteresInvalidos(String nombre) {
        var error = assertThrows(ValidatorException.class,
                () -> new ValidarUsuarioNombre().validate(null, null, nombre));
        assertEquals(FacesMessage.SEVERITY_ERROR, error.getFacesMessage().getSeverity());
        assertEquals("nombre incorrecto", error.getFacesMessage().getSummary());
    }

    @ParameterizedTest
    @ValueSource(strings = {"aZ1bY2", "A1B2C3d4e5f6"})
    void contrasenaAceptaLosLimitesAlfanumericos(String valorFicticio) {
        assertDoesNotThrow(() -> new ValidarUsuarioPsswd().validate(null, null, valorFicticio));
    }

    @ParameterizedTest
    @ValueSource(strings = {"aB1cD", "A1B2C3d4e5f6g", "aB1 cd", "aB1#cd"})
    void contrasenaRechazaLongitudesYCaracteresInvalidos(String valorFicticio) {
        var error = assertThrows(ValidatorException.class,
                () -> new ValidarUsuarioPsswd().validate(null, null, valorFicticio));
        assertEquals(FacesMessage.SEVERITY_ERROR, error.getFacesMessage().getSeverity());
        assertEquals("contraseña incorrecta", error.getFacesMessage().getSummary());
    }

    @Test
    void fechaAdmiteElDiaBisiestoYLosAniosExtremos() {
        var validador = new ValidarFechaSalida();
        assertDoesNotThrow(() -> validador.validate(null, null, LocalDate.of(2024, 2, 29)));
        assertDoesNotThrow(() -> validador.validate(null, null, LocalDate.of(1, 1, 1)));
        assertDoesNotThrow(() -> validador.validate(null, null, LocalDate.of(9999, 12, 31)));
    }

    @Test
    void fechaNulaQuedaACargoDelCampoObligatorioDeFaces() {
        assertDoesNotThrow(() -> new ValidarFechaSalida().validate(null, null, null));
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 10000})
    void fechaRechazaAniosFueraDelRango(int anio) {
        var error = assertThrows(ValidatorException.class,
                () -> new ValidarFechaSalida().validate(null, null, LocalDate.of(anio, 1, 1)));
        assertEquals(FacesMessage.SEVERITY_ERROR, error.getFacesMessage().getSeverity());
        assertEquals("Ingrese un año entre 0001 y 9999.", error.getFacesMessage().getSummary());
    }
}
