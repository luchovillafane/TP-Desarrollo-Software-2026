-- Grupo 27 | Etapa 7 | Paso 6.5
-- PostgreSQL 17 / Flyway. No modificar V1.

CREATE EXTENSION IF NOT EXISTS pgcrypto;

-- consultor
ALTER TABLE consultor ALTER COLUMN usuario SET NOT NULL;
ALTER TABLE consultor ADD CONSTRAINT ck_consultor_usuario_texto CHECK (btrim(usuario) <> '');
ALTER TABLE consultor ALTER COLUMN apellido SET NOT NULL;
ALTER TABLE consultor ADD CONSTRAINT ck_consultor_apellido_texto CHECK (btrim(apellido) <> '');
ALTER TABLE consultor ALTER COLUMN nombre SET NOT NULL;
ALTER TABLE consultor ADD CONSTRAINT ck_consultor_nombre_texto CHECK (btrim(nombre) <> '');
ALTER TABLE consultor ALTER COLUMN activo SET NOT NULL;
ALTER TABLE consultor ALTER COLUMN activo SET DEFAULT TRUE;
ALTER TABLE consultor ADD CONSTRAINT uq_consultor_1 UNIQUE (usuario);

-- registro_auditoria
ALTER TABLE registro_auditoria ALTER COLUMN fecha_hora SET NOT NULL;
ALTER TABLE registro_auditoria ALTER COLUMN fecha_hora SET DEFAULT CURRENT_TIMESTAMP;
ALTER TABLE registro_auditoria ALTER COLUMN accion SET NOT NULL;
ALTER TABLE registro_auditoria ADD CONSTRAINT ck_registro_auditoria_accion_texto CHECK (btrim(accion) <> '');
ALTER TABLE registro_auditoria ADD CONSTRAINT ck_registro_auditoria_accion_enum CHECK (accion IN ('ALTA', 'MODIFICACION', 'BAJA_LOGICA', 'GENERACION_CUESTIONARIO', 'EXPORTACION_RESULTADOS'));
ALTER TABLE registro_auditoria ALTER COLUMN entidad_afectada SET NOT NULL;
ALTER TABLE registro_auditoria ADD CONSTRAINT ck_registro_auditoria_entidad_afectada_texto CHECK (btrim(entidad_afectada) <> '');
ALTER TABLE registro_auditoria ALTER COLUMN id_entidad_afectada SET NOT NULL;
ALTER TABLE registro_auditoria ALTER COLUMN id_consultor SET NOT NULL;
ALTER TABLE registro_auditoria ADD CONSTRAINT fk_registro_auditoria_id_consultor FOREIGN KEY (id_consultor) REFERENCES consultor (id_consultor) ON DELETE RESTRICT ON UPDATE NO ACTION;
ALTER TABLE registro_auditoria ADD CONSTRAINT ck_registro_auditoria_id_positivo CHECK (id_entidad_afectada > 0);

-- sesion
ALTER TABLE sesion ALTER COLUMN fecha_hora_inicio SET NOT NULL;
ALTER TABLE sesion ALTER COLUMN fecha_hora_inicio SET DEFAULT CURRENT_TIMESTAMP;
ALTER TABLE sesion ALTER COLUMN activa SET NOT NULL;
ALTER TABLE sesion ALTER COLUMN activa SET DEFAULT TRUE;
ALTER TABLE sesion ALTER COLUMN id_consultor SET NOT NULL;
ALTER TABLE sesion ADD CONSTRAINT fk_sesion_id_consultor FOREIGN KEY (id_consultor) REFERENCES consultor (id_consultor) ON DELETE RESTRICT ON UPDATE NO ACTION;
ALTER TABLE sesion ADD CONSTRAINT ck_sesion_fechas CHECK (fecha_hora_fin IS NULL OR fecha_hora_fin >= fecha_hora_inicio);
ALTER TABLE sesion ADD CONSTRAINT ck_sesion_activa_fin CHECK (activa = (fecha_hora_fin IS NULL));

-- empresa
ALTER TABLE empresa ALTER COLUMN nombre SET NOT NULL;
ALTER TABLE empresa ADD CONSTRAINT ck_empresa_nombre_texto CHECK (btrim(nombre) <> '');
ALTER TABLE empresa ALTER COLUMN activa SET NOT NULL;
ALTER TABLE empresa ALTER COLUMN activa SET DEFAULT TRUE;

-- puesto
ALTER TABLE puesto ALTER COLUMN codigo SET NOT NULL;
ALTER TABLE puesto ADD CONSTRAINT ck_puesto_codigo_texto CHECK (btrim(codigo) <> '');
ALTER TABLE puesto ALTER COLUMN nombre SET NOT NULL;
ALTER TABLE puesto ADD CONSTRAINT ck_puesto_nombre_texto CHECK (btrim(nombre) <> '');
ALTER TABLE puesto ALTER COLUMN eliminado SET NOT NULL;
ALTER TABLE puesto ALTER COLUMN eliminado SET DEFAULT FALSE;
ALTER TABLE puesto ALTER COLUMN id_empresa SET NOT NULL;
ALTER TABLE puesto ADD CONSTRAINT fk_puesto_id_empresa FOREIGN KEY (id_empresa) REFERENCES empresa (id_empresa) ON DELETE RESTRICT ON UPDATE NO ACTION;
ALTER TABLE puesto ADD CONSTRAINT uq_puesto_1 UNIQUE (codigo);

-- exportacion_resultados
ALTER TABLE exportacion_resultados ALTER COLUMN fecha_hora SET NOT NULL;
ALTER TABLE exportacion_resultados ALTER COLUMN fecha_hora SET DEFAULT CURRENT_TIMESTAMP;
ALTER TABLE exportacion_resultados ALTER COLUMN nombre_archivo SET NOT NULL;
ALTER TABLE exportacion_resultados ADD CONSTRAINT ck_exportacion_resultados_nombre_archivo_texto CHECK (btrim(nombre_archivo) <> '');
ALTER TABLE exportacion_resultados ALTER COLUMN id_puesto SET NOT NULL;
ALTER TABLE exportacion_resultados ADD CONSTRAINT fk_exportacion_resultados_id_puesto FOREIGN KEY (id_puesto) REFERENCES puesto (id_puesto) ON DELETE RESTRICT ON UPDATE NO ACTION;

-- importacion_candidatos
ALTER TABLE importacion_candidatos ALTER COLUMN fecha_hora SET NOT NULL;
ALTER TABLE importacion_candidatos ALTER COLUMN fecha_hora SET DEFAULT CURRENT_TIMESTAMP;
ALTER TABLE importacion_candidatos ALTER COLUMN nombre_archivo SET NOT NULL;
ALTER TABLE importacion_candidatos ADD CONSTRAINT ck_importacion_candidatos_nombre_archivo_texto CHECK (btrim(nombre_archivo) <> '');

-- detalle_importacion_candidato
ALTER TABLE detalle_importacion_candidato ALTER COLUMN nro_fila SET NOT NULL;
ALTER TABLE detalle_importacion_candidato ALTER COLUMN resultado SET NOT NULL;
ALTER TABLE detalle_importacion_candidato ADD CONSTRAINT ck_detalle_importacion_candidato_resultado_texto CHECK (btrim(resultado) <> '');
ALTER TABLE detalle_importacion_candidato ADD CONSTRAINT ck_detalle_importacion_candidato_resultado_enum CHECK (resultado IN ('CREADO', 'ACTUALIZADO', 'ELIMINADO', 'RECHAZADO'));
ALTER TABLE detalle_importacion_candidato ALTER COLUMN id_importacion SET NOT NULL;
ALTER TABLE detalle_importacion_candidato ADD CONSTRAINT fk_detalle_importacion_candidato_id_importacion FOREIGN KEY (id_importacion) REFERENCES importacion_candidatos (id_importacion) ON DELETE RESTRICT ON UPDATE NO ACTION;
ALTER TABLE detalle_importacion_candidato ADD CONSTRAINT fk_detalle_importacion_candidato_id_candidato FOREIGN KEY (id_candidato) REFERENCES candidato (id_candidato) ON DELETE RESTRICT ON UPDATE NO ACTION;
ALTER TABLE detalle_importacion_candidato ADD CONSTRAINT uq_detalle_importacion_candidato_1 UNIQUE (id_importacion,nro_fila);
ALTER TABLE detalle_importacion_candidato ADD CONSTRAINT ck_detalle_importacion_candidato_fila CHECK (nro_fila > 0);
ALTER TABLE detalle_importacion_candidato ADD CONSTRAINT ck_detalle_importacion_candidato_candidato CHECK (resultado = 'RECHAZADO' OR id_candidato IS NOT NULL);

-- candidato
ALTER TABLE candidato ALTER COLUMN nro_candidato SET NOT NULL;
ALTER TABLE candidato ADD CONSTRAINT ck_candidato_nro_candidato_texto CHECK (btrim(nro_candidato) <> '');
ALTER TABLE candidato ALTER COLUMN apellido SET NOT NULL;
ALTER TABLE candidato ADD CONSTRAINT ck_candidato_apellido_texto CHECK (btrim(apellido) <> '');
ALTER TABLE candidato ALTER COLUMN nombre SET NOT NULL;
ALTER TABLE candidato ADD CONSTRAINT ck_candidato_nombre_texto CHECK (btrim(nombre) <> '');
ALTER TABLE candidato ALTER COLUMN tipo_documento SET NOT NULL;
ALTER TABLE candidato ADD CONSTRAINT ck_candidato_tipo_documento_texto CHECK (btrim(tipo_documento) <> '');
ALTER TABLE candidato ADD CONSTRAINT ck_candidato_tipo_documento_enum CHECK (tipo_documento IN ('DNI', 'LE', 'LC', 'PP'));
ALTER TABLE candidato ALTER COLUMN nro_documento SET NOT NULL;
ALTER TABLE candidato ADD CONSTRAINT ck_candidato_nro_documento_texto CHECK (btrim(nro_documento) <> '');
ALTER TABLE candidato ADD CONSTRAINT ck_candidato_genero_enum CHECK (genero IN ('H', 'M'));
ALTER TABLE candidato ALTER COLUMN eliminado SET NOT NULL;
ALTER TABLE candidato ALTER COLUMN eliminado SET DEFAULT FALSE;
ALTER TABLE candidato ADD CONSTRAINT uq_candidato_1 UNIQUE (nro_candidato);
ALTER TABLE candidato ADD CONSTRAINT uq_candidato_2 UNIQUE (tipo_documento,nro_documento);

-- solicitud_generacion_ia
ALTER TABLE solicitud_generacion_ia ALTER COLUMN fecha_hora SET NOT NULL;
ALTER TABLE solicitud_generacion_ia ALTER COLUMN fecha_hora SET DEFAULT CURRENT_TIMESTAMP;
ALTER TABLE solicitud_generacion_ia ALTER COLUMN prompt SET NOT NULL;
ALTER TABLE solicitud_generacion_ia ADD CONSTRAINT ck_solicitud_generacion_ia_prompt_texto CHECK (btrim(prompt) <> '');
ALTER TABLE solicitud_generacion_ia ALTER COLUMN tipo_solicitud SET NOT NULL;
ALTER TABLE solicitud_generacion_ia ADD CONSTRAINT ck_solicitud_generacion_ia_tipo_solicitud_texto CHECK (btrim(tipo_solicitud) <> '');
ALTER TABLE solicitud_generacion_ia ALTER COLUMN estado SET NOT NULL;
ALTER TABLE solicitud_generacion_ia ADD CONSTRAINT ck_solicitud_generacion_ia_estado_texto CHECK (btrim(estado) <> '');

-- resultado_generacion_ia
ALTER TABLE resultado_generacion_ia ALTER COLUMN contenido_generado SET NOT NULL;
ALTER TABLE resultado_generacion_ia ADD CONSTRAINT ck_resultado_generacion_ia_contenido_generado_texto CHECK (btrim(contenido_generado) <> '');
ALTER TABLE resultado_generacion_ia ALTER COLUMN aceptado SET NOT NULL;
ALTER TABLE resultado_generacion_ia ALTER COLUMN aceptado SET DEFAULT FALSE;
ALTER TABLE resultado_generacion_ia ALTER COLUMN id_solicitud SET NOT NULL;
ALTER TABLE resultado_generacion_ia ADD CONSTRAINT fk_resultado_generacion_ia_id_solicitud FOREIGN KEY (id_solicitud) REFERENCES solicitud_generacion_ia (id_solicitud) ON DELETE RESTRICT ON UPDATE NO ACTION;
ALTER TABLE resultado_generacion_ia ADD CONSTRAINT uq_resultado_generacion_ia_1 UNIQUE (id_solicitud);

-- requisito_competencia_puesto
ALTER TABLE requisito_competencia_puesto ALTER COLUMN puntaje_minimo SET NOT NULL;
ALTER TABLE requisito_competencia_puesto ALTER COLUMN id_puesto SET NOT NULL;
ALTER TABLE requisito_competencia_puesto ADD CONSTRAINT fk_requisito_competencia_puesto_id_puesto FOREIGN KEY (id_puesto) REFERENCES puesto (id_puesto) ON DELETE RESTRICT ON UPDATE NO ACTION;
ALTER TABLE requisito_competencia_puesto ALTER COLUMN id_competencia SET NOT NULL;
ALTER TABLE requisito_competencia_puesto ADD CONSTRAINT fk_requisito_competencia_puesto_id_competencia FOREIGN KEY (id_competencia) REFERENCES competencia (id_competencia) ON DELETE RESTRICT ON UPDATE NO ACTION;
ALTER TABLE requisito_competencia_puesto ADD CONSTRAINT uq_requisito_competencia_puesto_1 UNIQUE (id_puesto,id_competencia);
ALTER TABLE requisito_competencia_puesto ADD CONSTRAINT ck_requisito_competencia_puesto_puntaje CHECK (puntaje_minimo BETWEEN 0 AND 10);

-- competencia
ALTER TABLE competencia ALTER COLUMN codigo SET NOT NULL;
ALTER TABLE competencia ADD CONSTRAINT ck_competencia_codigo_texto CHECK (btrim(codigo) <> '');
ALTER TABLE competencia ALTER COLUMN nombre SET NOT NULL;
ALTER TABLE competencia ADD CONSTRAINT ck_competencia_nombre_texto CHECK (btrim(nombre) <> '');
ALTER TABLE competencia ALTER COLUMN tipo SET NOT NULL;
ALTER TABLE competencia ADD CONSTRAINT ck_competencia_tipo_texto CHECK (btrim(tipo) <> '');
ALTER TABLE competencia ADD CONSTRAINT ck_competencia_tipo_enum CHECK (tipo IN ('TECNICA', 'ACTITUDINAL'));
ALTER TABLE competencia ALTER COLUMN eliminado SET NOT NULL;
ALTER TABLE competencia ALTER COLUMN eliminado SET DEFAULT FALSE;
ALTER TABLE competencia ADD CONSTRAINT uq_competencia_1 UNIQUE (codigo);

-- factor
ALTER TABLE factor ALTER COLUMN codigo SET NOT NULL;
ALTER TABLE factor ADD CONSTRAINT ck_factor_codigo_texto CHECK (btrim(codigo) <> '');
ALTER TABLE factor ALTER COLUMN nombre SET NOT NULL;
ALTER TABLE factor ADD CONSTRAINT ck_factor_nombre_texto CHECK (btrim(nombre) <> '');
ALTER TABLE factor ALTER COLUMN nro_orden SET NOT NULL;
ALTER TABLE factor ALTER COLUMN eliminado SET NOT NULL;
ALTER TABLE factor ALTER COLUMN eliminado SET DEFAULT FALSE;
ALTER TABLE factor ALTER COLUMN id_competencia SET NOT NULL;
ALTER TABLE factor ADD CONSTRAINT fk_factor_id_competencia FOREIGN KEY (id_competencia) REFERENCES competencia (id_competencia) ON DELETE RESTRICT ON UPDATE NO ACTION;
ALTER TABLE factor ADD CONSTRAINT uq_factor_1 UNIQUE (codigo);
ALTER TABLE factor ADD CONSTRAINT ck_factor_orden CHECK (nro_orden > 0);

-- pregunta
ALTER TABLE pregunta ALTER COLUMN nombre SET NOT NULL;
ALTER TABLE pregunta ADD CONSTRAINT ck_pregunta_nombre_texto CHECK (btrim(nombre) <> '');
ALTER TABLE pregunta ALTER COLUMN enunciado SET NOT NULL;
ALTER TABLE pregunta ADD CONSTRAINT ck_pregunta_enunciado_texto CHECK (btrim(enunciado) <> '');
ALTER TABLE pregunta ALTER COLUMN eliminado SET NOT NULL;
ALTER TABLE pregunta ALTER COLUMN eliminado SET DEFAULT FALSE;
ALTER TABLE pregunta ALTER COLUMN id_factor SET NOT NULL;
ALTER TABLE pregunta ADD CONSTRAINT fk_pregunta_id_factor FOREIGN KEY (id_factor) REFERENCES factor (id_factor) ON DELETE RESTRICT ON UPDATE NO ACTION;
ALTER TABLE pregunta ALTER COLUMN id_opcion_respuesta SET NOT NULL;
ALTER TABLE pregunta ADD CONSTRAINT fk_pregunta_id_opcion_respuesta FOREIGN KEY (id_opcion_respuesta) REFERENCES opcion_respuesta (id_opcion_respuesta) ON DELETE RESTRICT ON UPDATE NO ACTION;
ALTER TABLE pregunta ADD CONSTRAINT ck_pregunta_long_enunciado CHECK (char_length(enunciado) <= 2000);
ALTER TABLE pregunta ADD CONSTRAINT ck_pregunta_long_descripcion CHECK (descripcion IS NULL OR char_length(descripcion) <= 2000);

-- opcion_respuesta
ALTER TABLE opcion_respuesta ALTER COLUMN nombre SET NOT NULL;
ALTER TABLE opcion_respuesta ADD CONSTRAINT ck_opcion_respuesta_nombre_texto CHECK (btrim(nombre) <> '');
ALTER TABLE opcion_respuesta ALTER COLUMN eliminado SET NOT NULL;
ALTER TABLE opcion_respuesta ALTER COLUMN eliminado SET DEFAULT FALSE;

-- item_opcion_respuesta
ALTER TABLE item_opcion_respuesta ALTER COLUMN orden_visualizacion SET NOT NULL;
ALTER TABLE item_opcion_respuesta ALTER COLUMN descripcion SET NOT NULL;
ALTER TABLE item_opcion_respuesta ADD CONSTRAINT ck_item_opcion_respuesta_descripcion_texto CHECK (btrim(descripcion) <> '');
ALTER TABLE item_opcion_respuesta ALTER COLUMN id_opcion_respuesta SET NOT NULL;
ALTER TABLE item_opcion_respuesta ADD CONSTRAINT fk_item_opcion_respuesta_id_opcion_respuesta FOREIGN KEY (id_opcion_respuesta) REFERENCES opcion_respuesta (id_opcion_respuesta) ON DELETE RESTRICT ON UPDATE NO ACTION;
ALTER TABLE item_opcion_respuesta ADD CONSTRAINT uq_item_opcion_respuesta_1 UNIQUE (id_opcion_respuesta,orden_visualizacion);
ALTER TABLE item_opcion_respuesta ADD CONSTRAINT ck_item_opcion_respuesta_orden CHECK (orden_visualizacion > 0);

-- ponderacion_pregunta_opcion
ALTER TABLE ponderacion_pregunta_opcion ALTER COLUMN ponderacion SET NOT NULL;
ALTER TABLE ponderacion_pregunta_opcion ALTER COLUMN id_pregunta SET NOT NULL;
ALTER TABLE ponderacion_pregunta_opcion ADD CONSTRAINT fk_ponderacion_pregunta_opcion_id_pregunta FOREIGN KEY (id_pregunta) REFERENCES pregunta (id_pregunta) ON DELETE RESTRICT ON UPDATE NO ACTION;
ALTER TABLE ponderacion_pregunta_opcion ALTER COLUMN id_item SET NOT NULL;
ALTER TABLE ponderacion_pregunta_opcion ADD CONSTRAINT fk_ponderacion_pregunta_opcion_id_item FOREIGN KEY (id_item) REFERENCES item_opcion_respuesta (id_item) ON DELETE RESTRICT ON UPDATE NO ACTION;
ALTER TABLE ponderacion_pregunta_opcion ADD CONSTRAINT uq_ponderacion_pregunta_opcion_1 UNIQUE (id_pregunta,id_item);
ALTER TABLE ponderacion_pregunta_opcion ADD CONSTRAINT ck_ponderacion_pregunta_opcion_rango CHECK (ponderacion BETWEEN 0 AND 10);

-- proceso_evaluacion
ALTER TABLE proceso_evaluacion ALTER COLUMN fecha_creacion SET NOT NULL;
ALTER TABLE proceso_evaluacion ALTER COLUMN fecha_creacion SET DEFAULT CURRENT_TIMESTAMP;
ALTER TABLE proceso_evaluacion ALTER COLUMN estado SET NOT NULL;
ALTER TABLE proceso_evaluacion ADD CONSTRAINT ck_proceso_evaluacion_estado_texto CHECK (btrim(estado) <> '');
ALTER TABLE proceso_evaluacion ADD CONSTRAINT ck_proceso_evaluacion_estado_enum CHECK (estado IN ('CREADO', 'EN_CURSO', 'FINALIZADO', 'CANCELADO'));
ALTER TABLE proceso_evaluacion ALTER COLUMN nombre_evaluacion SET NOT NULL;
ALTER TABLE proceso_evaluacion ADD CONSTRAINT ck_proceso_evaluacion_nombre_evaluacion_texto CHECK (btrim(nombre_evaluacion) <> '');
ALTER TABLE proceso_evaluacion ALTER COLUMN id_puesto SET NOT NULL;
ALTER TABLE proceso_evaluacion ADD CONSTRAINT fk_proceso_evaluacion_id_puesto FOREIGN KEY (id_puesto) REFERENCES puesto (id_puesto) ON DELETE RESTRICT ON UPDATE NO ACTION;
ALTER TABLE proceso_evaluacion ADD CONSTRAINT ck_proceso_evaluacion_fechas CHECK (fecha_cierre IS NULL OR (fecha_inicio IS NOT NULL AND fecha_cierre >= fecha_inicio));

-- cuestionario
ALTER TABLE cuestionario ALTER COLUMN clave_acceso SET NOT NULL;
ALTER TABLE cuestionario ADD CONSTRAINT ck_cuestionario_clave_acceso_texto CHECK (btrim(clave_acceso) <> '');
ALTER TABLE cuestionario ALTER COLUMN estado SET NOT NULL;
ALTER TABLE cuestionario ADD CONSTRAINT ck_cuestionario_estado_texto CHECK (btrim(estado) <> '');
ALTER TABLE cuestionario ADD CONSTRAINT ck_cuestionario_estado_enum CHECK (estado IN ('ACTIVO', 'EN_PROCESO', 'COMPLETO', 'INCOMPLETO', 'SIN_CONTESTAR', 'CANCELADO'));
ALTER TABLE cuestionario ALTER COLUMN fecha_generacion SET NOT NULL;
ALTER TABLE cuestionario ALTER COLUMN fecha_generacion SET DEFAULT CURRENT_TIMESTAMP;
ALTER TABLE cuestionario ALTER COLUMN fecha_cambio_estado SET NOT NULL;
ALTER TABLE cuestionario ALTER COLUMN fecha_cambio_estado SET DEFAULT CURRENT_TIMESTAMP;
ALTER TABLE cuestionario ALTER COLUMN maximo_accesos SET NOT NULL;
ALTER TABLE cuestionario ALTER COLUMN cantidad_preguntas_por_bloque SET NOT NULL;
ALTER TABLE cuestionario ALTER COLUMN id_proceso_evaluacion SET NOT NULL;
ALTER TABLE cuestionario ADD CONSTRAINT fk_cuestionario_id_proceso_evaluacion FOREIGN KEY (id_proceso_evaluacion) REFERENCES proceso_evaluacion (id_proceso_evaluacion) ON DELETE RESTRICT ON UPDATE NO ACTION;
ALTER TABLE cuestionario ALTER COLUMN id_candidato SET NOT NULL;
ALTER TABLE cuestionario ADD CONSTRAINT fk_cuestionario_id_candidato FOREIGN KEY (id_candidato) REFERENCES candidato (id_candidato) ON DELETE RESTRICT ON UPDATE NO ACTION;
ALTER TABLE cuestionario ADD CONSTRAINT ck_cuestionario_accesos CHECK (maximo_accesos > 0);
ALTER TABLE cuestionario ADD CONSTRAINT ck_cuestionario_preguntas_bloque CHECK (cantidad_preguntas_por_bloque > 0);
ALTER TABLE cuestionario ADD CONSTRAINT ck_cuestionario_inicio CHECK (fecha_inicio IS NULL OR fecha_inicio >= fecha_generacion);
ALTER TABLE cuestionario ADD CONSTRAINT ck_cuestionario_fin CHECK (fecha_finalizacion IS NULL OR (fecha_inicio IS NOT NULL AND fecha_finalizacion >= fecha_inicio));
ALTER TABLE cuestionario ADD CONSTRAINT ck_cuestionario_completo CHECK (estado <> 'COMPLETO' OR fecha_finalizacion IS NOT NULL);

-- bloque_cuestionario
ALTER TABLE bloque_cuestionario ALTER COLUMN numero_bloque SET NOT NULL;
ALTER TABLE bloque_cuestionario ALTER COLUMN estado SET NOT NULL;
ALTER TABLE bloque_cuestionario ADD CONSTRAINT ck_bloque_cuestionario_estado_texto CHECK (btrim(estado) <> '');
ALTER TABLE bloque_cuestionario ADD CONSTRAINT ck_bloque_cuestionario_estado_enum CHECK (estado IN ('PENDIENTE', 'EN_PROCESO', 'CERRADO'));
ALTER TABLE bloque_cuestionario ALTER COLUMN id_cuestionario SET NOT NULL;
ALTER TABLE bloque_cuestionario ADD CONSTRAINT fk_bloque_cuestionario_id_cuestionario FOREIGN KEY (id_cuestionario) REFERENCES cuestionario (id_cuestionario) ON DELETE RESTRICT ON UPDATE NO ACTION;
ALTER TABLE bloque_cuestionario ADD CONSTRAINT uq_bloque_cuestionario_1 UNIQUE (id_cuestionario,numero_bloque);
ALTER TABLE bloque_cuestionario ADD CONSTRAINT ck_bloque_cuestionario_numero CHECK (numero_bloque > 0);
ALTER TABLE bloque_cuestionario ADD CONSTRAINT ck_bloque_cuestionario_fechas CHECK (fecha_cierre IS NULL OR (fecha_apertura IS NOT NULL AND fecha_cierre >= fecha_apertura));

-- pregunta_cuestionario
ALTER TABLE pregunta_cuestionario ALTER COLUMN orden_global SET NOT NULL;
ALTER TABLE pregunta_cuestionario ALTER COLUMN orden_en_bloque SET NOT NULL;
ALTER TABLE pregunta_cuestionario ALTER COLUMN id_bloque SET NOT NULL;
ALTER TABLE pregunta_cuestionario ADD CONSTRAINT fk_pregunta_cuestionario_id_bloque FOREIGN KEY (id_bloque) REFERENCES bloque_cuestionario (id_bloque) ON DELETE RESTRICT ON UPDATE NO ACTION;
ALTER TABLE pregunta_cuestionario ALTER COLUMN id_pregunta SET NOT NULL;
ALTER TABLE pregunta_cuestionario ADD CONSTRAINT fk_pregunta_cuestionario_id_pregunta FOREIGN KEY (id_pregunta) REFERENCES pregunta (id_pregunta) ON DELETE RESTRICT ON UPDATE NO ACTION;
ALTER TABLE pregunta_cuestionario ADD CONSTRAINT uq_pregunta_cuestionario_1 UNIQUE (id_bloque,orden_en_bloque);
ALTER TABLE pregunta_cuestionario ADD CONSTRAINT ck_pregunta_cuestionario_orden_global CHECK (orden_global > 0);
ALTER TABLE pregunta_cuestionario ADD CONSTRAINT ck_pregunta_cuestionario_orden_bloque CHECK (orden_en_bloque > 0);

-- respuesta_candidato
ALTER TABLE respuesta_candidato ALTER COLUMN fecha_hora SET NOT NULL;
ALTER TABLE respuesta_candidato ALTER COLUMN fecha_hora SET DEFAULT CURRENT_TIMESTAMP;
ALTER TABLE respuesta_candidato ALTER COLUMN puntaje_obtenido SET NOT NULL;
ALTER TABLE respuesta_candidato ALTER COLUMN id_pregunta_cuestionario SET NOT NULL;
ALTER TABLE respuesta_candidato ADD CONSTRAINT fk_respuesta_candidato_id_pregunta_cuestionario FOREIGN KEY (id_pregunta_cuestionario) REFERENCES pregunta_cuestionario (id_pregunta_cuestionario) ON DELETE RESTRICT ON UPDATE NO ACTION;
ALTER TABLE respuesta_candidato ALTER COLUMN id_item SET NOT NULL;
ALTER TABLE respuesta_candidato ADD CONSTRAINT fk_respuesta_candidato_id_item FOREIGN KEY (id_item) REFERENCES item_opcion_respuesta (id_item) ON DELETE RESTRICT ON UPDATE NO ACTION;
ALTER TABLE respuesta_candidato ADD CONSTRAINT uq_respuesta_candidato_1 UNIQUE (id_pregunta_cuestionario);
ALTER TABLE respuesta_candidato ADD CONSTRAINT ck_respuesta_candidato_puntaje CHECK (puntaje_obtenido BETWEEN 0 AND 10);

-- resultado_competencia
ALTER TABLE resultado_competencia ALTER COLUMN puntaje_requerido SET NOT NULL;
ALTER TABLE resultado_competencia ALTER COLUMN puntaje_obtenido SET NOT NULL;
ALTER TABLE resultado_competencia ALTER COLUMN id_cuestionario SET NOT NULL;
ALTER TABLE resultado_competencia ADD CONSTRAINT fk_resultado_competencia_id_cuestionario FOREIGN KEY (id_cuestionario) REFERENCES cuestionario (id_cuestionario) ON DELETE RESTRICT ON UPDATE NO ACTION;
ALTER TABLE resultado_competencia ALTER COLUMN id_competencia SET NOT NULL;
ALTER TABLE resultado_competencia ADD CONSTRAINT fk_resultado_competencia_id_competencia FOREIGN KEY (id_competencia) REFERENCES competencia (id_competencia) ON DELETE RESTRICT ON UPDATE NO ACTION;
ALTER TABLE resultado_competencia ADD CONSTRAINT uq_resultado_competencia_1 UNIQUE (id_cuestionario,id_competencia);
ALTER TABLE resultado_competencia ADD CONSTRAINT ck_resultado_competencia_requerido CHECK (puntaje_requerido BETWEEN 0 AND 10);
ALTER TABLE resultado_competencia ADD CONSTRAINT ck_resultado_competencia_obtenido CHECK (puntaje_obtenido BETWEEN 0 AND 10);

-- acceso_cuestionario
ALTER TABLE acceso_cuestionario ALTER COLUMN fecha_hora_ingreso SET NOT NULL;
ALTER TABLE acceso_cuestionario ALTER COLUMN fecha_hora_ingreso SET DEFAULT CURRENT_TIMESTAMP;
ALTER TABLE acceso_cuestionario ALTER COLUMN id_cuestionario SET NOT NULL;
ALTER TABLE acceso_cuestionario ADD CONSTRAINT fk_acceso_cuestionario_id_cuestionario FOREIGN KEY (id_cuestionario) REFERENCES cuestionario (id_cuestionario) ON DELETE RESTRICT ON UPDATE NO ACTION;

-- resultado_factor
ALTER TABLE resultado_factor ALTER COLUMN puntaje_obtenido SET NOT NULL;
ALTER TABLE resultado_factor ALTER COLUMN id_resultado_competencia SET NOT NULL;
ALTER TABLE resultado_factor ADD CONSTRAINT fk_resultado_factor_id_resultado_competencia FOREIGN KEY (id_resultado_competencia) REFERENCES resultado_competencia (id_resultado_competencia) ON DELETE RESTRICT ON UPDATE NO ACTION;
ALTER TABLE resultado_factor ALTER COLUMN id_factor SET NOT NULL;
ALTER TABLE resultado_factor ADD CONSTRAINT fk_resultado_factor_id_factor FOREIGN KEY (id_factor) REFERENCES factor (id_factor) ON DELETE RESTRICT ON UPDATE NO ACTION;
ALTER TABLE resultado_factor ADD CONSTRAINT uq_resultado_factor_1 UNIQUE (id_resultado_competencia,id_factor);
ALTER TABLE resultado_factor ADD CONSTRAINT ck_resultado_factor_puntaje CHECK (puntaje_obtenido BETWEEN 0 AND 10);

-- Unicidad parcial (incluye huella SHA-256 del enunciado normalizado).
CREATE UNIQUE INDEX uq_pregunta_nombre_vigente
ON pregunta (id_factor, lower(btrim(nombre))) WHERE eliminado = FALSE;
CREATE UNIQUE INDEX uq_pregunta_enunciado_vigente
ON pregunta (id_factor, digest(lower(btrim(enunciado)), 'sha256')) WHERE eliminado = FALSE;
CREATE UNIQUE INDEX uq_cuestionario_activo_candidato
ON cuestionario (id_candidato) WHERE estado IN ('ACTIVO','EN_PROCESO');

-- Ponderaciones: validacion del estado final, incluidos cambios de catalogo.
-- Serializar escrituras del pequeno catalogo de esta etapa antes de tocar filas.
-- Las transacciones de escritura usan READ COMMITTED (default de PostgreSQL).
-- La transaccion de lectura del CU028 puede seguir usando REPEATABLE READ.
CREATE FUNCTION g27_serializar_catalogo() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    IF current_setting('transaction_isolation') <> 'read committed' THEN
        RAISE EXCEPTION 'Las escrituras de preguntas, items y ponderaciones requieren READ COMMITTED' USING ERRCODE = '0A000';
    END IF;
    PERFORM pg_advisory_xact_lock(2707, 65);
    RETURN NULL;
END;
$$;

CREATE FUNCTION g27_validar_ponderaciones(p_id INTEGER) RETURNS void LANGUAGE plpgsql AS $$
DECLARE
    opcion INTEGER;
    cantidad_items BIGINT;
    cantidad_pesos BIGINT;
    cantidad_validos BIGINT;
    suma NUMERIC;
BEGIN
    SELECT id_opcion_respuesta INTO opcion FROM pregunta WHERE id_pregunta = p_id;
    IF NOT FOUND THEN RETURN; END IF;
    SELECT count(*) INTO cantidad_items FROM item_opcion_respuesta WHERE id_opcion_respuesta = opcion;
    SELECT count(*), count(*) FILTER (WHERE i.id_opcion_respuesta = opcion), coalesce(sum(p.ponderacion), 0)
      INTO cantidad_pesos, cantidad_validos, suma
      FROM ponderacion_pregunta_opcion p JOIN item_opcion_respuesta i ON i.id_item = p.id_item
     WHERE p.id_pregunta = p_id;
    IF cantidad_items < 2 OR cantidad_pesos <> cantidad_items OR cantidad_validos <> cantidad_items OR suma <> 10 THEN
        RAISE EXCEPTION 'Ponderaciones invalidas para pregunta %: items %, pesos %, validos %, suma %',
            p_id, cantidad_items, cantidad_pesos, cantidad_validos, suma USING ERRCODE = '23514';
    END IF;
END;
$$;

CREATE FUNCTION g27_control_pregunta() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    PERFORM g27_validar_ponderaciones(NEW.id_pregunta);
    RETURN NULL;
END;
$$;

CREATE FUNCTION g27_control_ponderacion() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    IF TG_OP <> 'INSERT' THEN PERFORM g27_validar_ponderaciones(OLD.id_pregunta); END IF;
    IF TG_OP <> 'DELETE' THEN PERFORM g27_validar_ponderaciones(NEW.id_pregunta); END IF;
    RETURN NULL;
END;
$$;

CREATE FUNCTION g27_validar_opcion(p_opcion INTEGER) RETURNS void LANGUAGE plpgsql AS $$
DECLARE p RECORD;
BEGIN
    FOR p IN SELECT id_pregunta FROM pregunta WHERE id_opcion_respuesta = p_opcion LOOP
        PERFORM g27_validar_ponderaciones(p.id_pregunta);
    END LOOP;
END;
$$;

CREATE FUNCTION g27_control_item() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    IF TG_OP <> 'INSERT' THEN PERFORM g27_validar_opcion(OLD.id_opcion_respuesta); END IF;
    IF TG_OP <> 'DELETE' THEN PERFORM g27_validar_opcion(NEW.id_opcion_respuesta); END IF;
    RETURN NULL;
END;
$$;

CREATE TRIGGER g27_lock_pregunta BEFORE INSERT OR UPDATE OR DELETE ON pregunta
FOR EACH STATEMENT EXECUTE FUNCTION g27_serializar_catalogo();
CREATE TRIGGER g27_lock_ponderacion BEFORE INSERT OR UPDATE OR DELETE ON ponderacion_pregunta_opcion
FOR EACH STATEMENT EXECUTE FUNCTION g27_serializar_catalogo();
CREATE TRIGGER g27_lock_item BEFORE INSERT OR UPDATE OR DELETE ON item_opcion_respuesta
FOR EACH STATEMENT EXECUTE FUNCTION g27_serializar_catalogo();

CREATE CONSTRAINT TRIGGER g27_ck_pregunta_ponderaciones
AFTER INSERT OR UPDATE ON pregunta
DEFERRABLE INITIALLY DEFERRED FOR EACH ROW EXECUTE FUNCTION g27_control_pregunta();
CREATE CONSTRAINT TRIGGER g27_ck_ponderacion_conjunto
AFTER INSERT OR UPDATE OR DELETE ON ponderacion_pregunta_opcion
DEFERRABLE INITIALLY DEFERRED FOR EACH ROW EXECUTE FUNCTION g27_control_ponderacion();
CREATE CONSTRAINT TRIGGER g27_ck_item_catalogo
AFTER INSERT OR UPDATE OR DELETE ON item_opcion_respuesta
DEFERRABLE INITIALLY DEFERRED FOR EACH ROW EXECUTE FUNCTION g27_control_item();

-- TRUNCATE no dispara triggers por fila: prohibirlo sobre la tabla de pesos.
CREATE FUNCTION g27_no_truncar_ponderaciones() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    RAISE EXCEPTION 'No se permite TRUNCATE de ponderaciones; usar operaciones transaccionales' USING ERRCODE = '0A000';
END;
$$;
CREATE TRIGGER g27_no_truncate_pesos BEFORE TRUNCATE ON ponderacion_pregunta_opcion
FOR EACH STATEMENT EXECUTE FUNCTION g27_no_truncar_ponderaciones();

-- Pendientes en los gestores: vigencia, auditoria atomica, minimos de colecciones
-- fuera del alcance, pertenencia de factor a resultado de competencia al registrar,
-- opciones historicas, maximo de accesos y coherencia de cuestionarios completos.
