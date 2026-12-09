package ar.edu.utn.grupo27.evaluaciones.dto;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;

/** Transporte de datos. Las reglas de negocio se validan fuera del DTO. */
public final class OrdenMeritoDTO {
    private List<String> advertencias=List.of();
    public List<String> getAdvertencias(){return advertencias;}
    public void setAdvertencias(List<String> valores){advertencias=List.copyOf(valores);}
    private String puesto;
    private String empresa;
    private OffsetDateTime fechaHoraEmision;
    private String emitidoPor;
    private int cantidadAprobados;
    private int cantidadNoAprobados;
    private int cantidadSinCompletar;
    private List<FilaOrdenMeritoDTO> aprobados;
    private List<FilaOrdenMeritoDTO> noAprobados;
    private List<FilaOrdenMeritoDTO> sinCompletar;

    public OrdenMeritoDTO() { }

    public OrdenMeritoDTO(String puesto,
            String empresa,
            OffsetDateTime fechaHoraEmision,
            String emitidoPor,
            int cantidadAprobados,
            int cantidadNoAprobados,
            int cantidadSinCompletar,
            List<FilaOrdenMeritoDTO> aprobados,
            List<FilaOrdenMeritoDTO> noAprobados,
            List<FilaOrdenMeritoDTO> sinCompletar) {
        this.puesto = puesto;
        this.empresa = empresa;
        this.fechaHoraEmision = fechaHoraEmision;
        this.emitidoPor = emitidoPor;
        this.cantidadAprobados = cantidadAprobados;
        this.cantidadNoAprobados = cantidadNoAprobados;
        this.cantidadSinCompletar = cantidadSinCompletar;
        setAprobados(aprobados);
        setNoAprobados(noAprobados);
        setSinCompletar(sinCompletar);
    }

    // Constructor ampliado; se conserva el anterior por compatibilidad.
    public OrdenMeritoDTO(String puesto, String empresa, OffsetDateTime fechaHoraEmision,
            String emitidoPor, int cantidadAprobados, int cantidadNoAprobados,
            int cantidadSinCompletar, List<FilaOrdenMeritoDTO> aprobados,
            List<FilaOrdenMeritoDTO> noAprobados, List<FilaOrdenMeritoDTO> sinCompletar,
            List<String> advertencias) {
        this(puesto, empresa, fechaHoraEmision, emitidoPor, cantidadAprobados,
            cantidadNoAprobados, cantidadSinCompletar, aprobados, noAprobados, sinCompletar);
        setAdvertencias(advertencias);
    }

    public String getPuesto() { return puesto; }
    public void setPuesto(String puesto) {
        this.puesto = puesto;
    }

    public String getEmpresa() { return empresa; }
    public void setEmpresa(String empresa) {
        this.empresa = empresa;
    }

    public OffsetDateTime getFechaHoraEmision() { return fechaHoraEmision; }
    public void setFechaHoraEmision(OffsetDateTime fechaHoraEmision) {
        this.fechaHoraEmision = fechaHoraEmision;
    }

    public String getEmitidoPor() { return emitidoPor; }
    public void setEmitidoPor(String emitidoPor) {
        this.emitidoPor = emitidoPor;
    }

    public int getCantidadAprobados() { return cantidadAprobados; }
    public void setCantidadAprobados(int cantidadAprobados) {
        this.cantidadAprobados = cantidadAprobados;
    }

    public int getCantidadNoAprobados() { return cantidadNoAprobados; }
    public void setCantidadNoAprobados(int cantidadNoAprobados) {
        this.cantidadNoAprobados = cantidadNoAprobados;
    }

    public int getCantidadSinCompletar() { return cantidadSinCompletar; }
    public void setCantidadSinCompletar(int cantidadSinCompletar) {
        this.cantidadSinCompletar = cantidadSinCompletar;
    }

    public List<FilaOrdenMeritoDTO> getAprobados() { return aprobados; }
    public void setAprobados(List<FilaOrdenMeritoDTO> aprobados) {
        this.aprobados = aprobados == null ? null : Collections.unmodifiableList(new ArrayList<>(aprobados));
    }

    public List<FilaOrdenMeritoDTO> getNoAprobados() { return noAprobados; }
    public void setNoAprobados(List<FilaOrdenMeritoDTO> noAprobados) {
        this.noAprobados = noAprobados == null ? null : Collections.unmodifiableList(new ArrayList<>(noAprobados));
    }

    public List<FilaOrdenMeritoDTO> getSinCompletar() { return sinCompletar; }
    public void setSinCompletar(List<FilaOrdenMeritoDTO> sinCompletar) {
        this.sinCompletar = sinCompletar == null ? null : Collections.unmodifiableList(new ArrayList<>(sinCompletar));
    }

}
