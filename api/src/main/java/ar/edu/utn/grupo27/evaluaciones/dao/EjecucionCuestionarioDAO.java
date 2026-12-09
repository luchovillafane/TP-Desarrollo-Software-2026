package ar.edu.utn.grupo27.evaluaciones.dao;
import ar.edu.utn.grupo27.evaluaciones.entidades.*;
import ar.edu.utn.grupo27.evaluaciones.enumeraciones.*;
import ar.edu.utn.grupo27.evaluaciones.gestores.CalculadorResultados.CompetenciaCalculada;
import java.time.*;
import java.util.*;
/** Operaciones de ejecución; todas requieren la transacción y el bloqueo del cuestionario. */
public interface EjecucionCuestionarioDAO {
    record Bloque(int id,int numero,EstadoBloque estado){}
    record Asignada(int id,int idHistorica,Integer seleccion){}
    Cuestionario bloquear(int cuestionario,int candidato);
    List<Bloque> bloques(int cuestionario);
    List<Asignada> preguntas(int bloque);
    void crearBloques(int cuestionario,List<PreguntaEvaluacion> preguntas,int porBloque,OffsetDateTime ahora);
    int registrarAcceso(int cuestionario,OffsetDateTime ahora,String ip);
    void cambiarEstado(int cuestionario,EstadoCuestionario anterior,EstadoCuestionario siguiente,OffsetDateTime ahora);
    void guardarRespuesta(int pregunta,ItemRespuestaEvaluacion item,OffsetDateTime ahora);
    void cerrarBloque(int bloque,OffsetDateTime ahora);
    void abrirBloque(int bloque,OffsetDateTime ahora);
    Map<Integer,Integer> seleccionesCompletas(int cuestionario);
    ResultadoCompetencia construirResultado(Cuestionario q,CompetenciaCalculada calculada);
}
