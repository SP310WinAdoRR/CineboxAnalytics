"""Valida errores de deserialización y parámetros contra una API local de pruebas."""
import json
from urllib.error import HTTPError
from urllib.request import Request, urlopen

from verificar_sistema import BASE_URL


def verify_error(path, method, body=None):
    req = Request(BASE_URL + path, data=body, method=method,
                  headers={"Content-Type": "application/json"} if body is not None else {})
    try:
        response = urlopen(req, timeout=10)
    except HTTPError as error:
        response = error
    with response:
        assert response.status == 400, (path, response.status)
        result = json.load(response)
        assert isinstance(result.get("error"), str) and result["error"].strip(), result


if __name__ == "__main__":
    verify_error("/peliculas", "POST", b'{"peliTitulo":')
    verify_error("/peliculas", "POST", b'{"peliDuracion":"no es entero"}')
    verify_error("/listas/completa", "POST")
    verify_error("/peliculas/no-es-id", "GET")
    print("Cuatro entradas mal formadas devolvieron 400 con un mensaje JSON.")
