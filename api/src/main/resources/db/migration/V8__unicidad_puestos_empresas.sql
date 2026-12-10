-- CU009: unicidad normalizada, incluyendo puestos dados de baja.
CREATE UNIQUE INDEX uq_puesto_codigo_normalizado ON puesto (upper(btrim(codigo)));
CREATE UNIQUE INDEX uq_puesto_nombre_normalizado ON puesto (upper(btrim(nombre)));
-- Evitar empresas duplicadas cuando se crean simultáneamente desde el alta de puestos.
CREATE UNIQUE INDEX uq_empresa_nombre_normalizado ON empresa (upper(btrim(nombre)));
