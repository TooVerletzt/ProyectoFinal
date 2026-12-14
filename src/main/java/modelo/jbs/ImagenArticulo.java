package modelo.jbs;

import java.net.MalformedURLException;
import java.util.regex.Pattern;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.servlet.ServletContext;

@Named
@ApplicationScoped
public class ImagenArticulo {
    private static final Pattern NOMBRE = Pattern.compile("[A-Za-z0-9_-]{1,20}");
    private static final String DIRECTORIO = "/imagenes/";
    private static final String PREDETERMINADA = DIRECTORIO + "sin-imagen.svg";

    @Inject
    private ServletContext servletContext;

    public String ruta(String nombre) throws MalformedURLException {
        if (nombre == null || !NOMBRE.matcher(nombre).matches()) {
            return PREDETERMINADA;
        }

        String ruta = DIRECTORIO + nombre + ".jpg";
        return servletContext.getResource(ruta) != null ? ruta : PREDETERMINADA;
    }
}
