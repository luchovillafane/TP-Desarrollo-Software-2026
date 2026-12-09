package ar.edu.utn.grupo27.evaluaciones.servicios;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
@Service
public class ServicioConfiguracion {
    public record Parametros(String instrucciones,int minutos,int dias,int accesos,int preguntas) {
        public Parametros { if(instrucciones==null||instrucciones.isBlank()||minutos<1||dias<1||accesos<1||preguntas<1) throw new IllegalArgumentException("Configuración de evaluación inválida"); }
    }
    private final Parametros parametros;
    public ServicioConfiguracion(@Value("${evaluaciones.instrucciones:Lea atentamente cada pregunta y seleccione una respuesta. No podrá modificar bloques confirmados.}") String instrucciones,
        @Value("${evaluaciones.minutos:60}") int minutos,@Value("${evaluaciones.dias:7}") int dias,
        @Value("${evaluaciones.accesos:3}") int accesos,@Value("${evaluaciones.preguntas-por-bloque:4}") int preguntas){ parametros=new Parametros(instrucciones,minutos,dias,accesos,preguntas); }
    public Parametros obtener(){return parametros;}
    public String obtenerInstrucciones(){return parametros.instrucciones();}
    public int obtenerTiempoMaximoCuestionario(){return parametros.minutos();}
    public int obtenerTiempoMaximoEstadoActivo(){return parametros.dias();}
    public int obtenerMaximoAccesos(){return parametros.accesos();}
    public int obtenerCantidadPreguntasPorBloque(){return parametros.preguntas();}
}
