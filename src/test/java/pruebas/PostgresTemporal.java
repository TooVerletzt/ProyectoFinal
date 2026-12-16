package pruebas;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;

public final class PostgresTemporal {
    private PostgresTemporal() {
    }

    public static void verificar() throws SQLException {
        String base = System.getenv("SOFTW_IT_BASE");
        String url = System.getenv("SOFTW_DB_URL");
        assertTrue(base != null && base.matches("tiendasw_it_[a-f0-9]{16}"),
                "Ejecute scripts/pruebas-integracion.sh para usar una base temporal.");
        assertTrue(url != null && url.matches("jdbc:postgresql://127\\.0\\.0\\.1:[0-9]+/" + base),
                "La URL debe apuntar a la base temporal local.");

        try (var conexion = conectar();
             var consulta = conexion.createStatement();
             var resultado = consulta.executeQuery("""
                     SELECT current_database(), current_setting('server_version_num')::int,
                            EXISTS (SELECT 1 FROM articulo WHERE clave = 'QA00014' AND bajalogica = 1),
                            (SELECT setting::int FROM pg_settings WHERE name = 'lock_timeout')
                     """)) {
            assertTrue(resultado.next());
            assertEquals(base, resultado.getString(1));
            assertEquals(16, resultado.getInt(2) / 10000, "Se requiere PostgreSQL 16.");
            assertTrue(resultado.getBoolean(3), "Falta la fixture del catálogo.");
            int limiteBloqueo = resultado.getInt(4);
            assertTrue(limiteBloqueo > 0 && limiteBloqueo <= 10_000,
                    "Las pruebas de recuperación requieren un tiempo de espera de bloqueo acotado.");
        }
    }

    public static Connection conectar() throws SQLException {
        return DriverManager.getConnection(System.getenv("SOFTW_DB_URL"),
                System.getenv("SOFTW_DB_USER"), System.getenv("SOFTW_DB_PASSWORD"));
    }
}
