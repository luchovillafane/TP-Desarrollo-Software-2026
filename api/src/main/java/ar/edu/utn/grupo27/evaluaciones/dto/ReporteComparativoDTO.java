package ar.edu.utn.grupo27.evaluaciones.dto;


/** Transporte de datos. Las reglas de negocio se validan fuera del DTO. */
public final class ReporteComparativoDTO {
    private String puesto;
    private String empresa;
    private String candidato;
    private String documento;
    private String resultadoGeneral;

    public ReporteComparativoDTO() { }

    public ReporteComparativoDTO(String puesto,
            String empresa,
            String candidato,
            String documento,
            String resultadoGeneral) {
        this.puesto = puesto;
        this.empresa = empresa;
        this.candidato = candidato;
        this.documento = documento;
        this.resultadoGeneral = resultadoGeneral;
    }

    public String getPuesto() { return puesto; }
    public void setPuesto(String puesto) {
        this.puesto = puesto;
    }

    public String getEmpresa() { return empresa; }
    public void setEmpresa(String empresa) {
        this.empresa = empresa;
    }

    public String getCandidato() { return candidato; }
    public void setCandidato(String candidato) {
        this.candidato = candidato;
    }

    public String getDocumento() { return documento; }
    public void setDocumento(String documento) {
        this.documento = documento;
    }

    public String getResultadoGeneral() { return resultadoGeneral; }
    public void setResultadoGeneral(String resultadoGeneral) {
        this.resultadoGeneral = resultadoGeneral;
    }

}
