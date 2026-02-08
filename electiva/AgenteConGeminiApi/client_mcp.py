import asyncio
import sys
import os

from dotenv import load_dotenv
load_dotenv()

from mirascope import llm, BaseTool
from pydantic import Field
from mcp import ClientSession, StdioServerParameters
from mcp.client.stdio import stdio_client

# --- 1. Definición de Herramientas para Farmacia ---
class GetProductsByKeywordTool(BaseTool):
    """Busca productos por palabra clave en nombre o descripción para recomendaciones a clientes."""
    keyword: str = Field(..., description="La palabra clave para buscar en productos (ej: 'dolor de cabeza').")
    def call(self) -> str:
        return f"Herramienta 'GetProductsByKeywordTool' seleccionada con keyword '{self.keyword}'."

class GetProductByIdTool(BaseTool):
    """Obtiene detalles de un producto específico por ID para clientes."""
    product_id: int = Field(..., description="El ID numérico del producto.")
    def call(self) -> str:
        return f"Herramienta 'GetProductByIdTool' seleccionada para el producto {self.product_id}."

class GetAllProductsTool(BaseTool):
    """Devuelve todos los productos disponibles para catálogo general."""
    def call(self) -> str:
        return "Herramienta 'GetAllProductsTool' seleccionada para listar todos los productos."

class GetSalesReportByDateTool(BaseTool):
    """Genera reporte de ventas por rango de fechas para admin."""
    start_date: str = Field(..., description="Fecha de inicio (YYYY-MM-DD).")
    end_date: str = Field(..., description="Fecha de fin (YYYY-MM-DD).")
    def call(self) -> str:
        return f"Herramienta 'GetSalesReportByDateTool' seleccionada desde {self.start_date} hasta {self.end_date}."

class GetSalesHistoryTool(BaseTool):
    """Obtiene el historial de una venta específica para auditoría admin."""
    sale_id: str = Field(..., description="El ID de la venta.")
    def call(self) -> str:
        return f"Herramienta 'GetSalesHistoryTool' seleccionada para la venta {self.sale_id}."

class GetAllSalesTool(BaseTool):
    """Devuelve todas las ventas para resumen admin."""
    def call(self) -> str:
        return "Herramienta 'GetAllSalesTool' seleccionada para listar todas las ventas."


# --- 2. Mapeo de Herramientas para Farmacia ---
TOOL_NAME_MAP = {
    "GetProductsByKeywordTool": "get_products_by_keyword",
    "GetProductByIdTool": "get_product_by_id",
    "GetAllProductsTool": "get_all_products",
    "GetSalesReportByDateTool": "get_sales_report_by_date",
    "GetSalesHistoryTool": "get_sales_history",
    "GetAllSalesTool": "get_all_sales",
}

# --- 3. Función de llamada al LLM (sin cambios) ---
@llm.call(
    "google",
    model="gemini-2.5-pro",
    tools=[
        GetTotalTransactionCountTool,
        GetTransactionsByUserTool,
        CheckUserHasTransactionsTool,
        GetTransactionByIdTool,
    ],
)
def get_user_intent(query: str):
    """
    Eres un asistente de banca que responde a las consultas del usuario seleccionando
    la herramienta apropiada de una lista.
    """
    return query

# --- 4. Lógica Principal del Cliente (CORRECCIÓN FINAL) ---
async def main(prompt):
    server_params = StdioServerParameters(command=sys.executable, args=["server_mcp.py"])

    print("🤖 Cliente Bancario MCP (usando Gemini) iniciado. Escribe 'salir' para terminar.")
    print("Ejemplos: 'cuántas transacciones hay?', 'dame las transacciones del usuario 1', 'el usuario 3 tiene transacciones?', 'busca la transacción 2'")

    async with stdio_client(server_params) as (read, write):
        async with ClientSession(read, write) as session:
                await session.initialize()
                try:
                    response = get_user_intent(prompt)
                    
                    if tool := response.tool:
                        # CORRECCIÓN: Extraemos el nombre y los argumentos de la sub-estructura 'tool_call'
                        tool_call_info = tool.tool_call
                        tool_name = tool_call_info.name
                        tool_args = tool_call_info.args

                        # Obtenemos el nombre real de la herramienta en el servidor usando el nuevo mapa
                        tool_name_on_server = TOOL_NAME_MAP.get(tool_name)
                        
                        if not tool_name_on_server:
                             print(f"😕 Error: El LLM devolvió una herramienta desconocida: {tool_name}")
                             

                        print(f"🧠 LLM decidió llamar a la herramienta '{tool_name_on_server}' con argumentos: {tool_args}")
                        
                        result = await session.call_tool(tool_name_on_server, arguments=tool_args)

                        if result.isError:
                            print(f"Error del servidor: {result.content}")
                        elif result.structuredContent:
                            print("Respuesta del servidor:")
                            return result.structuredContent
                        else:
                            print(f"Respuesta (sin formato estructurado): {result.content}")
                    else:
                        return  response.content
                except Exception as e:
                    print(f"Ha ocurrido un error inesperado: {e}")

    print("\n Cliente desconectado. ¡Adiós!")