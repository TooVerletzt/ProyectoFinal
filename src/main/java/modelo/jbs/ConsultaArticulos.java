package modelo.jbs;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import jakarta.annotation.PostConstruct;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Named;

import modelo.Articulo;
import modelo.CatalogoRepositorio;

@Named("oConsArticulos")
@ViewScoped
public class ConsultaArticulos implements Serializable {

    private static final long serialVersionUID = 1L;

    private static final Logger LOGGER =
            Logger.getLogger(
                    ConsultaArticulos.class.getName());

    private Articulo[] lista = new Articulo[0];

    private List<String> marcas = new ArrayList<>();
    private List<String> categorias = new ArrayList<>();

    private String busqueda = "";
    private String marca = "";
    private String categoria = "";

    private String busquedaAplicada = "";
    private String marcaAplicada = "";
    private String categoriaAplicada = "";

    private int tamPagina = 5;
    private int tamPaginaAplicado = 5;

    private long pagina = 1;
    private long totalResultados = 0;
    private long totalPaginas = 0;

    private boolean errorCarga = false;

    @PostConstruct
    public void inicializar() {

        try {
            CatalogoRepositorio repositorio =
                    new CatalogoRepositorio();

            marcas = repositorio.obtenerMarcas();
            categorias = repositorio.obtenerCategorias();

            cargarPagina();

        } catch (Exception e) {
            registrarError(e);
        }
    }

    public String buscar() {

        busquedaAplicada = busqueda;
        marcaAplicada = marca;
        categoriaAplicada = categoria;

        tamPaginaAplicado = tamPagina;

        pagina = 1;

        cargarPagina();

        return null;
    }

    public String limpiar() {

        busqueda = "";
        marca = "";
        categoria = "";

        tamPagina = 5;

        return buscar();
    }

    public String anterior() {

        if (pagina > 1) {
            pagina--;
            cargarPagina();
        }

        return null;
    }

    public String siguiente() {

        if (pagina < totalPaginas) {
            pagina++;
            cargarPagina();
        }

        return null;
    }

    private void cargarPagina() {

        try {
            CatalogoRepositorio repositorio =
                    new CatalogoRepositorio();

            CatalogoRepositorio.Pagina resultado =
                    repositorio.buscar(
                            busquedaAplicada,
                            marcaAplicada,
                            categoriaAplicada,
                            pagina,
                            tamPaginaAplicado
                    );

            lista = resultado.articulos();
            totalResultados = resultado.total();
            pagina = resultado.numero();
            totalPaginas = resultado.paginas();

            errorCarga = false;

        } catch (Exception e) {
            registrarError(e);
        }
    }

    private void registrarError(Exception e) {

        LOGGER.log(
                Level.WARNING,
                "No fue posible consultar el catálogo: {0}",
                e.getClass().getSimpleName());

        lista = new Articulo[0];
        totalResultados = 0;
        totalPaginas = 0;
        pagina = 1;
        errorCarga = true;
    }

    public Articulo[] getLista() {
        return lista;
    }

    public List<String> getMarcas() {
        return marcas;
    }

    public List<String> getCategorias() {
        return categorias;
    }

    public String getBusqueda() {
        return busqueda;
    }

    public void setBusqueda(String busqueda) {
        this.busqueda = busqueda;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public int getTamPagina() {
        return tamPagina;
    }

    public void setTamPagina(int tamPagina) {

        if (tamPagina == 5
                || tamPagina == 10
                || tamPagina == 20) {
            this.tamPagina = tamPagina;
        }
    }

    public long getPaginaActual() {
        return totalPaginas == 0 ? 0 : pagina;
    }

    public long getTotalResultados() {
        return totalResultados;
    }

    public long getTotalPaginas() {
        return totalPaginas;
    }

    public boolean isHayAnterior() {
        return !errorCarga && pagina > 1;
    }

    public boolean isHaySiguiente() {
        return !errorCarga && pagina < totalPaginas;
    }

    public boolean isSinResultados() {
        return !errorCarga && totalResultados == 0;
    }

    public boolean isErrorCarga() {
        return errorCarga;
    }
}
