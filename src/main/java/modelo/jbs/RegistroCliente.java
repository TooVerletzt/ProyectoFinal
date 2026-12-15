package modelo.jbs;

import java.sql.SQLException;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;

import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import modelo.Cliente;

@Named
@RequestScoped
public class RegistroCliente {
    private static final Logger LOGGER = Logger.getLogger(RegistroCliente.class.getName());

    @Inject
    private Identificado identificado;

    private final Cliente cliente = new Cliente();
    private String confirmacion;

    public Cliente getCliente() {
        return cliente;
    }

    public String getConfirmacion() {
        return confirmacion;
    }

    public void setConfirmacion(String confirmacion) {
        this.confirmacion = confirmacion;
    }

    public String registrar() {
        FacesContext contexto = FacesContext.getCurrentInstance();
        try {
            if (identificado.isIdentificado()) {
                return "index?faces-redirect=true";
            }
            if (!Objects.equals(cliente.getPsswd(), confirmacion)) {
                contexto.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                        "Las contraseñas no coinciden.", null));
                return null;
            }
            cliente.insertar();
            contexto.addMessage(null, new FacesMessage("Registro completado. Ya puede iniciar sesión."));
            contexto.getExternalContext().getFlash().setKeepMessages(true);
            return "login?faces-redirect=true";
        } catch (SQLException fallo) {
            if ("23505".equals(fallo.getSQLState())) {
                contexto.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                        "El nombre de cuenta ya está registrado.", null));
            } else {
                LOGGER.log(Level.WARNING, "Falló el registro de cliente. SQLState {0}", fallo.getSQLState());
                informarError(contexto);
            }
            return null;
        } catch (ClassNotFoundException fallo) {
            LOGGER.warning("Controlador JDBC no disponible durante el registro de cliente.");
            informarError(contexto);
            return null;
        } finally {
            cliente.setPsswd(null);
            confirmacion = null;
        }
    }

    private void informarError(FacesContext contexto) {
        contexto.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR,
                "No fue posible registrar el cliente.", null));
    }
}
