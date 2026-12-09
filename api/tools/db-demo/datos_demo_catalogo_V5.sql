-- Grupo 27 - Datos ficticios de catalogo para instalacion nueva con V5.
-- No incluye evaluaciones ni cuestionarios antiguos; generarlos desde la aplicacion.
-- Ejecutar solo en base local vacia, con psql -X -v ON_ERROR_STOP=1.
\encoding UTF8
BEGIN ISOLATION LEVEL READ COMMITTED;
SET LOCAL lock_timeout = '10s';
SET LOCAL TIME ZONE 'UTC';
LOCK TABLE modelo_evaluacion, competencia_evaluacion, factor_evaluacion, pregunta_evaluacion, item_respuesta_evaluacion, acceso_cuestionario, bloque_cuestionario, candidato, competencia, consultor, cuestionario, detalle_importacion_candidato, empresa, exportacion_resultados, factor, importacion_candidatos, item_opcion_respuesta, opcion_respuesta, ponderacion_pregunta_opcion, pregunta, pregunta_cuestionario, proceso_evaluacion, puesto, registro_auditoria, requisito_competencia_puesto, respuesta_candidato, resultado_competencia, resultado_factor, resultado_generacion_ia, sesion, solicitud_generacion_ia IN ACCESS EXCLUSIVE MODE;
DO $$ BEGIN
    IF current_database() <> 'evaluaciones' THEN RAISE EXCEPTION 'Solo base local evaluaciones'; END IF;
    IF (SELECT count(*) FROM flyway_schema_history WHERE version IN ('1','2','3','4','5') AND success) <> 5 THEN RAISE EXCEPTION 'Faltan migraciones V1-V5'; END IF;
    IF EXISTS (SELECT 1 FROM competencia_evaluacion) OR EXISTS (SELECT 1 FROM factor_evaluacion) OR EXISTS (SELECT 1 FROM pregunta_evaluacion) OR EXISTS (SELECT 1 FROM item_respuesta_evaluacion) THEN RAISE EXCEPTION 'Carga demo cancelada: existen componentes historicos'; END IF;
    IF EXISTS (SELECT 1 FROM modelo_evaluacion) THEN RAISE EXCEPTION 'Carga demo cancelada: modelo_evaluacion no esta vacia'; END IF;
    IF EXISTS (SELECT 1 FROM consultor) THEN RAISE EXCEPTION 'Carga demo cancelada: consultor no esta vacia'; END IF;
    IF EXISTS (SELECT 1 FROM registro_auditoria) THEN RAISE EXCEPTION 'Carga demo cancelada: registro_auditoria no esta vacia'; END IF;
    IF EXISTS (SELECT 1 FROM sesion) THEN RAISE EXCEPTION 'Carga demo cancelada: sesion no esta vacia'; END IF;
    IF EXISTS (SELECT 1 FROM empresa) THEN RAISE EXCEPTION 'Carga demo cancelada: empresa no esta vacia'; END IF;
    IF EXISTS (SELECT 1 FROM puesto) THEN RAISE EXCEPTION 'Carga demo cancelada: puesto no esta vacia'; END IF;
    IF EXISTS (SELECT 1 FROM exportacion_resultados) THEN RAISE EXCEPTION 'Carga demo cancelada: exportacion_resultados no esta vacia'; END IF;
    IF EXISTS (SELECT 1 FROM importacion_candidatos) THEN RAISE EXCEPTION 'Carga demo cancelada: importacion_candidatos no esta vacia'; END IF;
    IF EXISTS (SELECT 1 FROM detalle_importacion_candidato) THEN RAISE EXCEPTION 'Carga demo cancelada: detalle_importacion_candidato no esta vacia'; END IF;
    IF EXISTS (SELECT 1 FROM candidato) THEN RAISE EXCEPTION 'Carga demo cancelada: candidato no esta vacia'; END IF;
    IF EXISTS (SELECT 1 FROM solicitud_generacion_ia) THEN RAISE EXCEPTION 'Carga demo cancelada: solicitud_generacion_ia no esta vacia'; END IF;
    IF EXISTS (SELECT 1 FROM resultado_generacion_ia) THEN RAISE EXCEPTION 'Carga demo cancelada: resultado_generacion_ia no esta vacia'; END IF;
    IF EXISTS (SELECT 1 FROM requisito_competencia_puesto) THEN RAISE EXCEPTION 'Carga demo cancelada: requisito_competencia_puesto no esta vacia'; END IF;
    IF EXISTS (SELECT 1 FROM competencia) THEN RAISE EXCEPTION 'Carga demo cancelada: competencia no esta vacia'; END IF;
    IF EXISTS (SELECT 1 FROM factor) THEN RAISE EXCEPTION 'Carga demo cancelada: factor no esta vacia'; END IF;
    IF EXISTS (SELECT 1 FROM pregunta) THEN RAISE EXCEPTION 'Carga demo cancelada: pregunta no esta vacia'; END IF;
    IF EXISTS (SELECT 1 FROM opcion_respuesta) THEN RAISE EXCEPTION 'Carga demo cancelada: opcion_respuesta no esta vacia'; END IF;
    IF EXISTS (SELECT 1 FROM item_opcion_respuesta) THEN RAISE EXCEPTION 'Carga demo cancelada: item_opcion_respuesta no esta vacia'; END IF;
    IF EXISTS (SELECT 1 FROM ponderacion_pregunta_opcion) THEN RAISE EXCEPTION 'Carga demo cancelada: ponderacion_pregunta_opcion no esta vacia'; END IF;
    IF EXISTS (SELECT 1 FROM proceso_evaluacion) THEN RAISE EXCEPTION 'Carga demo cancelada: proceso_evaluacion no esta vacia'; END IF;
    IF EXISTS (SELECT 1 FROM cuestionario) THEN RAISE EXCEPTION 'Carga demo cancelada: cuestionario no esta vacia'; END IF;
    IF EXISTS (SELECT 1 FROM bloque_cuestionario) THEN RAISE EXCEPTION 'Carga demo cancelada: bloque_cuestionario no esta vacia'; END IF;
    IF EXISTS (SELECT 1 FROM pregunta_cuestionario) THEN RAISE EXCEPTION 'Carga demo cancelada: pregunta_cuestionario no esta vacia'; END IF;
    IF EXISTS (SELECT 1 FROM respuesta_candidato) THEN RAISE EXCEPTION 'Carga demo cancelada: respuesta_candidato no esta vacia'; END IF;
    IF EXISTS (SELECT 1 FROM resultado_competencia) THEN RAISE EXCEPTION 'Carga demo cancelada: resultado_competencia no esta vacia'; END IF;
    IF EXISTS (SELECT 1 FROM acceso_cuestionario) THEN RAISE EXCEPTION 'Carga demo cancelada: acceso_cuestionario no esta vacia'; END IF;
    IF EXISTS (SELECT 1 FROM resultado_factor) THEN RAISE EXCEPTION 'Carga demo cancelada: resultado_factor no esta vacia'; END IF;
END; $$;

-- consultor: 2 registros
INSERT INTO consultor (id_consultor, usuario, apellido, nombre, email, activo) VALUES
    (1, 'consultor', 'PRUEBA', 'CONSULTOR', 'consultor@example.invalid', TRUE),
    (2, 'consultor_inactivo_demo', 'PRUEBA', 'INACTIVO', 'inactivo@example.invalid', FALSE);

-- empresa: 3 registros
INSERT INTO empresa (id_empresa, nombre, activa) VALUES
    (1, 'HORIZONTE DEMO', TRUE),
    (2, 'NEXO DEMO', TRUE),
    (3, 'TRAMA DEMO', TRUE);

-- puesto: 5 registros
INSERT INTO puesto (id_puesto, codigo, nombre, descripcion, eliminado, id_empresa) VALUES
    (1, 'DEMO-P01', 'ANALISTA DE SISTEMAS', 'PUESTO FICTICIO DE PRUEBA', FALSE, 1),
    (2, 'DEMO-P02', 'SOPORTE TECNICO', 'PUESTO FICTICIO DE PRUEBA', FALSE, 1),
    (3, 'DEMO-P03', 'COORDINADOR DE EQUIPO', 'PUESTO FICTICIO DE PRUEBA', FALSE, 2),
    (4, 'DEMO-P04', 'ANALISTA DE DATOS', 'PUESTO FICTICIO DE PRUEBA', FALSE, 3),
    (5, 'DEMO-P05', 'ASISTENTE ADMINISTRATIVO', 'PUESTO FICTICIO DE PRUEBA', FALSE, 3);

-- competencia: 6 registros
INSERT INTO competencia (id_competencia, codigo, nombre, descripcion, tipo, eliminado) VALUES
    (1, 'DEMO-C01', 'COMUNICACIÓN', 'COMPETENCIA FICTICIA', 'ACTITUDINAL', FALSE),
    (2, 'DEMO-C02', 'RESOLUCIÓN DE PROBLEMAS', 'COMPETENCIA FICTICIA', 'TECNICA', FALSE),
    (3, 'DEMO-C03', 'TRABAJO EN EQUIPO', 'COMPETENCIA FICTICIA', 'ACTITUDINAL', FALSE),
    (4, 'DEMO-C04', 'SOPORTE TÉCNICO', 'COMPETENCIA FICTICIA', 'TECNICA', FALSE),
    (5, 'DEMO-C05', 'ANÁLISIS DE DATOS', 'COMPETENCIA FICTICIA', 'TECNICA', FALSE),
    (6, 'DEMO-C06', 'ORGANIZACIÓN', 'COMPETENCIA FICTICIA', 'ACTITUDINAL', FALSE);

-- factor: 12 registros
INSERT INTO factor (id_factor, codigo, nombre, descripcion, nro_orden, eliminado, id_competencia) VALUES
    (1, 'DEMO-F011', 'ESCUCHA ACTIVA', 'FACTOR FICTICIO', 1, FALSE, 1),
    (2, 'DEMO-F012', 'CLARIDAD', 'FACTOR FICTICIO', 2, FALSE, 1),
    (3, 'DEMO-F021', 'ANÁLISIS', 'FACTOR FICTICIO', 1, FALSE, 2),
    (4, 'DEMO-F022', 'DECISIÓN', 'FACTOR FICTICIO', 2, FALSE, 2),
    (5, 'DEMO-F031', 'COOPERACIÓN', 'FACTOR FICTICIO', 1, FALSE, 3),
    (6, 'DEMO-F032', 'COORDINACIÓN', 'FACTOR FICTICIO', 2, FALSE, 3),
    (7, 'DEMO-F041', 'DIAGNÓSTICO', 'FACTOR FICTICIO', 1, FALSE, 4),
    (8, 'DEMO-F042', 'DOCUMENTACIÓN', 'FACTOR FICTICIO', 2, FALSE, 4),
    (9, 'DEMO-F051', 'CALIDAD DE DATOS', 'FACTOR FICTICIO', 1, FALSE, 5),
    (10, 'DEMO-F052', 'INTERPRETACIÓN', 'FACTOR FICTICIO', 2, FALSE, 5),
    (11, 'DEMO-F061', 'PLANIFICACIÓN', 'FACTOR FICTICIO', 1, FALSE, 6),
    (12, 'DEMO-F062', 'PRIORIZACIÓN', 'FACTOR FICTICIO', 2, FALSE, 6);

-- requisito_competencia_puesto: 10 registros
INSERT INTO requisito_competencia_puesto (id_requisito, puntaje_minimo, id_puesto, id_competencia) VALUES
    (1, 6, 1, 1),
    (2, 5, 1, 2),
    (3, 5, 2, 2),
    (4, 5, 2, 4),
    (5, 5, 3, 1),
    (6, 6, 3, 3),
    (7, 5, 4, 2),
    (8, 6, 4, 5),
    (9, 5, 5, 1),
    (10, 5, 5, 6);

-- opcion_respuesta: 3 registros
INSERT INTO opcion_respuesta (id_opcion_respuesta, nombre, descripcion, eliminado) VALUES
    (1, 'FRECUENCIA', 'ESCALA FICTICIA DE CINCO ÍTEMS', FALSE),
    (2, 'NIVEL DE DESEMPEÑO', 'ESCALA FICTICIA DE CINCO ÍTEMS', FALSE),
    (3, 'GRADO DE ACUERDO', 'ESCALA FICTICIA DE CINCO ÍTEMS', FALSE);

-- item_opcion_respuesta: 15 registros
INSERT INTO item_opcion_respuesta (id_item, orden_visualizacion, descripcion, id_opcion_respuesta) VALUES
    (1, 1, 'NUNCA', 1),
    (2, 2, 'CASI NUNCA', 1),
    (3, 3, 'A VECES', 1),
    (4, 4, 'CASI SIEMPRE', 1),
    (5, 5, 'SIEMPRE', 1),
    (6, 1, 'MUY BAJO', 2),
    (7, 2, 'BAJO', 2),
    (8, 3, 'MEDIO', 2),
    (9, 4, 'ALTO', 2),
    (10, 5, 'MUY ALTO', 2),
    (11, 1, 'TOTALMENTE EN DESACUERDO', 3),
    (12, 2, 'EN DESACUERDO', 3),
    (13, 3, 'NEUTRAL', 3),
    (14, 4, 'DE ACUERDO', 3),
    (15, 5, 'TOTALMENTE DE ACUERDO', 3);

-- pregunta: 36 registros
INSERT INTO pregunta (id_pregunta, nombre, enunciado, descripcion, eliminado, id_factor, id_opcion_respuesta) VALUES
    (1, 'ESCUCHA ACTIVA - HÁBITO', '¿CON QUÉ FRECUENCIA APLICA ESCUCHA ACTIVA EN SU TRABAJO?', 'PREGUNTA FICTICIA DE PRUEBA', TRUE, 1, 1),
    (2, 'ESCUCHA ACTIVA - DESEMPEÑO', '¿CÓMO CALIFICA SU CAPACIDAD DE ESCUCHA ACTIVA ANTE UNA SITUACIÓN LABORAL?', 'PREGUNTA FICTICIA DE PRUEBA', FALSE, 1, 2),
    (3, 'ESCUCHA ACTIVA - SITUACIÓN', '¿ESTÁ DE ACUERDO CON QUE APLICA ESCUCHA ACTIVA ANTE UNA TAREA COMPLEJA?', 'PREGUNTA FICTICIA DE PRUEBA', FALSE, 1, 3),
    (4, 'CLARIDAD - HÁBITO', '¿CON QUÉ FRECUENCIA APLICA CLARIDAD EN SU TRABAJO?', 'PREGUNTA FICTICIA DE PRUEBA', FALSE, 2, 1),
    (5, 'CLARIDAD - DESEMPEÑO', '¿CÓMO CALIFICA SU CAPACIDAD DE CLARIDAD ANTE UNA SITUACIÓN LABORAL?', 'PREGUNTA FICTICIA DE PRUEBA', FALSE, 2, 2),
    (6, 'CLARIDAD - SITUACIÓN', '¿ESTÁ DE ACUERDO CON QUE APLICA CLARIDAD ANTE UNA TAREA COMPLEJA?', 'PREGUNTA FICTICIA DE PRUEBA', FALSE, 2, 3),
    (7, 'ANÁLISIS - HÁBITO', '¿CON QUÉ FRECUENCIA APLICA ANÁLISIS EN SU TRABAJO?', 'PREGUNTA FICTICIA DE PRUEBA', FALSE, 3, 1),
    (8, 'ANÁLISIS - DESEMPEÑO', '¿CÓMO CALIFICA SU CAPACIDAD DE ANÁLISIS ANTE UNA SITUACIÓN LABORAL?', 'PREGUNTA FICTICIA DE PRUEBA', FALSE, 3, 2),
    (9, 'ANÁLISIS - SITUACIÓN', '¿ESTÁ DE ACUERDO CON QUE APLICA ANÁLISIS ANTE UNA TAREA COMPLEJA?', 'PREGUNTA FICTICIA DE PRUEBA', FALSE, 3, 3),
    (10, 'DECISIÓN - HÁBITO', '¿CON QUÉ FRECUENCIA APLICA DECISIÓN EN SU TRABAJO?', 'PREGUNTA FICTICIA DE PRUEBA', FALSE, 4, 1),
    (11, 'DECISIÓN - DESEMPEÑO', '¿CÓMO CALIFICA SU CAPACIDAD DE DECISIÓN ANTE UNA SITUACIÓN LABORAL?', 'PREGUNTA FICTICIA DE PRUEBA', FALSE, 4, 2),
    (12, 'DECISIÓN - SITUACIÓN', '¿ESTÁ DE ACUERDO CON QUE APLICA DECISIÓN ANTE UNA TAREA COMPLEJA?', 'PREGUNTA FICTICIA DE PRUEBA', FALSE, 4, 3),
    (13, 'COOPERACIÓN - HÁBITO', '¿CON QUÉ FRECUENCIA APLICA COOPERACIÓN EN SU TRABAJO?', 'PREGUNTA FICTICIA DE PRUEBA', FALSE, 5, 1),
    (14, 'COOPERACIÓN - DESEMPEÑO', '¿CÓMO CALIFICA SU CAPACIDAD DE COOPERACIÓN ANTE UNA SITUACIÓN LABORAL?', 'PREGUNTA FICTICIA DE PRUEBA', FALSE, 5, 2),
    (15, 'COOPERACIÓN - SITUACIÓN', '¿ESTÁ DE ACUERDO CON QUE APLICA COOPERACIÓN ANTE UNA TAREA COMPLEJA?', 'PREGUNTA FICTICIA DE PRUEBA', FALSE, 5, 3),
    (16, 'COORDINACIÓN - HÁBITO', '¿CON QUÉ FRECUENCIA APLICA COORDINACIÓN EN SU TRABAJO?', 'PREGUNTA FICTICIA DE PRUEBA', FALSE, 6, 1),
    (17, 'COORDINACIÓN - DESEMPEÑO', '¿CÓMO CALIFICA SU CAPACIDAD DE COORDINACIÓN ANTE UNA SITUACIÓN LABORAL?', 'PREGUNTA FICTICIA DE PRUEBA', FALSE, 6, 2),
    (18, 'COORDINACIÓN - SITUACIÓN', '¿ESTÁ DE ACUERDO CON QUE APLICA COORDINACIÓN ANTE UNA TAREA COMPLEJA?', 'PREGUNTA FICTICIA DE PRUEBA', FALSE, 6, 3),
    (19, 'DIAGNÓSTICO - HÁBITO', '¿CON QUÉ FRECUENCIA APLICA DIAGNÓSTICO EN SU TRABAJO?', 'PREGUNTA FICTICIA DE PRUEBA', FALSE, 7, 1),
    (20, 'DIAGNÓSTICO - DESEMPEÑO', '¿CÓMO CALIFICA SU CAPACIDAD DE DIAGNÓSTICO ANTE UNA SITUACIÓN LABORAL?', 'PREGUNTA FICTICIA DE PRUEBA', FALSE, 7, 2),
    (21, 'DIAGNÓSTICO - SITUACIÓN', '¿ESTÁ DE ACUERDO CON QUE APLICA DIAGNÓSTICO ANTE UNA TAREA COMPLEJA?', 'PREGUNTA FICTICIA DE PRUEBA', FALSE, 7, 3),
    (22, 'DOCUMENTACIÓN - HÁBITO', '¿CON QUÉ FRECUENCIA APLICA DOCUMENTACIÓN EN SU TRABAJO?', 'PREGUNTA FICTICIA DE PRUEBA', FALSE, 8, 1),
    (23, 'DOCUMENTACIÓN - DESEMPEÑO', '¿CÓMO CALIFICA SU CAPACIDAD DE DOCUMENTACIÓN ANTE UNA SITUACIÓN LABORAL?', 'PREGUNTA FICTICIA DE PRUEBA', FALSE, 8, 2),
    (24, 'DOCUMENTACIÓN - SITUACIÓN', '¿ESTÁ DE ACUERDO CON QUE APLICA DOCUMENTACIÓN ANTE UNA TAREA COMPLEJA?', 'PREGUNTA FICTICIA DE PRUEBA', FALSE, 8, 3),
    (25, 'CALIDAD DE DATOS - HÁBITO', '¿CON QUÉ FRECUENCIA APLICA CALIDAD DE DATOS EN SU TRABAJO?', 'PREGUNTA FICTICIA DE PRUEBA', FALSE, 9, 1),
    (26, 'CALIDAD DE DATOS - DESEMPEÑO', '¿CÓMO CALIFICA SU CAPACIDAD DE CALIDAD DE DATOS ANTE UNA SITUACIÓN LABORAL?', 'PREGUNTA FICTICIA DE PRUEBA', FALSE, 9, 2),
    (27, 'CALIDAD DE DATOS - SITUACIÓN', '¿ESTÁ DE ACUERDO CON QUE APLICA CALIDAD DE DATOS ANTE UNA TAREA COMPLEJA?', 'PREGUNTA FICTICIA DE PRUEBA', FALSE, 9, 3),
    (28, 'INTERPRETACIÓN - HÁBITO', '¿CON QUÉ FRECUENCIA APLICA INTERPRETACIÓN EN SU TRABAJO?', 'PREGUNTA FICTICIA DE PRUEBA', FALSE, 10, 1),
    (29, 'INTERPRETACIÓN - DESEMPEÑO', '¿CÓMO CALIFICA SU CAPACIDAD DE INTERPRETACIÓN ANTE UNA SITUACIÓN LABORAL?', 'PREGUNTA FICTICIA DE PRUEBA', FALSE, 10, 2),
    (30, 'INTERPRETACIÓN - SITUACIÓN', '¿ESTÁ DE ACUERDO CON QUE APLICA INTERPRETACIÓN ANTE UNA TAREA COMPLEJA?', 'PREGUNTA FICTICIA DE PRUEBA', FALSE, 10, 3),
    (31, 'PLANIFICACIÓN - HÁBITO', '¿CON QUÉ FRECUENCIA APLICA PLANIFICACIÓN EN SU TRABAJO?', 'PREGUNTA FICTICIA DE PRUEBA', FALSE, 11, 1),
    (32, 'PLANIFICACIÓN - DESEMPEÑO', '¿CÓMO CALIFICA SU CAPACIDAD DE PLANIFICACIÓN ANTE UNA SITUACIÓN LABORAL?', 'PREGUNTA FICTICIA DE PRUEBA', FALSE, 11, 2),
    (33, 'PLANIFICACIÓN - SITUACIÓN', '¿ESTÁ DE ACUERDO CON QUE APLICA PLANIFICACIÓN ANTE UNA TAREA COMPLEJA?', 'PREGUNTA FICTICIA DE PRUEBA', FALSE, 11, 3),
    (34, 'PRIORIZACIÓN - HÁBITO', '¿CON QUÉ FRECUENCIA APLICA PRIORIZACIÓN EN SU TRABAJO?', 'PREGUNTA FICTICIA DE PRUEBA', FALSE, 12, 1),
    (35, 'PRIORIZACIÓN - DESEMPEÑO', '¿CÓMO CALIFICA SU CAPACIDAD DE PRIORIZACIÓN ANTE UNA SITUACIÓN LABORAL?', 'PREGUNTA FICTICIA DE PRUEBA', FALSE, 12, 2),
    (36, 'PRIORIZACIÓN - SITUACIÓN', '¿ESTÁ DE ACUERDO CON QUE APLICA PRIORIZACIÓN ANTE UNA TAREA COMPLEJA?', 'PREGUNTA FICTICIA DE PRUEBA', FALSE, 12, 3);

-- ponderacion_pregunta_opcion: 180 registros
INSERT INTO ponderacion_pregunta_opcion (id_ponderacion, ponderacion, id_pregunta, id_item) VALUES
    (1, 0, 1, 1),
    (2, 0.5, 1, 2),
    (3, 1, 1, 3),
    (4, 2.5, 1, 4),
    (5, 6, 1, 5),
    (6, 0, 2, 6),
    (7, 0, 2, 7),
    (8, 0, 2, 8),
    (9, 2, 2, 9),
    (10, 8, 2, 10),
    (11, 0, 3, 11),
    (12, 0, 3, 12),
    (13, 0, 3, 13),
    (14, 0, 3, 14),
    (15, 10, 3, 15),
    (16, 0, 4, 1),
    (17, 0.5, 4, 2),
    (18, 1, 4, 3),
    (19, 2.5, 4, 4),
    (20, 6, 4, 5),
    (21, 0, 5, 6),
    (22, 0, 5, 7),
    (23, 0, 5, 8),
    (24, 2, 5, 9),
    (25, 8, 5, 10),
    (26, 0, 6, 11),
    (27, 0, 6, 12),
    (28, 0, 6, 13),
    (29, 0, 6, 14),
    (30, 10, 6, 15),
    (31, 0, 7, 1),
    (32, 0.5, 7, 2),
    (33, 1, 7, 3),
    (34, 2.5, 7, 4),
    (35, 6, 7, 5),
    (36, 0, 8, 6),
    (37, 0, 8, 7),
    (38, 0, 8, 8),
    (39, 2, 8, 9),
    (40, 8, 8, 10),
    (41, 0, 9, 11),
    (42, 0, 9, 12),
    (43, 0, 9, 13),
    (44, 0, 9, 14),
    (45, 10, 9, 15),
    (46, 0, 10, 1),
    (47, 0.5, 10, 2),
    (48, 1, 10, 3),
    (49, 2.5, 10, 4),
    (50, 6, 10, 5),
    (51, 0, 11, 6),
    (52, 0, 11, 7),
    (53, 0, 11, 8),
    (54, 2, 11, 9),
    (55, 8, 11, 10),
    (56, 0, 12, 11),
    (57, 0, 12, 12),
    (58, 0, 12, 13),
    (59, 0, 12, 14),
    (60, 10, 12, 15),
    (61, 0, 13, 1),
    (62, 0.5, 13, 2),
    (63, 1, 13, 3),
    (64, 2.5, 13, 4),
    (65, 6, 13, 5),
    (66, 0, 14, 6),
    (67, 0, 14, 7),
    (68, 0, 14, 8),
    (69, 2, 14, 9),
    (70, 8, 14, 10),
    (71, 0, 15, 11),
    (72, 0, 15, 12),
    (73, 0, 15, 13),
    (74, 0, 15, 14),
    (75, 10, 15, 15),
    (76, 0, 16, 1),
    (77, 0.5, 16, 2),
    (78, 1, 16, 3),
    (79, 2.5, 16, 4),
    (80, 6, 16, 5),
    (81, 0, 17, 6),
    (82, 0, 17, 7),
    (83, 0, 17, 8),
    (84, 2, 17, 9),
    (85, 8, 17, 10),
    (86, 0, 18, 11),
    (87, 0, 18, 12),
    (88, 0, 18, 13),
    (89, 0, 18, 14),
    (90, 10, 18, 15),
    (91, 0, 19, 1),
    (92, 0.5, 19, 2),
    (93, 1, 19, 3),
    (94, 2.5, 19, 4),
    (95, 6, 19, 5),
    (96, 0, 20, 6),
    (97, 0, 20, 7),
    (98, 0, 20, 8),
    (99, 2, 20, 9),
    (100, 8, 20, 10),
    (101, 0, 21, 11),
    (102, 0, 21, 12),
    (103, 0, 21, 13),
    (104, 0, 21, 14),
    (105, 10, 21, 15),
    (106, 0, 22, 1),
    (107, 0.5, 22, 2),
    (108, 1, 22, 3),
    (109, 2.5, 22, 4),
    (110, 6, 22, 5),
    (111, 0, 23, 6),
    (112, 0, 23, 7),
    (113, 0, 23, 8),
    (114, 2, 23, 9),
    (115, 8, 23, 10),
    (116, 0, 24, 11),
    (117, 0, 24, 12),
    (118, 0, 24, 13),
    (119, 0, 24, 14),
    (120, 10, 24, 15),
    (121, 0, 25, 1),
    (122, 0.5, 25, 2),
    (123, 1, 25, 3),
    (124, 2.5, 25, 4),
    (125, 6, 25, 5),
    (126, 0, 26, 6),
    (127, 0, 26, 7),
    (128, 0, 26, 8),
    (129, 2, 26, 9),
    (130, 8, 26, 10),
    (131, 0, 27, 11),
    (132, 0, 27, 12),
    (133, 0, 27, 13),
    (134, 0, 27, 14),
    (135, 10, 27, 15),
    (136, 0, 28, 1),
    (137, 0.5, 28, 2),
    (138, 1, 28, 3),
    (139, 2.5, 28, 4),
    (140, 6, 28, 5),
    (141, 0, 29, 6),
    (142, 0, 29, 7),
    (143, 0, 29, 8),
    (144, 2, 29, 9),
    (145, 8, 29, 10),
    (146, 0, 30, 11),
    (147, 0, 30, 12),
    (148, 0, 30, 13),
    (149, 0, 30, 14),
    (150, 10, 30, 15),
    (151, 0, 31, 1),
    (152, 0.5, 31, 2),
    (153, 1, 31, 3),
    (154, 2.5, 31, 4),
    (155, 6, 31, 5),
    (156, 0, 32, 6),
    (157, 0, 32, 7),
    (158, 0, 32, 8),
    (159, 2, 32, 9),
    (160, 8, 32, 10),
    (161, 0, 33, 11),
    (162, 0, 33, 12),
    (163, 0, 33, 13),
    (164, 0, 33, 14),
    (165, 10, 33, 15),
    (166, 0, 34, 1),
    (167, 0.5, 34, 2),
    (168, 1, 34, 3),
    (169, 2.5, 34, 4),
    (170, 6, 34, 5),
    (171, 0, 35, 6),
    (172, 0, 35, 7),
    (173, 0, 35, 8),
    (174, 2, 35, 9),
    (175, 8, 35, 10),
    (176, 0, 36, 11),
    (177, 0, 36, 12),
    (178, 0, 36, 13),
    (179, 0, 36, 14),
    (180, 10, 36, 15);

-- registro_auditoria: 1 registros
INSERT INTO registro_auditoria (id_registro_auditoria, fecha_hora, accion, entidad_afectada, id_entidad_afectada, descripcion, id_consultor) VALUES
    (1, '2026-10-01T09:00:00+00:00', 'BAJA_LOGICA', 'Pregunta', 1, 'BAJA LÓGICA FICTICIA PREEXISTENTE', 1);

-- candidato: 20 registros
INSERT INTO candidato (id_candidato, nro_candidato, apellido, nombre, tipo_documento, nro_documento, fecha_nacimiento, genero, nacionalidad, email, escolaridad, eliminado) VALUES
    (1, 'DEMO-001', 'FICTICIO', 'CANDIDATO 01', 'DNI', '99000001', '1995-01-01', 'H', 'ARGENTINA', 'candidato01@example.invalid', 'SECUNDARIO COMPLETO', FALSE),
    (2, 'DEMO-002', 'FICTICIO', 'CANDIDATO 02', 'DNI', '99000002', '1995-01-01', 'M', 'ARGENTINA', 'candidato02@example.invalid', 'SECUNDARIO COMPLETO', FALSE),
    (3, 'DEMO-003', 'FICTICIO', 'CANDIDATO 03', 'DNI', '99000003', '1995-01-01', 'H', 'ARGENTINA', 'candidato03@example.invalid', 'SECUNDARIO COMPLETO', FALSE),
    (4, 'DEMO-004', 'FICTICIO', 'CANDIDATO 04', 'DNI', '99000004', '1995-01-01', 'M', 'ARGENTINA', 'candidato04@example.invalid', 'SECUNDARIO COMPLETO', FALSE),
    (5, 'DEMO-005', 'FICTICIO', 'CANDIDATO 05', 'DNI', '99000005', '1995-01-01', 'H', 'ARGENTINA', 'candidato05@example.invalid', 'SECUNDARIO COMPLETO', FALSE),
    (6, 'DEMO-006', 'FICTICIO', 'CANDIDATO 06', 'DNI', '99000006', '1995-01-01', 'M', 'ARGENTINA', 'candidato06@example.invalid', 'SECUNDARIO COMPLETO', FALSE),
    (7, 'DEMO-007', 'FICTICIO', 'CANDIDATO 07', 'DNI', '99000007', '1995-01-01', 'H', 'ARGENTINA', 'candidato07@example.invalid', 'SECUNDARIO COMPLETO', FALSE),
    (8, 'DEMO-008', 'FICTICIO', 'CANDIDATO 08', 'DNI', '99000008', '1995-01-01', 'M', 'ARGENTINA', 'candidato08@example.invalid', 'SECUNDARIO COMPLETO', FALSE),
    (9, 'DEMO-009', 'FICTICIO', 'CANDIDATO 09', 'DNI', '99000009', '1995-01-01', 'H', 'ARGENTINA', 'candidato09@example.invalid', 'SECUNDARIO COMPLETO', FALSE),
    (10, 'DEMO-010', 'FICTICIO', 'CANDIDATO 10', 'DNI', '99000010', '1995-01-01', 'M', 'ARGENTINA', 'candidato10@example.invalid', 'SECUNDARIO COMPLETO', FALSE),
    (11, 'DEMO-011', 'FICTICIO', 'CANDIDATO 11', 'DNI', '99000011', '1995-01-01', 'H', 'ARGENTINA', 'candidato11@example.invalid', 'SECUNDARIO COMPLETO', FALSE),
    (12, 'DEMO-012', 'FICTICIO', 'CANDIDATO 12', 'DNI', '99000012', '1995-01-01', 'M', 'ARGENTINA', 'candidato12@example.invalid', 'SECUNDARIO COMPLETO', FALSE),
    (13, 'DEMO-013', 'FICTICIO', 'CANDIDATO 13', 'DNI', '99000013', '1995-01-01', 'H', 'ARGENTINA', 'candidato13@example.invalid', 'SECUNDARIO COMPLETO', FALSE),
    (14, 'DEMO-014', 'FICTICIO', 'CANDIDATO 14', 'DNI', '99000014', '1995-01-01', 'M', 'ARGENTINA', 'candidato14@example.invalid', 'SECUNDARIO COMPLETO', FALSE),
    (15, 'DEMO-015', 'FICTICIO', 'CANDIDATO 15', 'DNI', '99000015', '1995-01-01', 'H', 'ARGENTINA', 'candidato15@example.invalid', 'SECUNDARIO COMPLETO', FALSE),
    (16, 'DEMO-016', 'FICTICIO', 'CANDIDATO 16', 'DNI', '99000016', '1995-01-01', 'M', 'ARGENTINA', 'candidato16@example.invalid', 'SECUNDARIO COMPLETO', FALSE),
    (17, 'DEMO-017', 'FICTICIO', 'CANDIDATO 17', 'DNI', '99000017', '1995-01-01', 'H', 'ARGENTINA', 'candidato17@example.invalid', 'SECUNDARIO COMPLETO', FALSE),
    (18, 'DEMO-018', 'FICTICIO', 'CANDIDATO 18', 'DNI', '99000018', '1995-01-01', 'M', 'ARGENTINA', 'candidato18@example.invalid', 'SECUNDARIO COMPLETO', FALSE),
    (19, 'DEMO-019', 'FICTICIO', 'CANDIDATO 19', 'DNI', '99000019', '1995-01-01', 'H', 'ARGENTINA', 'candidato19@example.invalid', 'SECUNDARIO COMPLETO', FALSE),
    (20, 'DEMO-020', 'FICTICIO', 'CANDIDATO 20', 'DNI', '99000020', '1995-01-01', 'M', 'ARGENTINA', 'candidato20@example.invalid', 'SECUNDARIO COMPLETO', FALSE);

SET CONSTRAINTS ALL IMMEDIATE;
ALTER TABLE consultor ALTER COLUMN id_consultor RESTART WITH 3;
ALTER TABLE empresa ALTER COLUMN id_empresa RESTART WITH 4;
ALTER TABLE puesto ALTER COLUMN id_puesto RESTART WITH 6;
ALTER TABLE competencia ALTER COLUMN id_competencia RESTART WITH 7;
ALTER TABLE factor ALTER COLUMN id_factor RESTART WITH 13;
ALTER TABLE requisito_competencia_puesto ALTER COLUMN id_requisito RESTART WITH 11;
ALTER TABLE opcion_respuesta ALTER COLUMN id_opcion_respuesta RESTART WITH 4;
ALTER TABLE item_opcion_respuesta ALTER COLUMN id_item RESTART WITH 16;
ALTER TABLE pregunta ALTER COLUMN id_pregunta RESTART WITH 37;
ALTER TABLE ponderacion_pregunta_opcion ALTER COLUMN id_ponderacion RESTART WITH 181;
ALTER TABLE registro_auditoria ALTER COLUMN id_registro_auditoria RESTART WITH 2;
ALTER TABLE candidato ALTER COLUMN id_candidato RESTART WITH 21;
COMMIT;
