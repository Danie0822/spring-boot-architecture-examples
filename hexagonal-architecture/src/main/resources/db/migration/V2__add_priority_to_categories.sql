-- ============================================================
-- V2: Nuevo campo 'priority' → sustenta la API v2
-- Ejemplo de evolución de esquema SIN romper lo existente:
--   · DEFAULT 0 → las filas creadas por la API v1 reciben 0 automáticamente
--   · CHECK >= 0 → misma regla que valida el dominio
-- La API v1 sigue funcionando igual: este cambio es retrocompatible (MINOR).
-- ============================================================
ALTER TABLE dbo.categories
    ADD priority INT NOT NULL CONSTRAINT df_categories_priority DEFAULT 0;

ALTER TABLE dbo.categories
    ADD CONSTRAINT ck_categories_priority CHECK (priority >= 0);
