# TODO: Adaptar Agente a Contexto de Farmacia

## Pasos a Completar (del Plan Aprobado)

1. [x] Actualizar schema.sql: Reemplazar con tabla PRODUCTO para PostgreSQL (clientes: consultas de productos).
2. [x] Actualizar pyproject.toml: Agregar pymysql para MySQL (admin: reportes de ventas).
3. [x] Refactorizar server_mcp.py: 
   - Remover modelos/herramientas bancarias.
   - Agregar modelos para Producto, Venta, DetalleVenta, HistorialVentas.
   - Configurar conexiones duales (PostgreSQL password="1234", MySQL defaults).
   - Agregar herramientas: Cliente (get_products_by_keyword, get_product_by_id); Admin (get_sales_report, get_sales_history).
4. [x] Actualizar client_mcp.py: Remover herramientas bancarias, agregar mapeos para farmacia.
5. [ ] Instalar dependencias: uv sync.
6. [ ] Probar: Ejecutar server_mcp.py, verificar conexiones, probar consultas via api.py.
