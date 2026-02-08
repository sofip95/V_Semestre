

import asyncio
import os
from contextlib import asynccontextmanager
from dataclasses import dataclass
from typing import AsyncIterator, List, Optional, Dict, Any
from datetime import datetime

import asyncpg
import pymysql
from pydantic import BaseModel, Field
from mcp.server.fastmcp import FastMCP, Context

# --- 1. Modelos de Datos (Pydantic) para Salida Estructurada ---
# Reflejan la estructura de las tablas de la farmacia.

class Producto(BaseModel):
    id: int
    nombre: str
    descripcion: str
    precio: float
    stock: int
    proveedorId: str
    created_at: datetime

class Venta(BaseModel):
    id_venta: str
    id_vendedor: str
    id_cliente: str
    fecha_venta: datetime
    total: float

class DetalleVenta(BaseModel):
    id_detalle: str
    id_venta: str
    id_producto: str
    cantidad: int
    precio_unitario: float
    subtotal: float

class HistorialVentas(BaseModel):
    id_historial: str
    id_venta: str
    fecha_evento: datetime
    tipo_evento: str
    id_usuario: str
    observacion: str

# --- 2. Contexto y Ciclo de Vida del Servidor con PostgreSQL ---
# Esto gestiona el "pool" de conexiones a la base de datos.
@dataclass
class AppContext:
    db_pool: asyncpg.Pool
    mysql_conn: pymysql.Connection

@asynccontextmanager
async def app_lifespan(server: FastMCP) -> AsyncIterator[AppContext]:
    print("Conectando a la base de datos PostgreSQL para productos...")
    pool = None
    mysql_conn = None
    try:
        pool = await asyncpg.create_pool(
            user="postgres",
            password="1234",
            database="postgres",
            host="localhost",
        )
        print("Pool de conexiones a PostgreSQL creado.")
        
        mysql_conn = pymysql.connect(
            host="localhost",
            user="root",
            password="1234",
            database="ventas_db",
            charset="utf8mb4",
            cursorclass=pymysql.cursors.DictCursor,
        )
        print("Conexión a MySQL para ventas creada.")
        
        yield AppContext(db_pool=pool, mysql_conn=mysql_conn)
    finally:
        if pool:
            await pool.close()
            print("🔌 Pool de conexiones a PostgreSQL cerrado.")
        if mysql_conn:
            mysql_conn.close()
            print("🔌 Conexión a MySQL cerrada.")

# --- 3. Creación del Servidor MCP ---
# Le pasamos el nuevo gestor de ciclo de vida.
mcp = FastMCP("PharmacyServer", lifespan=app_lifespan)

# --- 4. Definición de Herramientas para Farmacia ---
# Herramientas para clientes (consultas de productos en PostgreSQL) y admin (reportes de ventas en MySQL).

# Herramientas para Clientes - Productos (PostgreSQL)
@mcp.tool()
async def get_products_by_keyword(keyword: str, ctx: Context) -> List[Producto]:
    """
    Busca productos por palabra clave en nombre o descripción (para recomendaciones a clientes).
    """
    pool: asyncpg.Pool = ctx.request_context.lifespan_context.db_pool
    async with pool.acquire() as conn:
        rows = await conn.fetch(
            "SELECT * FROM producto WHERE LOWER(nombre) LIKE LOWER($1) OR LOWER(descripcion) LIKE LOWER($1) ORDER BY nombre",
            f"%{keyword}%"
        )
        return [Producto(**dict(row)) for row in rows]

@mcp.tool()
async def get_product_by_id(product_id: int, ctx: Context) -> Optional[Producto]:
    """
    Obtiene un producto específico por ID (para detalles de cliente).
    """
    pool: asyncpg.Pool = ctx.request_context.lifespan_context.db_pool
    async with pool.acquire() as conn:
        row = await conn.fetchrow("SELECT * FROM producto WHERE id = $1", product_id)
        return Producto(**dict(row)) if row else None

@mcp.tool()
async def get_all_products(ctx: Context) -> List[Producto]:
    """
    Devuelve todos los productos disponibles (para catálogo general).
    """
    pool: asyncpg.Pool = ctx.request_context.lifespan_context.db_pool
    async with pool.acquire() as conn:
        rows = await conn.fetch("SELECT * FROM producto ORDER BY nombre")
        return [Producto(**dict(row)) for row in rows]

# Herramientas para Admin - Ventas (MySQL)
@mcp.tool()
async def get_sales_report_by_date(start_date: str, end_date: str, ctx: Context) -> List[Dict[str, Any]]:
    """
    Genera reporte de ventas por rango de fechas (para admin).
    """
    mysql_conn: pymysql.Connection = ctx.request_context.lifespan_context.mysql_conn
    with mysql_conn.cursor() as cursor:
        cursor.execute("""
            SELECT v.id_venta, v.fecha_venta, v.total, dv.cantidad, p.nombre as producto_nombre
            FROM venta v
            JOIN detalle_venta dv ON v.id_venta = dv.id_venta
            JOIN producto p ON dv.id_producto = p.id  -- Asumiendo id_producto links to producto.id
            WHERE v.fecha_venta BETWEEN %s AND %s
            ORDER BY v.fecha_venta DESC
        """, (start_date, end_date))
        rows = cursor.fetchall()
        return rows

@mcp.tool()
async def get_sales_history(sale_id: str, ctx: Context) -> List[HistorialVentas]:
    """
    Obtiene el historial de una venta específica (para auditoría admin).
    """
    mysql_conn: pymysql.Connection = ctx.request_context.lifespan_context.mysql_conn
    with mysql_conn.cursor() as cursor:
        cursor.execute("SELECT * FROM historial_ventas WHERE id_venta = %s ORDER BY fecha_evento", (sale_id,))
        rows = cursor.fetchall()
        return [HistorialVentas(**row) for row in rows]

@mcp.tool()
async def get_all_sales(ctx: Context) -> List[Dict[str, Any]]:
    """
    Devuelve todas las ventas (resumen para admin).
    """
    mysql_conn: pymysql.Connection = ctx.request_context.lifespan_context.mysql_conn
    with mysql_conn.cursor() as cursor:
        cursor.execute("SELECT * FROM venta ORDER BY fecha_venta DESC")
        rows = cursor.fetchall()
        return rows


# --- 5. Ejecución del Servidor ---
if __name__ == "__main__":
    print(" Iniciando servidor MCP con conexión a PostgreSQL...")
    mcp.run()