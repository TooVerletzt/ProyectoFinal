package modelo.validadores;

import java.time.LocalDate;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.component.UIComponent;
import jakarta.faces.context.FacesContext;
import jakarta.faces.validator.FacesValidator;
import jakarta.faces.validator.Validator;
import jakarta.faces.validator.ValidatorException;

@FacesValidator("modelo.ValidarFechaSalida")
public class ValidarFechaSalida implements Validator<LocalDate> {
    @Override
    public void validate(FacesContext context, UIComponent component, LocalDate fecha) {
        if (fecha != null && (fecha.getYear() < 1 || fecha.getYear() > 9999)) {
            throw new ValidatorException(new FacesMessage(FacesMessage.SEVERITY_ERROR,
                    "Ingrese un año entre 0001 y 9999.", null));
        }
    }
}
