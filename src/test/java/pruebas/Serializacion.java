package pruebas;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;

public final class Serializacion {
    private Serializacion() {
    }

    public static <T extends Serializable> T copiar(T objeto, Class<T> tipo)
            throws IOException, ClassNotFoundException {
        var bytes = new ByteArrayOutputStream();
        try (var salida = new ObjectOutputStream(bytes)) {
            salida.writeObject(objeto);
        }
        try (var entrada = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            return tipo.cast(entrada.readObject());
        }
    }
}
