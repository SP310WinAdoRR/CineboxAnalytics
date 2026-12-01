#!/usr/bin/env python3
"""Verifica la edición de cartelera en una base aislada con las cuentas demo."""

import json
import os
import subprocess
from http.cookiejar import CookieJar
from urllib.error import HTTPError
from urllib.request import HTTPCookieProcessor, Request, build_opener
from uuid import uuid4


URL = os.environ.get("CINEBOX_TEST_URL", "http://127.0.0.1:8080").rstrip("/")
DEMO_PASSWORD = "CineBox-Demo-2026!"
CSRF_HEADER = "X-CineBox-CSRF"


class Cliente:
    def __init__(self):
        self.cookies = CookieJar()
        self.opener = build_opener(HTTPCookieProcessor(self.cookies))
        self.csrf = None
        self.estado()

    def estado(self):
        estado = self.enviar("GET", "/sesion", 200)
        self.csrf = estado["csrf"]
        return estado

    def enviar(self, metodo, ruta, esperado, datos=None, con_token=True):
        headers = {"Accept": "application/json"}
        if datos is not None:
            headers["Content-Type"] = "application/json"
        if con_token and self.csrf:
            headers[CSRF_HEADER] = self.csrf

        contenido = json.dumps(datos).encode() if datos is not None else None
        peticion = Request(URL + ruta, contenido, headers, method=metodo)
        try:
            respuesta = self.opener.open(peticion, timeout=15)
        except HTTPError as error:
            respuesta = error

        with respuesta:
            cuerpo = respuesta.read()
            assert respuesta.status == esperado, (metodo, ruta, respuesta.status, esperado, cuerpo[:500])
        return json.loads(cuerpo) if cuerpo else None

    def entrar(self, correo, plan):
        cookie_anterior = next(cookie.value for cookie in self.cookies if cookie.name == "JSESSIONID")
        token_anterior = self.csrf
        datos = self.enviar("POST", "/sesion", 200, {"correo": correo, "clave": DEMO_PASSWORD})
        assert datos["usuario"]["plan"] == plan
        assert cookie_anterior != next(cookie.value for cookie in self.cookies if cookie.name == "JSESSIONID")
        assert datos["csrf"] != token_anterior
        assert self.estado()["usuario"]["usuId"] == datos["usuario"]["usuId"]
        return datos["usuario"]["usuId"]


def consultar(sql, **parametros):
    argumentos = ["psql", "-XqAt", "-v", "ON_ERROR_STOP=1"]
    for nombre, valor in parametros.items():
        argumentos.extend(("-v", f"{nombre}={valor}"))
    return subprocess.run(argumentos, input=sql, text=True, check=True, stdout=subprocess.PIPE).stdout.strip()


def verificar_resenas(visitante, gratuito, patron, nombre, patron_id):
    resena = {"peliId": 1, "score": 4.5, "comentario": nombre, "esSpoiler": True}
    visitante.enviar("POST", "/reviews", 401, resena)
    gratuito.enviar("POST", "/reviews", 403, resena, con_token=False)
    gratuito.enviar("POST", "/reviews", 403, {**resena, "usuId": patron_id})
    gratuito.enviar("POST", "/reviews", 400, {**resena, "score": 4.3})

    creada = gratuito.enviar("POST", "/reviews", 201, resena)
    ruta = f"/reviews/{creada['reviewId']}"
    assert creada["usuId"] == gratuito.estado()["usuario"]["usuId"] and creada["score"] == 4.5
    assert creada["esSpoiler"]
    assert creada["autor"] == gratuito.estado()["usuario"]["nombre"]
    publica = next(r for r in visitante.enviar("GET", "/reviews?peliculaId=1", 200)
                   if r["reviewId"] == creada["reviewId"])
    assert publica["autor"] == creada["autor"] and "correo" not in publica
    assert any(r["reviewId"] == creada["reviewId"] for r in gratuito.enviar("GET", "/mi/resenas", 200))
    patron.enviar("PUT", ruta, 403, resena)
    patron.enviar("DELETE", ruta, 403)
    editada = gratuito.enviar("PUT", ruta, 200, {**resena, "score": 2.5})
    assert editada["score"] == 2.5
    gratuito.enviar("DELETE", ruta, 204)


def verificar_listas(visitante, gratuito, patron, nombre, gratuito_id, patron_id):
    lista = {"titulo": nombre, "esPublica": False, "peliculasIds": [1, 2]}
    gratuito.enviar("POST", "/listas/completa", 403, lista)
    patron.enviar("POST", "/listas/completa", 403, {**lista, "usuId": gratuito_id})
    creada = patron.enviar("POST", "/listas/completa", 201, lista)
    ruta = f"/listas/{creada['listaId']}"
    assert creada["usuId"] == patron_id
    assert len(patron.enviar("GET", f"{ruta}/peliculas", 200)) == 2
    assert any(l["listaId"] == creada["listaId"] for l in patron.enviar("GET", "/mi/listas", 200))
    visitante.enviar("GET", ruta, 404)
    gratuito.enviar("GET", f"{ruta}/peliculas", 404)
    gratuito.enviar("DELETE", ruta, 404)
    for cliente in (visitante, gratuito):
        for coleccion in ("/listas", f"/listas/usuario/{patron_id}"):
            assert all(l["listaId"] != creada["listaId"] for l in cliente.enviar("GET", coleccion, 200))

    conteos = "SELECT (SELECT count(*) FROM Lista), (SELECT count(*) FROM ListaPelicula);"
    antes = consultar(conteos)
    patron.enviar("POST", "/listas/completa", 409, {
        "titulo": nombre, "esPublica": True, "peliculasIds": [1, 9999],
    })
    assert consultar(conteos) == antes
    patron.enviar("DELETE", ruta, 204)


def verificar_afiches(visitante, gratuito, patron):
    catalogo = "/peliculas/afiches?pelicula=1"
    ruta = "/peliculas/1/afiche"
    publicos = visitante.enviar("GET", catalogo, 200)
    assert len(publicos) == 1 and publicos[0]["predeterminado"]
    assert gratuito.enviar("GET", catalogo, 200) == publicos

    iniciales = patron.enviar("GET", catalogo, 200)
    preferencia = next((a["id"] for a in iniciales if a["elegido"]), None)
    alternativo = next(a for a in iniciales if not a["predeterminado"])
    datos = {"aficheId": alternativo["id"]}
    visitante.enviar("PUT", ruta, 401, datos)
    gratuito.enviar("PUT", ruta, 403, datos)
    patron.enviar("PUT", "/peliculas/2/afiche", 404, datos)

    try:
        patron.enviar("PUT", ruta, 204, datos)
        actuales = patron.enviar("GET", catalogo, 200)
        assert any(a["elegido"] and a["id"] == alternativo["id"] for a in actuales)
        assert gratuito.enviar("GET", catalogo, 200) == publicos
        patron.enviar("DELETE", ruta, 204)
        assert all(not a["elegido"] for a in patron.enviar("GET", catalogo, 200))
    finally:
        if preferencia is None:
            patron.enviar("DELETE", ruta, 204)
        else:
            patron.enviar("PUT", ruta, 204, {"aficheId": preferencia})


def verificar_favoritas(usuario):
    for seleccion in ([1], [2, 1], [3, 2, 1]):
        favoritas = usuario.enviar("PUT", "/mi/favoritas", 200, {"peliculasIds": seleccion})
        assert [f["peliId"] for f in favoritas] == seleccion
        assert [f["posicion"] for f in favoritas] == list(range(1, len(seleccion) + 1))
    for seleccion in ([], [1, 1], [1, 2, 3, 4, 5]):
        usuario.enviar("PUT", "/mi/favoritas", 400, {"peliculasIds": seleccion})
    usuario.enviar("PUT", "/mi/favoritas", 409, {"peliculasIds": [1, 9999]})
    assert [f["peliId"] for f in usuario.enviar("GET", "/mi/favoritas", 200)] == [3, 2, 1]
    usuario.enviar("PUT", "/mi/favoritas", 200, {"peliculasIds": [1, 2, 3, 4]})
    assert [f["peliId"] for f in usuario.enviar("GET", "/mi/favoritas", 200)] == [1, 2, 3, 4]
    usuario.enviar("POST", "/mi/favoritas", 400, {"peliId": 5})
    usuario.enviar("DELETE", "/mi/favoritas/2", 204)
    agregada = usuario.enviar("POST", "/mi/favoritas", 201, {"peliId": 5})
    assert agregada["posicion"] == 2


def verificar_objetos_sql(usuario, cliente):
    consultar("""
        BEGIN;
        SELECT set_config('cinebox.prueba_usuario', :'usuario', true);
        DO $$
        DECLARE
            usuario int := current_setting('cinebox.prueba_usuario')::int;
        BEGIN
            BEGIN
                INSERT INTO Review (peli_id, usu_id, review_fecha, review_score)
                VALUES (1, usuario, CURRENT_DATE - 1, 4.5);
                RAISE SQLSTATE 'P0004' USING MESSAGE = 'RN-09 aceptó una fecha anterior.';
            EXCEPTION WHEN raise_exception THEN
                IF SQLERRM NOT LIKE '%RN-09%' THEN RAISE; END IF;
            END;

            BEGIN
                INSERT INTO UsuarioPeliculaPoster (usu_id, peli_id, poster_id)
                SELECT usuario, peli_id, poster_id FROM PeliculaPoster
                WHERE peli_id = 1 AND poster_espredeterminado;
                RAISE SQLSTATE 'P0004' USING MESSAGE = 'RN-08 aceptó una cuenta GRATUITO.';
            EXCEPTION WHEN raise_exception THEN
                IF SQLERRM NOT LIKE '%RN-08%' THEN RAISE; END IF;
            END;

            BEGIN
                CALL pr_crear_lista_personalizada(usuario, 'Prueba SQL RF-09', NULL, true, ARRAY[1, 9999]);
                RAISE SQLSTATE 'P0004' USING MESSAGE = 'RF-09 aceptó una película inexistente.';
            EXCEPTION WHEN raise_exception THEN
                IF SQLERRM NOT LIKE '%9999%' THEN RAISE; END IF;
            END;

            IF EXISTS (SELECT 1 FROM Lista WHERE usu_id = usuario AND lista_titulo = 'Prueba SQL RF-09') THEN
                RAISE SQLSTATE 'P0004' USING MESSAGE = 'RF-09 dejó una cabecera sin sus películas.';
            END IF;
        END $$;
        ROLLBACK;
        CALL pr_cambiar_plan_usuario(:'usuario'::int, 'PATRON');
        """, usuario=usuario)
    historial = cliente.enviar("GET", "/mi/auditoria", 200)
    assert [(c["planAnterior"], c["planNuevo"]) for c in historial] == [("GRATUITO", "PATRON")]
    assert cliente.estado()["usuario"]["plan"] == "PATRON"


def main():
    if not os.environ.get("PGDATABASE"):
        raise SystemExit("Configura PGDATABASE y la conexión PostgreSQL para la base aislada de la API.")
    correo = f"verificar-{uuid4().hex}@cinebox.test"
    marca = "Verificación de cuentas " + uuid4().hex

    visitante = Cliente()
    invitado = Cliente()
    patron = Cliente()
    assert visitante.estado()["usuario"] is None
    datos = {"correo": "demo@cinebox.test", "clave": DEMO_PASSWORD}
    invitado.enviar("POST", "/sesion", 403, datos, con_token=False)
    invitado.enviar("POST", "/sesion", 401, {**datos, "clave": "incorrecta"})
    invitado.entrar("demo@cinebox.test", "GRATUITO")
    patron_id = patron.entrar("patron@cinebox.test", "PATRON")

    gratuito = Cliente()
    registro = gratuito.enviar("POST", "/sesion/registro", 201, {
        "nombre": "Cuenta de verificación", "correo": correo, "fechaNacimiento": "2000-01-01",
        "clave": str(uuid4()), "plan": "PATRON",
    })
    gratuito_id = registro["usuario"]["usuId"]
    gratuito.csrf = registro["csrf"]

    try:
        # Confirma la conexión a la misma base que usa esta instancia de la API.
        assert consultar("""
            SELECT u.usu_id FROM Usuario u JOIN UsuarioCredencial c USING (usu_id)
            WHERE u.usu_correo = :'correo' AND c.clave_hash LIKE 'pbkdf2-sha256$600000$%';
            """, correo=correo) == str(gratuito_id)
        assert registro["usuario"]["plan"] == "GRATUITO"
        assert "clave" not in json.dumps(registro["usuario"]).lower()
        visitante.enviar("GET", "/peliculas/catalogo", 200)
        gratuito.enviar("GET", "/usuarios", 403)
        gratuito.enviar("PUT", f"/usuarios/{gratuito_id}/plan", 403, {"plan": "PATRON"})
        gratuito.enviar("DELETE", "/peliculas/1", 403)
        gratuito.enviar("DELETE", "/directores/1", 403)
        assert gratuito.estado()["usuario"]["plan"] == "GRATUITO"
        for recurso in ("resenas", "listas", "favoritas", "auditoria"):
            visitante.enviar("GET", f"/mi/{recurso}", 401)

        assert gratuito.enviar("GET", "/mi/auditoria", 200) == []
        verificar_resenas(visitante, gratuito, patron, marca, patron_id)
        verificar_listas(visitante, gratuito, patron, marca, gratuito_id, patron_id)
        verificar_afiches(visitante, gratuito, patron)
        verificar_favoritas(gratuito)
        verificar_objetos_sql(gratuito_id, gratuito)
        plan = gratuito.enviar("GET", "/mi/plan", 200)
        assert plan["plan"] == "PATRON"
        visitante.enviar("PUT", "/mi/plan", 401, {"plan": "GRATUITO"})
        if plan["editable"]:
            for destino in ("GRATUITO", "PATRON"):
                gratuito.enviar("PUT", "/mi/plan", 403, {"plan": destino}, con_token=False)
                assert gratuito.enviar("PUT", "/mi/plan", 200, {"plan": destino})["plan"] == destino
                assert gratuito.estado()["usuario"]["plan"] == destino
            assert {item["planNuevo"] for item in gratuito.enviar("GET", "/mi/auditoria", 200)} == {"PATRON", "GRATUITO"}
        else:
            gratuito.enviar("PUT", "/mi/plan", 403, {"plan": "GRATUITO"})

        gratuito.enviar("DELETE", "/sesion", 204)
        assert gratuito.estado()["usuario"] is None
        gratuito.enviar("POST", "/reviews", 401, {"peliId": 1, "score": 4.5})
    finally:
        consultar("""
            DELETE FROM Lista WHERE usu_id = :'patron' AND lista_titulo = :'marca';
            DELETE FROM Usuario WHERE usu_correo = :'correo' AND usu_id = :'usuario';
            """, patron=patron_id, marca=marca, correo=correo, usuario=gratuito_id)

    print("OK: sesión, registro, permisos, reseñas, rollback, afiches, favoritas y objetos SQL del Avance 2.")


if __name__ == "__main__":
    main()
