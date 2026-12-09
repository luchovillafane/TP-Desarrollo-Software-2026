package ar.edu.utn.grupo27.evaluaciones.dao;

import ar.edu.utn.grupo27.evaluaciones.entidades.Factor;
import ar.edu.utn.grupo27.evaluaciones.entidades.Pregunta;
import java.util.List;

/**
 * Persistencia de la pregunta y sus ponderaciones. Las búsquedas de gestión y de duplicados consideran solo preguntas vigentes. Cargar factor, competencia, opción con ítems y ponderaciones para recuperar una pregunta editable.
 * Contrato de persistencia del UML; sin implementación SQL ni dependencia de Spring.
 */
public interface PreguntaDAO {
    /** Criterios informados combinados con AND, coincidencia literal por contiene sin distinguir mayúsculas, excluye preguntas eliminadas. Exige al menos un criterio no vacío; devolver lista vacía si no hay coincidencias. */
    List<Pregunta> buscar(String competencia, String factor, String nombrePregunta);

    /** Recuperar una pregunta vigente con sus ponderaciones y opción completa. Devuelve null si no existe o está eliminada. */
    Pregunta buscarPorId(int idPregunta);

    /** Recuperar las preguntas vigentes del factor. Lista vacía si no hay coincidencias. */
    List<Pregunta> buscarPorFactor(Factor factor);

    /** Comprobar coincidencia exacta normalizada con lower(btrim(texto)) por factor, solo vigentes. Comparar el texto completo, no solo su huella. */
    boolean existePorNombreEnFactor(Factor factor, String nombre);

    /** Comprobar coincidencia exacta normalizada con lower(btrim(texto)) por factor, solo vigentes. Comparar el texto completo, no solo su huella. */
    boolean existePorEnunciadoEnFactor(Factor factor, String enunciado);

    /** Comprobar coincidencia exacta normalizada con lower(btrim(texto)) por factor, solo vigentes. Excluir el ID de la pregunta editada. Comparar el texto completo, no solo su huella. */
    boolean existeOtroPorNombreEnFactor(Factor factor, String nombre, int idPregunta);

    /** Comprobar coincidencia exacta normalizada con lower(btrim(texto)) por factor, solo vigentes. Excluir el ID de la pregunta editada. Comparar el texto completo, no solo su huella. */
    boolean existeOtroPorEnunciadoEnFactor(Factor factor, String enunciado, int idPregunta);

    /** Insertar pregunta y todas las ponderaciones en la misma transacción READ COMMITTED; asignar los IDs generados. El gestor delimita la transacción y verifica reglas. No confirmar de forma independiente. */
    void guardar(Pregunta pregunta);

    /** Actualizar los datos y reemplazar las ponderaciones de forma atómica; no cambiar el factor. Participar en la transacción READ COMMITTED del gestor. */
    void actualizar(Pregunta pregunta);

    /** Realizar únicamente baja lógica, conservando ponderaciones y referencias históricas. Participar en la transacción del gestor junto a la auditoría. */
    void eliminar(Pregunta pregunta);
}
