-- Grupo 27 | Etapa 7 | Paso 6.5
-- PostgreSQL 17 / Flyway. No modificar V1.

CREATE EXTENSION IF NOT EXISTS pg_trgm;

CREATE INDEX idx_competencia_nombre_busqueda ON competencia USING GIN (nombre gin_trgm_ops);
CREATE INDEX idx_factor_nombre_busqueda ON factor USING GIN (nombre gin_trgm_ops);
CREATE INDEX idx_pregunta_nombre_busqueda ON pregunta USING GIN (nombre gin_trgm_ops) WHERE eliminado = FALSE;
CREATE INDEX idx_puesto_codigo_busqueda ON puesto USING GIN (codigo gin_trgm_ops) WHERE eliminado = FALSE;
CREATE INDEX idx_puesto_nombre_busqueda ON puesto USING GIN (nombre gin_trgm_ops) WHERE eliminado = FALSE;
CREATE INDEX idx_empresa_nombre_busqueda ON empresa USING GIN (nombre gin_trgm_ops);
CREATE INDEX idx_auditoria_consultor_fecha ON registro_auditoria (id_consultor, fecha_hora DESC);
CREATE INDEX idx_sesion_consultor ON sesion (id_consultor);
CREATE INDEX idx_puesto_empresa ON puesto (id_empresa);
CREATE INDEX idx_exportacion_puesto ON exportacion_resultados (id_puesto);
CREATE INDEX idx_detalle_importacion_candidato ON detalle_importacion_candidato (id_candidato);
CREATE INDEX idx_requisito_competencia ON requisito_competencia_puesto (id_competencia);
CREATE INDEX idx_factor_competencia_orden ON factor (id_competencia, nro_orden);
CREATE INDEX idx_pregunta_factor ON pregunta (id_factor);
CREATE INDEX idx_pregunta_opcion ON pregunta (id_opcion_respuesta);
CREATE INDEX idx_ponderacion_item ON ponderacion_pregunta_opcion (id_item);
CREATE INDEX idx_proceso_puesto ON proceso_evaluacion (id_puesto);
CREATE INDEX idx_cuestionario_proceso_estado ON cuestionario (id_proceso_evaluacion, estado);
CREATE INDEX idx_cuestionario_candidato ON cuestionario (id_candidato);
CREATE INDEX idx_pregunta_cuestionario_pregunta ON pregunta_cuestionario (id_pregunta);
CREATE INDEX idx_respuesta_item ON respuesta_candidato (id_item);
CREATE INDEX idx_resultado_competencia_competencia ON resultado_competencia (id_competencia);
CREATE INDEX idx_acceso_cuestionario_fecha ON acceso_cuestionario (id_cuestionario, fecha_hora_ingreso DESC);
CREATE INDEX idx_resultado_factor_factor ON resultado_factor (id_factor);
CREATE INDEX idx_auditoria_entidad_fecha ON registro_auditoria (entidad_afectada, id_entidad_afectada, fecha_hora DESC);
