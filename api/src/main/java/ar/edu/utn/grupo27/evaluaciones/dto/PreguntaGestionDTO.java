package ar.edu.utn.grupo27.evaluaciones.dto;


/** Transporte de datos. Las reglas de negocio se validan fuera del DTO. */
public final class PreguntaGestionDTO {
    private int idPregunta;
    private String nombre;
    private String enunciado;
    private String descripcion;
    private String competencia;
    private String factor;

    public PreguntaGestionDTO() { }

    public PreguntaGestionDTO(int idPregunta,
            String nombre,
            String enunciado,
            String descripcion,
            String competencia,
            String factor) {
        this.idPregunta = idPregunta;
        this.nombre = nombre;
        this.enunciado = enunciado;
        this.descripcion = descripcion;
        this.competencia = competencia;
        this.factor = factor;
    }

    public int getIdPregunta() { return idPregunta; }
    public void setIdPregunta(int idPregunta) {
        this.idPregunta = idPregunta;
    }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getEnunciado() { return enunciado; }
    public void setEnunciado(String enunciado) {
        this.enunciado = enunciado;
    }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getCompetencia() { return competencia; }
    public void setCompetencia(String competencia) {
        this.competencia = competencia;
    }

    public String getFactor() { return factor; }
    public void setFactor(String factor) {
        this.factor = factor;
    }

}
