"""Confirma que una segunda película duplicada revierte una lista completa."""
from uuid import uuid4

from verificar_sistema import api, get, sql

if __name__ == "__main__":
    title = f"Rollback duplicado {uuid4().hex}"
    counts = "SELECT (SELECT count(*) FROM lista), (SELECT count(*) FROM listapelicula)"
    before = sql(counts)
    _, result = api("/listas/completa", (409,), "POST",
                    {"usuId": 1, "titulo": title, "esPublica": True, "peliculasIds": [1, 1]})
    assert "listapelicula_pkey" in result["error"].lower(), result
    assert sql(counts) == before
    assert all(row["listaTitulo"] != title for row in get("/listas"))
    print(f"Rollback por clave compuesta comprobado: {before}.")
