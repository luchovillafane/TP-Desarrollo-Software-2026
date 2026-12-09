package ar.edu.utn.grupo27.evaluaciones.pruebas;
import ar.edu.utn.grupo27.evaluaciones.enumeraciones.*;
import java.util.Arrays;
public class VerificarEnumeraciones {
    public static void main(String[] args) {
    verificar(TipoDocumento.class, new String[]{"DNI", "LE", "LC", "PP"});
    verificar(Genero.class, new String[]{"H", "M"});
    verificar(TipoCompetencia.class, new String[]{"TECNICA", "ACTITUDINAL"});
    verificar(EstadoCuestionario.class, new String[]{"ACTIVO", "EN_PROCESO", "COMPLETO", "INCOMPLETO", "SIN_CONTESTAR", "CANCELADO"});
    verificar(EstadoProcesoEvaluacion.class, new String[]{"CREADO", "EN_CURSO", "FINALIZADO", "CANCELADO"});
    verificar(EstadoBloque.class, new String[]{"PENDIENTE", "EN_PROCESO", "CERRADO"});
    verificar(ResultadoImportacion.class, new String[]{"CREADO", "ACTUALIZADO", "ELIMINADO", "RECHAZADO"});
    verificar(TipoAccionAuditoria.class, new String[]{"ALTA", "MODIFICACION", "BAJA_LOGICA", "GENERACION_CUESTIONARIO", "EXPORTACION_RESULTADOS"});
    verificar(TipoReporte.class, new String[]{"COMPARATIVO", "ORDEN_MERITO"});
    verificar(EstadoCandidatoOrdenMerito.class, new String[]{"APROBADO", "NO_APROBADO", "SIN_COMPLETAR"});
        System.out.println("OK: 10 enumeraciones; valores, name(), valueOf() y rechazo de valores invalidos");
    }
    private static <E extends Enum<E>> void verificar(Class<E> tipo, String[] esperados) {
        String[] reales = Arrays.stream(tipo.getEnumConstants()).map(Enum::name).toArray(String[]::new);
        if (!Arrays.equals(reales, esperados)) throw new AssertionError(tipo.getName());
        for (String valor : esperados) {
            if (!Enum.valueOf(tipo, valor).name().equals(valor)) throw new AssertionError(valor);
        }
        try { Enum.valueOf(tipo, "__INVALIDO__"); throw new AssertionError(tipo.getName()); }
        catch (IllegalArgumentException esperado) { }
    }
}
