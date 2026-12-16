package modelo.jbs;

import modelo.Cliente;
import modelo.Usuario;
import org.junit.jupiter.api.Test;
import pruebas.Serializacion;

import static org.junit.jupiter.api.Assertions.*;

class IdentificadoTest {
    private final Identificado sesion = new Identificado();

    @Test
    void elVisitanteNoTienePermisos() {
        assertNull(sesion.getUsuario());
        assertFalse(sesion.isIdentificado());
        assertFalse(sesion.isCliente());
        assertFalse(sesion.isAdministrador());
    }

    @Test
    void elUsuarioAdministradorNoEsCliente() {
        Usuario admin = new Usuario();
        sesion.setUsuario(admin);
        assertSame(admin, sesion.getUsuario());
        assertTrue(sesion.isIdentificado());
        assertTrue(sesion.isAdministrador());
        assertFalse(sesion.isCliente());
    }

    @Test
    void elClienteNoTienePermisosAdministrativos() {
        Cliente cliente = new Cliente();
        sesion.setUsuario(cliente);
        assertSame(cliente, sesion.getUsuario());
        assertTrue(sesion.isIdentificado());
        assertTrue(sesion.isCliente());
        assertFalse(sesion.isAdministrador());
    }

    @Test
    void retirarElUsuarioEliminaLosPermisosDeLaSesion() {
        sesion.setUsuario(new Usuario());
        sesion.setUsuario(null);
        assertFalse(sesion.isIdentificado());
        assertFalse(sesion.isCliente());
        assertFalse(sesion.isAdministrador());
    }

    @Test
    void laSesionSerializadaConservaLaIdentidadYElTipoDeUsuario() throws Exception {
        Cliente cliente = new Cliente();
        cliente.setClave("clienteQA");
        sesion.setUsuario(cliente);
        var copia = Serializacion.copiar(sesion, Identificado.class);

        assertEquals("clienteQA", copia.getUsuario().getClave());
        assertTrue(copia.isIdentificado());
        assertTrue(copia.isCliente());
        assertFalse(copia.isAdministrador());
    }
}
