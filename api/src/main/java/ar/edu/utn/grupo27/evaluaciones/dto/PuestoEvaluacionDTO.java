package ar.edu.utn.grupo27.evaluaciones.dto;

import java.util.List;
import java.util.ArrayList;
import java.util.Collections;

/** Transporte de datos. Las reglas de negocio se validan fuera del DTO. */
public final class PuestoEvaluacionDTO {
    private String codigoPuesto;
    private String nombrePuesto;
    private String empresa;
    private List<RequisitoCompetenciaDTO> requisitos;
    private List<String> competenciasNoEvaluables;

    public PuestoEvaluacionDTO() { }

    public PuestoEvaluacionDTO(String codigoPuesto,
            String nombrePuesto,
            String empresa,
            List<RequisitoCompetenciaDTO> requisitos,
            List<String> competenciasNoEvaluables) {
        this.codigoPuesto = codigoPuesto;
        this.nombrePuesto = nombrePuesto;
        this.empresa = empresa;
        setRequisitos(requisitos);
        setCompetenciasNoEvaluables(competenciasNoEvaluables);
    }

    public String getCodigoPuesto() { return codigoPuesto; }
    public void setCodigoPuesto(String codigoPuesto) {
        this.codigoPuesto = codigoPuesto;
    }

    public String getNombrePuesto() { return nombrePuesto; }
    public void setNombrePuesto(String nombrePuesto) {
        this.nombrePuesto = nombrePuesto;
    }

    public String getEmpresa() { return empresa; }
    public void setEmpresa(String empresa) {
        this.empresa = empresa;
    }

    public List<RequisitoCompetenciaDTO> getRequisitos() { return requisitos; }
    public void setRequisitos(List<RequisitoCompetenciaDTO> requisitos) {
        this.requisitos = requisitos == null ? null : Collections.unmodifiableList(new ArrayList<>(requisitos));
    }

    public List<String> getCompetenciasNoEvaluables() { return competenciasNoEvaluables; }
    public void setCompetenciasNoEvaluables(List<String> competenciasNoEvaluables) {
        this.competenciasNoEvaluables = competenciasNoEvaluables == null ? null : Collections.unmodifiableList(new ArrayList<>(competenciasNoEvaluables));
    }

}
