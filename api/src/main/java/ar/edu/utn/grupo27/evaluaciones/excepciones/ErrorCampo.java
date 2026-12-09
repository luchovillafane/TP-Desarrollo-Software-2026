package ar.edu.utn.grupo27.evaluaciones.excepciones;

import java.util.Objects;

/** Mensajes explícitos de validación, generados por el gestor, no por el driver. */
public record ErrorCampo(String campo, String mensaje) {
    public ErrorCampo {
        Objects.requireNonNull(campo, "campo");
        Objects.requireNonNull(mensaje, "mensaje");
        if (campo.isBlank() || mensaje.isBlank()) throw new IllegalArgumentException("Error de campo incompleto");
    }
}
