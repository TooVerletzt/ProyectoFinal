package modelo;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Articulo implements java.io.Serializable {
    private static final long serialVersionUID = 1L;
    private String clave;
    private String nombre;
    private String marca;
    private LocalDate fechaSalida;
    private String tipo;
    private float precio;
    private int existencia;
    private String requisitosHW;
    private String requisitosSW;
    private String descripcion;
    private String imagen;
    private int bajaLogica = 0;

    public String getClave() { return this.clave; }
    public void setClave(String clave) { this.clave = clave; }
    public String getNombre() { return this.nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getMarca() { return this.marca; }
    public void setMarca(String marca) { this.marca = marca; }
    public LocalDate getFechaSalida() { return this.fechaSalida; }
    public void setFechaSalida(LocalDate fechaSalida) { this.fechaSalida = fechaSalida; }
    public String getTipo() { return this.tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public float getPrecio() { return this.precio; }
    public void setPrecio(float precio) { this.precio = precio; }
    public int getExistencia() { return this.existencia; }
    public void setExistencia(int existencia) { this.existencia = existencia; }
    public String getRequisitosHW() { return this.requisitosHW; }
    public void setRequisitosHW(String requisitosHW) { this.requisitosHW = requisitosHW; }
    public String getRequisitosSW() { return this.requisitosSW; }
    public void setRequisitosSW(String requisitosSW) { this.requisitosSW = requisitosSW; }
    public String getDescripcion() { return this.descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public String getImagen() { return this.imagen; }
    public void setImagen(String imagen) { this.imagen = imagen; }
    public int getBajaLogica() { return this.bajaLogica; }
    public void setBajaLogica(int bajaLogica) { this.bajaLogica = bajaLogica; }

    private static final String ARTICULOS_ACTIVOS = """
            SELECT clave, nombre, marca, fechasalida, tipo, precio, existencia,
                   requisitoshw, requisitossw, descripcion, imagen, bajalogica
            FROM articulo WHERE bajalogica = 0
            """;

    public Articulo[] buscarTodos() throws Exception {
        try (AccesoDatos datos = AccesoDatos.abrir()) {
            return datos.consultarPreparado(ARTICULOS_ACTIVOS, resultado -> {
                List<Articulo> articulos = new ArrayList<>();
                while (resultado.next()) {
                    Articulo articulo = new Articulo();
                    articulo.cargar(resultado);
                    articulos.add(articulo);
                }
                return articulos.toArray(Articulo[]::new);
            });
        }
    }

    public boolean buscar() throws Exception {
        if (clave == null || clave.isEmpty()) {
            throw new Exception("Articulo.buscar: error de programación, falta indicar clave");
        }
        try (AccesoDatos datos = AccesoDatos.abrir()) {
            return datos.consultarPreparado(ARTICULOS_ACTIVOS + "AND clave = ?", resultado -> {
                if (!resultado.next()) {
                    return false;
                }
                cargar(resultado);
                return true;
            }, clave);
        }
    }

    void cargar(ResultSet resultado) throws SQLException {
        clave = resultado.getString("clave");
        nombre = resultado.getString("nombre");
        marca = resultado.getString("marca");
        fechaSalida = resultado.getObject("fechasalida", LocalDate.class);
        tipo = resultado.getString("tipo");
        precio = resultado.getFloat("precio");
        existencia = resultado.getInt("existencia");
        requisitosHW = resultado.getString("requisitoshw");
        requisitosSW = resultado.getString("requisitossw");
        descripcion = resultado.getString("descripcion");
        imagen = resultado.getString("imagen");
        bajaLogica = resultado.getInt("bajalogica");
    }

    public int insertar() throws Exception {
        if (imagen == null || imagen.isEmpty()) {
            imagen = clave;
        }
        if (datosIncompletos() || bajaLogica < 0 || bajaLogica > 1) {
            throw new Exception("Articulo.insertar: error de programación, faltan datos");
        }
        String sql = """
                INSERT INTO articulo (clave, nombre, marca, fechasalida, tipo, precio, existencia,
                                      requisitoshw, requisitossw, descripcion, imagen, bajalogica)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 0)
                """;
        try (AccesoDatos datos = AccesoDatos.abrir()) {
            return datos.actualizarPreparado(sql, clave, nombre, marca, fechaSalida, tipo, precio,
                    existencia, requisitosHW, requisitosSW, descripcion, imagen);
        }
    }

    public int modificar() throws Exception {
        if (datosIncompletos() || nombre.isEmpty() || existencia == 0) {
            throw new Exception("Articulo.modificar: error de programación, faltan datos");
        }
        String sql = """
                UPDATE articulo
                SET nombre = ?, marca = ?, fechasalida = ?, tipo = ?, precio = ?, existencia = ?,
                    requisitoshw = ?, requisitossw = ?, descripcion = ?, imagen = ?, bajalogica = ?
                WHERE clave = ?
                """;
        try (AccesoDatos datos = AccesoDatos.abrir()) {
            return datos.actualizarPreparado(sql, nombre, marca, fechaSalida, tipo, precio,
                    existencia, requisitosHW, requisitosSW, descripcion, imagen, bajaLogica, clave);
        }
    }

    private boolean datosIncompletos() {
        return clave == null || clave.isEmpty() ||
                nombre == null || marca == null || marca.isEmpty() || fechaSalida == null ||
                tipo == null || tipo.isEmpty() || precio == 0 ||
                requisitosHW == null || requisitosHW.isEmpty() ||
                requisitosSW == null || requisitosSW.isEmpty() ||
                descripcion == null || descripcion.isEmpty() || imagen == null || imagen.isEmpty();
    }

    /** Marca el artículo como inactivo y devuelve el número de filas afectadas. */
    public int eliminar() throws Exception {
        if (clave == null || clave.isEmpty()) {
            throw new Exception("Articulo.eliminar: error de programación, faltan datos");
        }
        try (AccesoDatos datos = AccesoDatos.abrir()) {
            return datos.actualizarPreparado("UPDATE articulo SET bajalogica = 1 WHERE clave = ?", clave);
        }
    }

    public boolean isDisponible() {
        return isPublicado() && this.existencia > 0;
    }
    public boolean isPublicado() {
        return this.fechaSalida != null && !this.fechaSalida.isAfter(LocalDate.now());
    }

    private String msg = "Apartar";
    private String idChck;

    public String getMsg() {
        if(isDisponible())
            msg = "Agregar al carrito";
        return msg;
    }
    public String getChk() {
        if(isDisponible())
            idChck = "cbCantidad";
        else
            idChck = "cbApartado";
        return idChck;
    }
}
