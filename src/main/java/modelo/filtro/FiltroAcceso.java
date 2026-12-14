package modelo.filtro;

import java.io.IOException;

import jakarta.inject.Inject;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import modelo.jbs.Identificado;

@WebFilter(
    filterName = "FiltroAcceso",
    urlPatterns = {
        "/faces/articuloEdicion.xhtml",
        "/articuloEdicion.xhtml"
    }
)
public class FiltroAcceso implements Filter {

    @Inject
    private Identificado oIdentificado;

    @Override
    public void doFilter(
            ServletRequest request,
            ServletResponse response,
            FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest =
                (HttpServletRequest) request;

        HttpServletResponse httpResponse =
                (HttpServletResponse) response;

        if (!oIdentificado.isIdentificado()) {

            httpResponse.sendRedirect(
                    httpRequest.getContextPath()
                    + "/faces/login.xhtml");

            return;
        }

        if (!oIdentificado.isAdministrador()) {

            httpResponse.sendError(
                    HttpServletResponse.SC_FORBIDDEN);

            return;
        }

        chain.doFilter(request, response);
    }
}
