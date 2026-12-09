package ar.edu.utn.grupo27.evaluaciones.excepciones;

/** Códigos técnicos estables; no son enumeraciones persistentes del dominio. */
public enum CodigoError {
    VALIDACION("Revisá los datos ingresados."),
    NOMBRE_DUPLICADO("Ya existe una pregunta vigente con ese nombre en el factor."),
    ENUNCIADO_DUPLICADO("Ya existe una pregunta vigente con ese enunciado en el factor."),
    PONDERACIONES_INVALIDAS("Cada ítem debe tener una ponderación válida y la suma debe ser 10."),
    NO_ENCONTRADO("El registro solicitado no está disponible."),
    CONSISTENCIA("Los datos no son consistentes para completar la operación."),
    DUPLICADO("Ya existe un registro con esos datos."),
    DATO_OBLIGATORIO("Falta completar información obligatoria."),
    REFERENCIA_INVALIDA("Una referencia no existe o está siendo utilizada."),
    RESTRICCION_INTEGRIDAD("Los datos no cumplen las reglas de integridad."),
    LONGITUD_EXCEDIDA("Un campo supera la longitud permitida."),
    VALOR_INVALIDO("Un dato tiene un valor o formato inválido."),
    CONFLICTO_CONCURRENCIA("Se produjo un conflicto con otra operación. Revisá los datos antes de volver a intentar."),
    OPERACION_INTERRUMPIDA("La operación fue interrumpida. Revisá el estado antes de volver a intentar."),
    BASE_NO_DISPONIBLE("No se pudo completar la comunicación con la base de datos."),
    RESULTADO_INCIERTO("No se pudo confirmar el resultado de la operación. Verificá el estado antes de repetirla."),
    ERROR_TRANSACCION("No se pudo completar la transacción. Verificá el estado antes de repetirla."),
    ERROR_PERSISTENCIA("No se pudo recuperar la información solicitada.");

    private final String mensaje;
    CodigoError(String mensaje) { this.mensaje = mensaje; }
    public String getMensaje() { return mensaje; }
}
