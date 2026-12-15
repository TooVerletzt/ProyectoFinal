package modelo;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** Acceso a PostgreSQL mediante consultas parametrizadas. */
public final class AccesoDatos implements AutoCloseable {
    private Connection conexion;

    public void conectar() throws ClassNotFoundException, SQLException {
        Class.forName("org.postgresql.Driver");
        conexion = DriverManager.getConnection(
                System.getenv("SOFTW_DB_URL"),
                System.getenv("SOFTW_DB_USER"),
                System.getenv("SOFTW_DB_PASSWORD"));
    }

    public void desconectar() throws SQLException {
        close();
    }

    @Override
    public void close() throws SQLException {
        if (conexion != null) {
            conexion.close();
        }
    }

    static AccesoDatos abrir() throws ClassNotFoundException, SQLException {
        AccesoDatos datos = new AccesoDatos();
        datos.conectar();
        return datos;
    }

    @FunctionalInterface
    public interface LectorResultado<T> {
        T leer(ResultSet resultado) throws SQLException;
    }

    public <T> T consultarPreparado(String sql, LectorResultado<T> lector, Object... parametros)
            throws SQLException {
        try (PreparedStatement consulta = conexion.prepareStatement(sql)) {
            asignarParametros(consulta, parametros);
            try (ResultSet resultado = consulta.executeQuery()) {
                return lector.leer(resultado);
            }
        }
    }

    int actualizarPreparado(String sql, Object... parametros) throws SQLException {
        try (PreparedStatement consulta = conexion.prepareStatement(sql)) {
            asignarParametros(consulta, parametros);
            return consulta.executeUpdate();
        }
    }

    private static void asignarParametros(PreparedStatement consulta, Object[] parametros)
            throws SQLException {
        for (int i = 0; i < parametros.length; i++) {
            consulta.setObject(i + 1, parametros[i]);
        }
    }

    @FunctionalInterface
    interface Operacion {
        int ejecutar(AccesoDatos datos) throws SQLException;
    }

    static int enTransaccion(Operacion operacion) throws ClassNotFoundException, SQLException {
        try (AccesoDatos datos = abrir()) {
            datos.conexion.setAutoCommit(false);
            try {
                int afectadas = operacion.ejecutar(datos);
                datos.conexion.commit();
                return afectadas;
            } catch (SQLException | RuntimeException fallo) {
                try {
                    datos.conexion.rollback();
                } catch (SQLException falloDeReversion) {
                    fallo.addSuppressed(falloDeReversion);
                }
                throw fallo;
            }
        }
    }
}
