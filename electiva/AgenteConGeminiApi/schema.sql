-- public.producto definition for Farmacia

-- Drop table if exists

DROP TABLE IF EXISTS public.producto;

CREATE TABLE public.producto (
	id serial4 NOT NULL PRIMARY KEY,
	nombre varchar(255) NOT NULL,
	descripcion text NOT NULL,
	precio numeric(10, 2) NOT NULL,
	stock int4 NOT NULL DEFAULT 0,
	proveedorId varchar(255) NOT NULL,
	created_at timestamptz DEFAULT now() NOT NULL
);

-- Index for faster searches
CREATE INDEX idx_producto_nombre ON public.producto USING btree (nombre);
CREATE INDEX idx_producto_descripcion ON public.producto USING btree (descripcion);
