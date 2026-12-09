-- Consultas de solo lectura. Ejecutar despues de cargar datos_demo.sql.
BEGIN ISOLATION LEVEL REPEATABLE READ READ ONLY;
SELECT * FROM (
SELECT 'consultor' AS tabla, count(*) AS real, 2 AS esperado FROM consultor
UNION ALL
SELECT 'registro_auditoria' AS tabla, count(*) AS real, 1 AS esperado FROM registro_auditoria
UNION ALL
SELECT 'sesion' AS tabla, count(*) AS real, 0 AS esperado FROM sesion
UNION ALL
SELECT 'empresa' AS tabla, count(*) AS real, 3 AS esperado FROM empresa
UNION ALL
SELECT 'puesto' AS tabla, count(*) AS real, 5 AS esperado FROM puesto
UNION ALL
SELECT 'exportacion_resultados' AS tabla, count(*) AS real, 0 AS esperado FROM exportacion_resultados
UNION ALL
SELECT 'importacion_candidatos' AS tabla, count(*) AS real, 0 AS esperado FROM importacion_candidatos
UNION ALL
SELECT 'detalle_importacion_candidato' AS tabla, count(*) AS real, 0 AS esperado FROM detalle_importacion_candidato
UNION ALL
SELECT 'candidato' AS tabla, count(*) AS real, 20 AS esperado FROM candidato
UNION ALL
SELECT 'solicitud_generacion_ia' AS tabla, count(*) AS real, 0 AS esperado FROM solicitud_generacion_ia
UNION ALL
SELECT 'resultado_generacion_ia' AS tabla, count(*) AS real, 0 AS esperado FROM resultado_generacion_ia
UNION ALL
SELECT 'requisito_competencia_puesto' AS tabla, count(*) AS real, 10 AS esperado FROM requisito_competencia_puesto
UNION ALL
SELECT 'competencia' AS tabla, count(*) AS real, 6 AS esperado FROM competencia
UNION ALL
SELECT 'factor' AS tabla, count(*) AS real, 12 AS esperado FROM factor
UNION ALL
SELECT 'pregunta' AS tabla, count(*) AS real, 36 AS esperado FROM pregunta
UNION ALL
SELECT 'opcion_respuesta' AS tabla, count(*) AS real, 3 AS esperado FROM opcion_respuesta
UNION ALL
SELECT 'item_opcion_respuesta' AS tabla, count(*) AS real, 15 AS esperado FROM item_opcion_respuesta
UNION ALL
SELECT 'ponderacion_pregunta_opcion' AS tabla, count(*) AS real, 180 AS esperado FROM ponderacion_pregunta_opcion
UNION ALL
SELECT 'proceso_evaluacion' AS tabla, count(*) AS real, 8 AS esperado FROM proceso_evaluacion
UNION ALL
SELECT 'cuestionario' AS tabla, count(*) AS real, 30 AS esperado FROM cuestionario
UNION ALL
SELECT 'bloque_cuestionario' AS tabla, count(*) AS real, 48 AS esperado FROM bloque_cuestionario
UNION ALL
SELECT 'pregunta_cuestionario' AS tabla, count(*) AS real, 192 AS esperado FROM pregunta_cuestionario
UNION ALL
SELECT 'respuesta_candidato' AS tabla, count(*) AS real, 156 AS esperado FROM respuesta_candidato
UNION ALL
SELECT 'resultado_competencia' AS tabla, count(*) AS real, 36 AS esperado FROM resultado_competencia
UNION ALL
SELECT 'acceso_cuestionario' AS tabla, count(*) AS real, 48 AS esperado FROM acceso_cuestionario
UNION ALL
SELECT 'resultado_factor' AS tabla, count(*) AS real, 72 AS esperado FROM resultado_factor
) AS conteos ORDER BY tabla;
SELECT estado, count(*) FROM cuestionario GROUP BY estado ORDER BY estado;
SELECT p.codigo, count(DISTINCT q.id_candidato) AS candidatos, count(q.id_cuestionario) AS filas, count(q.id_cuestionario) FILTER (WHERE q.estado='COMPLETO') AS completos
FROM puesto p LEFT JOIN proceso_evaluacion pe USING(id_puesto) LEFT JOIN cuestionario q USING(id_proceso_evaluacion) GROUP BY p.codigo ORDER BY p.codigo;
WITH res AS (SELECT q.id_cuestionario, c.nro_candidato, q.estado, avg(rc.puntaje_obtenido) AS puntaje, bool_and(rc.puntaje_obtenido>=rc.puntaje_requerido) AS aprobado
FROM cuestionario q JOIN candidato c USING(id_candidato) LEFT JOIN resultado_competencia rc USING(id_cuestionario) WHERE q.id_proceso_evaluacion=1 GROUP BY q.id_cuestionario,c.nro_candidato,q.estado),
ranked AS (SELECT id_cuestionario, rank() OVER (ORDER BY puntaje DESC) AS posicion FROM res WHERE estado='COMPLETO' AND aprobado)
SELECT r.nro_candidato,r.estado,CASE WHEN r.estado='COMPLETO' THEN round(r.puntaje,2) END AS puntaje, CASE WHEN r.estado='COMPLETO' THEN CASE WHEN aprobado THEN 'APROBADO' ELSE 'NO_APROBADO' END ELSE 'SIN_COMPLETAR' END AS grupo, ranked.posicion FROM res r LEFT JOIN ranked USING(id_cuestionario) ORDER BY ranked.posicion NULLS LAST,r.id_cuestionario;
SELECT p.id_pregunta,p.nombre,p.eliminado,sum(w.ponderacion) AS suma FROM pregunta p JOIN ponderacion_pregunta_opcion w USING(id_pregunta) GROUP BY p.id_pregunta ORDER BY p.id_pregunta;
COMMIT;
