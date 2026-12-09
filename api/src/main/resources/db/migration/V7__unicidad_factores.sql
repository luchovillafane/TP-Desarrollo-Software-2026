-- CU017: código y nombre únicos, incluso para registros históricos.
CREATE UNIQUE INDEX uq_factor_codigo_normalizado ON factor (upper(btrim(codigo)));
CREATE UNIQUE INDEX uq_factor_nombre_normalizado ON factor (upper(btrim(nombre)));
-- Los órdenes corresponden al catálogo vigente de cada competencia.
CREATE UNIQUE INDEX uq_factor_orden_vigente ON factor (id_competencia,nro_orden) WHERE NOT eliminado;
