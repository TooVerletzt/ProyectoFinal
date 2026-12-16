package modelo;

import java.sql.SQLException;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import pruebas.PostgresTemporal;

import static org.junit.jupiter.api.Assertions.*;

class AutenticacionRegistroIT {
    private static final String ADMIN = "adminModeloQA";
    private static final String CLIENTE = "clienteModeloQA";
    private static final String CLAVE_LITERAL = "qa'alias;_%";
    private static final String SECRETO_FICTICIO = "Demo9Qa";

    @BeforeAll
    static void verificarEntorno() throws Exception {
        PostgresTemporal.verificar();
    }

    @AfterEach
    void limpiarCuentasTemporales() throws SQLException {
        try (var conexion = PostgresTemporal.conectar();
             var perfil = conexion.prepareStatement("DELETE FROM cliente WHERE clave IN (?, ?, ?)");
             var cuenta = conexion.prepareStatement("DELETE FROM usuario WHERE clave IN (?, ?, ?)")) {
            for (var consulta : new java.sql.PreparedStatement[]{perfil, cuenta}) {
                consulta.setString(1, ADMIN);
                consulta.setString(2, CLIENTE);
                consulta.setString(3, CLAVE_LITERAL);
                consulta.executeUpdate();
            }
        }
    }

    @Test
    void autenticaAdministradorConCoincidenciaExactaDeCredenciales() throws Exception {
        assertEquals(1, credenciales(new Usuario(), ADMIN, SECRETO_FICTICIO).insertar());
        assertTrue(credenciales(new Usuario(), ADMIN, SECRETO_FICTICIO).buscarCvePwd());
        assertFalse(credenciales(new Usuario(), ADMIN, "demo9qa").buscarCvePwd());
        assertFalse(credenciales(new Usuario(), "ausenteQA", SECRETO_FICTICIO).buscarCvePwd());
        assertFalse(credenciales(new Cliente(), ADMIN, SECRETO_FICTICIO).buscarCvePwd());
    }

    @Test
    void registraClienteConPerfilReferenciadoYLoAutenticaSinPrivilegiosAdministrativos() throws Exception {
        Cliente nuevo = nuevoCliente(CLIENTE);
        assertEquals(2, nuevo.insertar());
        verificarPerfil(CLIENTE, nuevo.getNombreUsuario(), nuevo.getApellidoP(), nuevo.getCorreoE());

        Cliente autenticado = credenciales(new Cliente(), CLIENTE, SECRETO_FICTICIO);
        assertTrue(autenticado.buscarCvePwd());
        assertEquals(nuevo.getApellidoM(), autenticado.getApellidoM());
        assertEquals(nuevo.getTelefonoF(), autenticado.getTelefonoF());
        assertNull(autenticado.getTelefonoC());
        assertFalse(credenciales(new Cliente(), CLIENTE, "Otro9Qa").buscarCvePwd());
        assertFalse(credenciales(new Usuario(), CLIENTE, SECRETO_FICTICIO).buscarCvePwd());
    }

    @Test
    void laAutenticacionTrataLaPuntuacionComoParteLiteralDelDato() throws Exception {
        Cliente nuevo = nuevoCliente(CLAVE_LITERAL);
        String secretoLiteral = "QA'9;&_%";
        nuevo.setPsswd(secretoLiteral);
        assertEquals(2, nuevo.insertar());

        assertTrue(credenciales(new Cliente(), CLAVE_LITERAL, secretoLiteral).buscarCvePwd());
        assertFalse(credenciales(new Cliente(), CLAVE_LITERAL, "QA9").buscarCvePwd());
        assertFalse(credenciales(new Cliente(), "qa", secretoLiteral).buscarCvePwd());
        assertFalse(credenciales(new Usuario(), CLAVE_LITERAL, secretoLiteral).buscarCvePwd());
        assertEquals(1, filasDeCuenta(CLAVE_LITERAL));
        verificarPerfil(CLAVE_LITERAL, nuevo.getNombreUsuario(), nuevo.getApellidoP(), nuevo.getCorreoE());
    }

    @Test
    void autenticaAdministradorConPuntuacionLiteralSinCoincidenciasParciales() throws Exception {
        Usuario administrador = credenciales(new Usuario(), CLAVE_LITERAL, "Letra9';%");
        assertEquals(1, administrador.insertar());
        assertTrue(administrador.buscarCvePwd());
        assertFalse(credenciales(new Usuario(), "qa", "Letra9';%").buscarCvePwd());
        assertFalse(credenciales(new Usuario(), CLAVE_LITERAL, "Letra9").buscarCvePwd());
        assertEquals(1, filasDeCuenta(CLAVE_LITERAL));
    }

    @Test
    void unErrorAlGuardarElPerfilRevierteLaCuentaYPermiteReintentar() throws Exception {
        Cliente incompleto = nuevoCliente(CLIENTE);
        incompleto.setCorreoE(null);
        assertEquals("23502", assertThrows(SQLException.class, incompleto::insertar).getSQLState());
        assertEquals(0, filasDeCuenta(CLIENTE));

        Cliente corregido = nuevoCliente(CLIENTE);
        assertEquals(2, corregido.insertar());
        verificarPerfil(CLIENTE, corregido.getNombreUsuario(), corregido.getApellidoP(), corregido.getCorreoE());
    }

    @Test
    void unaCuentaDuplicadaConservaElPerfilYLasCredencialesOriginales() throws Exception {
        Cliente original = nuevoCliente(CLIENTE);
        assertEquals(2, original.insertar());

        Cliente otro = nuevoCliente(CLIENTE);
        otro.setNombreUsuario("Otro");
        otro.setPsswd("Distinta9");
        assertEquals("23505", assertThrows(SQLException.class, otro::insertar).getSQLState());

        assertEquals(1, filasDeCuenta(CLIENTE));
        verificarPerfil(CLIENTE, original.getNombreUsuario(), original.getApellidoP(), original.getCorreoE());
        assertTrue(credenciales(new Cliente(), CLIENTE, SECRETO_FICTICIO).buscarCvePwd());
        assertFalse(credenciales(new Cliente(), CLIENTE, "Distinta9").buscarCvePwd());
    }

    @Test
    void laLlaveForaneaImpideCrearUnPerfilSinCuenta() throws Exception {
        try (var conexion = PostgresTemporal.conectar();
             var consulta = conexion.prepareStatement("""
                     INSERT INTO cliente (clave, nombreusuario, apellidop, apellidom, telefonof, correoe)
                     VALUES (?, 'Nombre QA', 'Apellido', 'Prueba', '0000000000', 'qa@example.test')
                     """)) {
            consulta.setString(1, CLIENTE);
            assertEquals("23503", assertThrows(SQLException.class, consulta::executeUpdate).getSQLState());
        }
        assertEquals(0, filasDeCuenta(CLIENTE));
    }

    private static Cliente nuevoCliente(String clave) {
        Cliente cliente = credenciales(new Cliente(), clave, SECRETO_FICTICIO);
        cliente.setNombreUsuario("María José");
        cliente.setApellidoP("D’Ávila");
        cliente.setApellidoM("O'Connor");
        cliente.setTelefonoF("0000000000");
        cliente.setCorreoE("qa.literal@example.test");
        return cliente;
    }

    private static <T extends Usuario> T credenciales(T usuario, String clave, String secreto) {
        usuario.setClave(clave);
        usuario.setPsswd(secreto);
        return usuario;
    }

    private static long filasDeCuenta(String clave) throws SQLException {
        try (var conexion = PostgresTemporal.conectar();
             var consulta = conexion.prepareStatement("SELECT count(*) FROM usuario WHERE clave = ?")) {
            consulta.setString(1, clave);
            try (var fila = consulta.executeQuery()) {
                assertTrue(fila.next());
                return fila.getLong(1);
            }
        }
    }

    private static void verificarPerfil(String clave, String nombre, String apellido, String correo)
            throws SQLException {
        try (var conexion = PostgresTemporal.conectar();
             var consulta = conexion.prepareStatement("""
                     SELECT u.tipo, c.nombreusuario, c.apellidop, c.correoe
                     FROM usuario u JOIN cliente c ON c.clave = u.clave WHERE u.clave = ?
                     """)) {
            consulta.setString(1, clave);
            try (var fila = consulta.executeQuery()) {
                assertTrue(fila.next());
                assertEquals(1, fila.getInt("tipo"));
                assertEquals(nombre, fila.getString("nombreusuario"));
                assertEquals(apellido, fila.getString("apellidop"));
                assertEquals(correo, fila.getString("correoe"));
                assertFalse(fila.next());
            }
        }
    }
}
