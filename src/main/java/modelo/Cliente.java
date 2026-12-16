package modelo;

import java.sql.SQLException;

public class Cliente extends Usuario {
    private static final long serialVersionUID = 1L;
    private String nombreUsuario;
    private String apellidoP;
    private String apellidoM;
    private String telefonoF;
    private String telefonoC;
    private String correoE;

    private static final int CLIENTE = 1;

    public String getNombreUsuario() { return this.nombreUsuario; }
    public void setNombreUsuario(String nombreUsuario) { this.nombreUsuario = nombreUsuario; }
    public String getApellidoP() { return this.apellidoP; }
    public void setApellidoP(String apellidoP) { this.apellidoP = apellidoP; }
    public String getApellidoM() { return this.apellidoM; }
    public void setApellidoM(String apellidoM) { this.apellidoM = apellidoM; }
    public String getTelefonoF() { return this.telefonoF; }
    public void setTelefonoF(String telefonoF) { this.telefonoF = telefonoF; }
    public String getTelefonoC() { return this.telefonoC; }
    public void setTelefonoC(String telefonoC) { this.telefonoC = telefonoC; }
    public String getCorreoE() { return this.correoE; }
    public void setCorreoE(String correoE) { this.correoE = correoE; }

    @Override
    public boolean buscarCvePwd() throws Exception {
        validarCredenciales();
        String sql = """
                SELECT c.nombreusuario, c.apellidop, c.apellidom, c.telefonof, c.telefonoc, c.correoe
                FROM cliente c JOIN usuario u ON u.clave = c.clave
                WHERE u.clave = ? AND u.psswd = ? AND u.tipo = ?
                """;
        try (AccesoDatos datos = AccesoDatos.abrir()) {
            return datos.consultarPreparado(sql, resultado -> {
                if (!resultado.next()) {
                    return false;
                }
                nombreUsuario = resultado.getString("nombreusuario");
                apellidoP = resultado.getString("apellidop");
                apellidoM = resultado.getString("apellidom");
                telefonoF = resultado.getString("telefonof");
                telefonoC = resultado.getString("telefonoc");
                correoE = resultado.getString("correoe");
                return true;
            }, clave, psswd, CLIENTE);
        }
    }

    @Override
    public int insertar() throws SQLException, ClassNotFoundException {
        validarCredenciales();
        String sql = """
                INSERT INTO cliente (clave, nombreusuario, apellidop, apellidom, telefonof, telefonoc, correoe)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;
        return AccesoDatos.enTransaccion(datos -> {
            int cuentas = insertarCuenta(datos, CLIENTE);
            int clientes = datos.actualizarPreparado(sql, clave, nombreUsuario, apellidoP, apellidoM,
                    telefonoF, telefonoC, correoE);
            if (cuentas != 1 || clientes != 1) {
                throw new SQLException("El alta debe crear una cuenta y un perfil.");
            }
            return cuentas + clientes;
        });
    }
}
