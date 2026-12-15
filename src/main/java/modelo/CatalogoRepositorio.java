package modelo;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CatalogoRepositorio {

    private static final String FILTROS = """
        FROM articulo
        WHERE bajalogica = 0
          AND (
              ? = ''
              OR strpos(lower(clave), lower(?)) > 0
              OR strpos(lower(nombre), lower(?)) > 0
          )
          AND (? = '' OR marca = ?)
          AND (? = '' OR tipo = ?)
        """;

    public record Pagina(
            Articulo[] articulos,
            long total,
            long numero,
            long paginas) {
    }

    public Pagina buscar(
            String texto,
            String marca,
            String categoria,
            long paginaSolicitada,
            int tamPagina) throws Exception {

        if (tamPagina != 5
                && tamPagina != 10
                && tamPagina != 20) {
            throw new IllegalArgumentException(
                    "Tamaño de página no permitido");
        }

        texto = normalizar(texto);
        marca = normalizar(marca);
        categoria = normalizar(categoria);

        AccesoDatos datos = new AccesoDatos();
        datos.conectar();

        try {
            String sqlTotal = "SELECT COUNT(*) " + FILTROS;

            long total = datos.consultarPreparado(
                    sqlTotal,
                    resultado -> {
                        resultado.next();
                        return resultado.getLong(1);
                    },
                    texto, texto, texto,
                    marca, marca,
                    categoria, categoria
            );

            long paginas = total == 0
                    ? 0
                    : 1 + (total - 1) / tamPagina;

            long pagina = Math.max(
                    1,
                    Math.min(
                            paginaSolicitada,
                            Math.max(1, paginas)
                    )
            );

            long desplazamiento =
                    (pagina - 1) * tamPagina;

            String sql = """
                SELECT clave, nombre, marca,
                       fechasalida, tipo, precio,
                       existencia, requisitoshw,
                       requisitossw, descripcion,
                       imagen, bajalogica
                """
                + FILTROS
                + """
                  ORDER BY clave
                  LIMIT ? OFFSET ?
                  """;

            List<Articulo> articulos =
                    datos.consultarPreparado(
                        sql,
                        resultado -> {

                            List<Articulo> lista =
                                    new ArrayList<>();

                            while (resultado.next()) {
                                lista.add(convertir(resultado));
                            }

                            return lista;
                        },
                        texto, texto, texto,
                        marca, marca,
                        categoria, categoria,
                        tamPagina, desplazamiento
                    );

            return new Pagina(
                    articulos.toArray(new Articulo[0]),
                    total,
                    pagina,
                    paginas
            );

        } finally {
            datos.desconectar();
        }
    }

    public List<String> obtenerMarcas() throws Exception {

        return obtenerOpciones("""
            SELECT DISTINCT marca
            FROM articulo
            WHERE bajalogica = 0
            ORDER BY marca
            """);
    }

    public List<String> obtenerCategorias() throws Exception {

        return obtenerOpciones("""
            SELECT DISTINCT tipo
            FROM articulo
            WHERE bajalogica = 0
            ORDER BY tipo
            """);
    }

    private List<String> obtenerOpciones(
            String sql) throws Exception {

        AccesoDatos datos = new AccesoDatos();
        datos.conectar();

        try {
            return datos.consultarPreparado(
                    sql,
                    resultado -> {

                        List<String> opciones =
                                new ArrayList<>();

                        while (resultado.next()) {
                            opciones.add(
                                    resultado.getString(1));
                        }

                        return opciones;
                    }
            );

        } finally {
            datos.desconectar();
        }
    }

    private Articulo convertir(
            ResultSet resultado) throws SQLException {

        Articulo articulo = new Articulo();

        articulo.setClave(resultado.getString("clave"));
        articulo.setNombre(resultado.getString("nombre"));
        articulo.setMarca(resultado.getString("marca"));

        articulo.setFechaSalida(
                resultado.getObject(
                        "fechasalida",
                        LocalDate.class));

        articulo.setTipo(resultado.getString("tipo"));
        articulo.setPrecio(resultado.getFloat("precio"));

        articulo.setExistencia(
                resultado.getInt("existencia"));

        articulo.setRequisitosHW(
                resultado.getString("requisitoshw"));

        articulo.setRequisitosSW(
                resultado.getString("requisitossw"));

        articulo.setDescripcion(
                resultado.getString("descripcion"));

        articulo.setImagen(resultado.getString("imagen"));

        articulo.setBajaLogica(
                resultado.getInt("bajalogica"));

        return articulo;
    }

    private static String normalizar(String valor) {
        return valor == null ? "" : valor.strip();
    }
}
