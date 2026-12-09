package ar.edu.utn.grupo27.evaluaciones.gestores;

import ar.edu.utn.grupo27.evaluaciones.entidades.*;
import ar.edu.utn.grupo27.evaluaciones.enumeraciones.EstadoCuestionario;
import ar.edu.utn.grupo27.evaluaciones.servicios.ServicioClavesAcceso;
import ar.edu.utn.grupo27.evaluaciones.servicios.ServicioConfiguracion.Parametros;
import java.time.OffsetDateTime;
import org.springframework.stereotype.Component;
@Component
public class GeneradorCuestionarios {
    private final ServicioClavesAcceso claves;
    public GeneradorCuestionarios(ServicioClavesAcceso claves){this.claves=claves;}
    public String generarClaveAcceso(){return claves.generarClaveAcceso();}
    public Cuestionario generarInicial(ProcesoEvaluacion proceso,Candidato candidato,String hash,Parametros cfg,OffsetDateTime ahora){
        return new Cuestionario(0,hash,EstadoCuestionario.ACTIVO,ahora,null,null,ahora,cfg.accesos(),cfg.preguntas(),proceso,candidato);
    }
}
