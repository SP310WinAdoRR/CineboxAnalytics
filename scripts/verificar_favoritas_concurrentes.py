"""Comprueba que dos peticiones simultáneas no ocupen la última posición a la vez."""
from concurrent.futures import ThreadPoolExecutor
from uuid import uuid4

from verificar_sistema import api, get

if __name__ == "__main__":
    user = {"nombre": "Concurrencia QA", "correo": f"qa-{uuid4().hex}@example.test",
            "clave": "clave temporal", "fechaNacimiento": "1990-01-01", "genero": "Otro"}
    _, created = api("/usuarios", (201,), "POST", user)
    resource = f"/usuarios/{created['usuId']}"
    favorites = resource + "/favoritas"
    try:
        for movie in (1, 2, 3):
            api(favorites, (201,), "POST", {"peliId": movie})
        with ThreadPoolExecutor(max_workers=2) as pool:
            futures = [pool.submit(api, favorites, (201, 400), "POST", {"peliId": movie})
                       for movie in (4, 5)]
            results = [future.result() for future in futures]
        assert sorted(status for status, _ in results) == [201, 400]
        assert any(status == 400 and "RN-10" in body["error"] for status, body in results)
        assert [row["posicion"] for row in get(favorites)] == [1, 2, 3, 4]
    finally:
        api(resource, (204,), "DELETE")
    print("Una petición ganó la última posición y RN-10 rechazó la otra.")
