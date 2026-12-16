package modelo;

import java.io.Serializable;
import java.sql.SQLException;

public class Usuario implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final int ADMINISTRADOR = 0;
    protected String clave;
    protected String psswd;

    public void setClave(String clave) { this.clave = clave; }
    public String getClave() { return this.clave; }
    public void setPsswd(String psswd) { this.psswd = psswd; }
    public String getPsswd() { return this.psswd; }

    public boolean buscarCvePwd() throws Exception {
        validarCredenciales();
        try (AccesoDatos datos = AccesoDatos.abrir()) {
            return datos.consultarPreparado(
                    "SELECT 1 FROM usuario WHERE clave = ? AND psswd = ? AND tipo = ?",
                    resultado -> resultado.next(), clave, psswd, ADMINISTRADOR);
        }
    }

    public int insertar() throws Exception {
        validarCredenciales();
        try (AccesoDatos datos = AccesoDatos.abrir()) {
            return insertarCuenta(datos, ADMINISTRADOR);
        }
    }

    final void validarCredenciales() {
        if (clave == null || clave.isEmpty() || psswd == null || psswd.isEmpty()) {
            throw new IllegalArgumentException("Falta indicar clave o contraseña.");
        }
    }

    final int insertarCuenta(AccesoDatos datos, int tipo) throws SQLException {
        return datos.actualizarPreparado("INSERT INTO usuario (clave, psswd, tipo) VALUES (?, ?, ?)",
                clave, psswd, tipo);
    }
}
