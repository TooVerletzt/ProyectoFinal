package modelo.jbs;

import java.io.Serializable;
import java.util.logging.Level;
import java.util.logging.Logger;

import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.servlet.http.HttpServletRequest;

import modelo.Usuario;
import modelo.Cliente;

@Named("oLogin")
@RequestScoped
public class LoginJB implements Serializable {

    private static final long serialVersionUID = 1L;

    private static final Logger LOGGER =
            Logger.getLogger(LoginJB.class.getName());

    private String cve;
    private String pwd;

    @Inject
    private Identificado oIdentificado;

    public String getCve() {
        return cve;
    }

    public void setCve(String value) {
        cve = value;
    }

    public String getPwd() {
        return pwd;
    }

    public void setPwd(String value) {
        pwd = value;
    }

    public String login() {

        FacesContext context = FacesContext.getCurrentInstance();

        try {
            Usuario usuario = new Cliente();

            usuario.setClave(cve);
            usuario.setPsswd(pwd);

            if (!usuario.buscarCvePwd()) {
                usuario = new Usuario();

                usuario.setClave(cve);
                usuario.setPsswd(pwd);

                if (!usuario.buscarCvePwd()) {
                    context.addMessage(null, new FacesMessage(
                            FacesMessage.SEVERITY_ERROR,
                            "Usuario o contraseña incorrectos",
                            null));

                    return null;
                }
            }

            HttpServletRequest request =
                    (HttpServletRequest) context
                            .getExternalContext()
                            .getRequest();

            request.getSession(true);
            request.changeSessionId();

            usuario.setPsswd(null);
            oIdentificado.setUsuario(usuario);

            return "index?faces-redirect=true";

        } catch (Exception e) {

            LOGGER.log(Level.SEVERE,
                    "Error durante la autenticacion: {0}",
                    e.getClass().getSimpleName());

            context.addMessage(null, new FacesMessage(
                    FacesMessage.SEVERITY_ERROR,
                    "No fue posible iniciar sesión",
                    null));

            return null;

        } finally {
            pwd = null;
        }
    }

    public String logout() {

        FacesContext context = FacesContext.getCurrentInstance();

        context.getExternalContext().invalidateSession();

        return "index?faces-redirect=true";
    }
}
