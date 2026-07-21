-- ============================================================
-- V1: Esquema inicial (tabla categories)
-- Convención Flyway: V<versión>__<descripción>.sql
-- Las migraciones son INMUTABLES: un cambio nuevo = un archivo nuevo.
-- Esta versión corresponde a la API v1 (sin el campo priority).
-- ============================================================
CREATE TABLE dbo.categories (
    id              BIGINT IDENTITY(1,1)    NOT NULL,
    name            VARCHAR(100)            NOT NULL,  -- Nombre único de la categoría
    description     VARCHAR(255)            NULL,      -- Descripción opcional
    active          BIT                     NOT NULL DEFAULT 1,
    -- Columnas de auditoría
    created_at      DATETIME2               NOT NULL DEFAULT SYSUTCDATETIME(),
    updated_at      DATETIME2               NULL,
    version         INT                     NOT NULL DEFAULT 0,  -- Bloqueo optimista
    CONSTRAINT pk_categories PRIMARY KEY (id),
    CONSTRAINT uq_categories_name UNIQUE (name)
);
