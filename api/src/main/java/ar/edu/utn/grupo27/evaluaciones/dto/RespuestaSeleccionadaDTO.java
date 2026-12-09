package ar.edu.utn.grupo27.evaluaciones.dto;


/** Transporte de datos. Las reglas de negocio se validan fuera del DTO. */
public final class RespuestaSeleccionadaDTO {
    private int idPreguntaCuestionario;
    private int idItem;

    public RespuestaSeleccionadaDTO() { }

    public RespuestaSeleccionadaDTO(int idPreguntaCuestionario,
            int idItem) {
        this.idPreguntaCuestionario = idPreguntaCuestionario;
        this.idItem = idItem;
    }

    public int getIdPreguntaCuestionario() { return idPreguntaCuestionario; }
    public void setIdPreguntaCuestionario(int idPreguntaCuestionario) {
        this.idPreguntaCuestionario = idPreguntaCuestionario;
    }

    public int getIdItem() { return idItem; }
    public void setIdItem(int idItem) {
        this.idItem = idItem;
    }

}
