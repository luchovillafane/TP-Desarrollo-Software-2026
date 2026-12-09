-- CU029: nombres únicos, incluyendo bajas lógicas; descripciones únicas dentro de cada opción.
CREATE UNIQUE INDEX uq_opcion_respuesta_nombre_normalizado ON opcion_respuesta (upper(btrim(nombre)));
CREATE UNIQUE INDEX uq_item_opcion_descripcion_normalizada ON item_opcion_respuesta (id_opcion_respuesta, upper(btrim(descripcion)));
