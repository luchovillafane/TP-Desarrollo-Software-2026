package ar.edu.utn.grupo27.evaluaciones.gestores;
import ar.edu.utn.grupo27.evaluaciones.enumeraciones.EstadoCuestionario;
import java.time.*;
public final class PoliticaAccesoCuestionario {
    private PoliticaAccesoCuestionario(){}
    public static EstadoCuestionario validar(EstadoCuestionario estado,OffsetDateTime generacion,OffsetDateTime inicio,OffsetDateTime ahora,int dias,int minutos,int accesos,int maximo,boolean nuevoIngreso){
        if(estado==EstadoCuestionario.ACTIVO&&ahora.isAfter(generacion.plusDays(dias)))return EstadoCuestionario.SIN_CONTESTAR;
        if(estado==EstadoCuestionario.EN_PROCESO&&ahora.isAfter(inicio.plusMinutes(minutos)))return EstadoCuestionario.INCOMPLETO;
        if((estado==EstadoCuestionario.ACTIVO||estado==EstadoCuestionario.EN_PROCESO)&&nuevoIngreso&&accesos>=maximo)return EstadoCuestionario.INCOMPLETO;
        return estado;
    }
}
