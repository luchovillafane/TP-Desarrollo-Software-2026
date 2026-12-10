-- CU013: conservar la unicidad incluso si hubo una baja lógica.
-- No modificar ni borrar filas históricas; si existen duplicados previos, Flyway falla.
CREATE UNIQUE INDEX uq_competencia_codigo_normalizado ON competencia (upper(btrim(codigo)));
CREATE UNIQUE INDEX uq_competencia_nombre_normalizado ON competencia (upper(btrim(nombre)));
