"""Prueba de integración. Ejecutar contra la API y una base de pruebas con datos semilla."""

import json
import os
import subprocess
from concurrent.futures import ThreadPoolExecutor
from decimal import Decimal
from urllib.error import HTTPError
from urllib.request import Request, urlopen
from uuid import uuid4

BASE_URL = os.environ.get("CINEBOX_TEST_URL", "http://localhost:8080").rstrip("/")
TAG = uuid4().hex[:8]


def sql(statement):
    return subprocess.check_output(
        ["psql", "-XAt", "-v", "ON_ERROR_STOP=1", "-c", statement], text=True
    ).strip()


def api(path, expected, method="GET", body=None):
    request = Request(
        BASE_URL + path,
        method=method,
        data=json.dumps(body).encode() if body is not None else None,
        headers={"Content-Type": "application/json"} if body is not None else {},
    )
    try:
        response = urlopen(request, timeout=10)
    except HTTPError as error:
        response = error
    with response:
        raw = response.read()
        assert response.status in expected, (method, path, expected, response.status, raw.decode())
        data = json.loads(raw, parse_float=Decimal) if raw else None
        if response.status >= 400:
            assert data.get("error"), (method, path, data)
        return response.status, data


def get(path):
    return api(path, (200,))[1]


def hacer_crud(path, fields, id_key, updated):
    _, item = api(path, (201,), "POST", fields)
    resource = f"{path}/{item[id_key]}"
    try:
        assert get(resource)[id_key] == item[id_key]
        _, changed = api(resource, (200,), "PUT", fields | updated)
        for field, value in updated.items():
            assert changed[field] == value
    except Exception:
        api(resource, (204,), "DELETE")
        raise
    return item, resource


def main():
    assert sql("SELECT count(*) FROM pg_tables WHERE schemaname='public'") == "17"
    assert sql("SELECT count(*) FROM pg_proc JOIN pg_namespace ON pg_namespace.oid=pronamespace "
               "WHERE nspname='public' AND prokind='p'") == "3"
    assert sql("SELECT count(*) FROM pg_trigger WHERE NOT tgisinternal") == "4"
    assert sql("SELECT count(*) FROM pg_indexes WHERE indexname IN "
               "('idx_pelicula_titulo_prefijo', 'idx_review_pelicula_fecha')") == "2"

    movies = get("/peliculas")
    catalog = get("/peliculas/catalogo")
    assert len(movies) == len(catalog) and len(movies) >= 2
    assert sum(movie["totalReviews"] for movie in catalog) == int(sql("SELECT count(*) FROM review"))
    assert [movie["peliId"] for movie in get("/peliculas/mejor-calificadas")] == [
        int(value) for value in sql(
            "SELECT peli_id FROM review GROUP BY peli_id "
            "HAVING avg(review_score) > (SELECT avg(review_score) FROM review) "
            "ORDER BY avg(review_score) DESC, count(*) DESC, peli_id"
        ).splitlines()
    ]
    assert get("/peliculas/catalogo?titulo=inCept")[0]["peliTitulo"] == "Inception"
    assert not get("/peliculas/catalogo?titulo=%25")

    cleanup = []
    try:
        pelicula = {
            "peliTitulo": f"Película QA {TAG}", "peliIdioma": "Español", "peliPais": "Colombia",
            "peliDuracion": 100, "peliFechaEstreno": "2020-01-01",
        }
        movie, movie_path = hacer_crud("/peliculas", pelicula, "peliId", {"peliDuracion": 101})
        cleanup.append(movie_path)
        api("/peliculas", (409,), "POST", pelicula | {"peliDuracion": -1})

        director = {"nombre": f"Dirección QA {TAG}", "pais": "Colombia", "fechaNacimiento": "1982-01-01"}
        _, director_path = hacer_crud("/directores", director, "dirId", {"pais": "México"})
        cleanup.append(director_path)
        api(f"/directores/{sql('SELECT min(dir_id) FROM peliculadirector')}", (409,), "DELETE")

        usuario = {
            "nombre": f"Perfil QA {TAG}", "correo": f"qa-{TAG}@example.test", "clave": "clave de prueba",
            "fechaNacimiento": "1990-01-01", "genero": "Otro",
        }
        user, user_path = hacer_crud("/usuarios", usuario, "usuId", {"bio": "Perfil temporal"})
        cleanup.append(user_path)
        assert "clave" not in user and "clave" not in get(user_path)
        assert sql(f"SELECT usu_clave FROM usuario WHERE usu_id={user['usuId']}").startswith("pbkdf2-sha256$")
        api("/usuarios", (409,), "POST", usuario)
        api(user_path + "/plan", (400,), "PUT", {"plan": None})

        def upgrade():
            return api(user_path + "/plan", (200, 400), "PUT", {"plan": "PATRON"})

        with ThreadPoolExecutor(max_workers=2) as pool:
            upgrades = list(pool.map(lambda _: upgrade(), range(2)))
        assert sorted(status for status, _ in upgrades) == [200, 400]
        audit = get(user_path + "/auditoria")
        assert len(audit) == 1 and audit[0]["planAnterior"] == "GRATUITO" and audit[0]["planNuevo"] == "PATRON"

        fav_path = user_path + "/favoritas"
        api(fav_path, (201,), "POST", {"peliId": 5})
        top = {"peliculasIds": [1, 2, 3, 4]}
        api(fav_path, (200,), "PUT", top)
        assert [row["peliId"] for row in get(fav_path)] == top["peliculasIds"]
        api(fav_path, (400,), "PUT", {"peliculasIds": [1, 2, 3, 3]})
        _, trigger = api(fav_path, (400,), "POST", {"peliId": 5})
        assert "RN-10" in trigger["error"]
        assert [row["peliId"] for row in get(fav_path)] == top["peliculasIds"]

        review = {"peliId": movie["peliId"], "usuId": user["usuId"], "score": 4,
                  "comentario": "Crítica de prueba", "esSpoiler": True}
        review_row, review_path = hacer_crud("/reviews", review, "reviewId", {"score": 5})
        cleanup.append(review_path)
        assert any(row["reviewId"] == review_row["reviewId"]
                   for row in get(f"/reviews?peliculaId={movie['peliId']}"))
        api("/reviews", (409,), "POST", review | {"score": 0})
        api("/reviews", (409,), "POST", review | {"usuId": 999999})
        _, trigger = api("/reviews", (400,), "POST", review | {"fecha": "2000-01-01T00:00:00"})
        assert "RN-09" in trigger["error"]

        lista = {"usuId": user["usuId"], "titulo": f"Lista QA {TAG}", "esPublica": False, "peliculasIds": [2, 1]}
        _, created = api("/listas/completa", (201,), "POST", lista)
        list_path = f"/listas/{created['listaId']}"
        cleanup.append(list_path)
        assert [row["peliId"] for row in get(list_path + "/peliculas")] == [2, 1]
        assert any(row["listaId"] == created["listaId"] for row in get(f"/listas/usuario/{user['usuId']}"))
        _, edited = api(list_path, (200,), "PUT", {"titulo": "Lista editada", "esPublica": True})
        assert edited["listaTitulo"] == "Lista editada" and edited["listaEsPublica"]
        _, standard = api("/listas", (201,), "POST", lista | {"esPublica": True})
        cleanup.append(f"/listas/{standard['listaId']}")

        counts = "SELECT (SELECT count(*) FROM lista), (SELECT count(*) FROM listapelicula)"
        before = sql(counts)
        sequence_before = int(sql("SELECT last_value FROM lista_lista_id_seq"))
        missing_movie = int(sql("SELECT max(peli_id) + 1 FROM pelicula"))
        _, failure = api("/listas/completa", (409,), "POST",
                         lista | {"titulo": "Lista prueba rollback", "peliculasIds": [1, missing_movie]})
        assert "listapelicula_peli_id_fkey" in failure["error"]
        assert sql(counts) == before
        assert int(sql("SELECT last_value FROM lista_lista_id_seq")) == sequence_before + 1
        assert not any(row["listaTitulo"] == "Lista prueba rollback" for row in get("/listas"))
        api("/listas/completa", (400,), "POST", lista | {"peliculasIds": []})
        api("/listas/completa", (400, 409), "POST", lista | {"titulo": " "})
        api(user_path + "/plan", (200,), "PUT", {"plan": "GRATUITO"})
        api("/listas/completa", (400,), "POST", lista)

        sql(f"BEGIN; CALL pr_crear_lista_personalizada({user['usuId']}, "
            "'Lista SQL QA', '', true, ARRAY[1,2]); ROLLBACK;")
        assert sql(counts) == before
        print(f"Rollback comprobado. Cabeceras|detalles antes y después: {before}.")
        print("Esquema, catálogo, ranking, índices, cinco CRUD, procedimientos, triggers y concurrencia verificados.")
    finally:
        for path in reversed(cleanup):
            api(path, (204,), "DELETE")
            api(path, (404,))
            api(path, (404,), "DELETE")


if __name__ == "__main__":
    main()
