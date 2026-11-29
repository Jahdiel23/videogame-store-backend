-- Apply to a BACKUP/COPY of the database used by videogame-store-backend.
-- The starting schema is the Market project schema (categorias and productos).
-- No DROP TABLE, DELETE or TRUNCATE is used. Existing foreign keys follow renames.
BEGIN;

DO $$
BEGIN
    IF to_regclass('public.categorias') IS NOT NULL AND to_regclass('public.consolas') IS NOT NULL THEN
        RAISE EXCEPTION 'Both categorias and consolas exist. Review the database before migrating.';
    END IF;
    IF to_regclass('public.productos') IS NOT NULL AND to_regclass('public.videojuegos') IS NOT NULL THEN
        RAISE EXCEPTION 'Both productos and videojuegos exist. Review the database before migrating.';
    END IF;
    IF to_regclass('public.categorias') IS NOT NULL THEN
        ALTER TABLE public.categorias RENAME TO consolas;
    END IF;
    IF to_regclass('public.productos') IS NOT NULL THEN
        ALTER TABLE public.productos RENAME TO videojuegos;
    END IF;
    IF to_regclass('public.consolas') IS NULL OR to_regclass('public.videojuegos') IS NULL THEN
        RAISE EXCEPTION 'Expected the existing Market schema: categorias and productos.';
    END IF;
END $$;

-- A temporary function makes this migration safe to run again after success.
CREATE OR REPLACE FUNCTION pg_temp.rename_catalog_column(table_name_arg text, old_name text, new_name text)
RETURNS void LANGUAGE plpgsql AS $$
BEGIN
    IF EXISTS (SELECT 1 FROM information_schema.columns
               WHERE table_schema = 'public' AND table_name = table_name_arg AND column_name = old_name) THEN
        IF EXISTS (SELECT 1 FROM information_schema.columns
                   WHERE table_schema = 'public' AND table_name = table_name_arg AND column_name = new_name) THEN
            RAISE EXCEPTION 'Table % contains both % and %.', table_name_arg, old_name, new_name;
        END IF;
        EXECUTE format('ALTER TABLE public.%I RENAME COLUMN %I TO %I', table_name_arg, old_name, new_name);
    END IF;
END $$;

SELECT pg_temp.rename_catalog_column('consolas', 'id_categoria', 'id_consola');
SELECT pg_temp.rename_catalog_column('consolas', 'descripcion', 'nombre');
SELECT pg_temp.rename_catalog_column('videojuegos', 'id_producto', 'id_videojuego');
SELECT pg_temp.rename_catalog_column('videojuegos', 'nombre', 'titulo');
SELECT pg_temp.rename_catalog_column('videojuegos', 'id_categoria', 'id_consola');
SELECT pg_temp.rename_catalog_column('videojuegos', 'precio_venta', 'precio');
SELECT pg_temp.rename_catalog_column('videojuegos', 'cantidad_stock', 'stock');

ALTER TABLE public.consolas ADD COLUMN IF NOT EXISTS fabricante varchar(100) NOT NULL DEFAULT 'Sin especificar';
ALTER TABLE public.videojuegos ADD COLUMN IF NOT EXISTS genero varchar(60) NOT NULL DEFAULT 'Por definir';
ALTER TABLE public.consolas ALTER COLUMN nombre TYPE varchar(100);
ALTER TABLE public.videojuegos ALTER COLUMN titulo TYPE varchar(150);
-- Monetary values are stored with two decimals; existing values are rounded on conversion.
ALTER TABLE public.videojuegos ALTER COLUMN precio TYPE numeric(12,2) USING precio::numeric(12,2);
-- The legacy barcode column stays in the database but is no longer used by the API.
-- Drop NOT NULL only, since POST /videogames does not send a barcode.
DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema = 'public'
               AND table_name = 'videojuegos' AND column_name = 'codigo_barras') THEN
        ALTER TABLE public.videojuegos ALTER COLUMN codigo_barras DROP NOT NULL;
    END IF;
END $$;
COMMIT;

-- Inspect the migrated structure and records (read-only):
SELECT id_consola, nombre, fabricante, estado FROM public.consolas ORDER BY id_consola;
SELECT id_videojuego, titulo, id_consola, genero, precio, stock, estado FROM public.videojuegos ORDER BY id_videojuego;
