
from flask import Flask, request
from client_mcp import main

app = Flask(__name__)

@app.route("/query", methods=["POST"])
async def leer_consulta():
    datos = request.get_json()

    return {"parametro_recibido": await main(datos.get("consulta"))}

if __name__ == "__main__":
    app.run(debug=True)