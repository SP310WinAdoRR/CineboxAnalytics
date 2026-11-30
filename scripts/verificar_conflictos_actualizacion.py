"""Prueba 404 y 409 sin modificar los usuarios semilla."""
from uuid import uuid4

from verificar_sistema import api, get

if __name__ == "__main__":
    tag = uuid4().hex
    first = {"nombre": "Usuario QA A", "correo": f"qa-a-{tag}@example.test",
             "clave": "clave temporal", "fechaNacimiento": "1990-01-01", "genero": "Otro"}
    second = first | {"nombre": "Usuario QA B", "correo": f"qa-b-{tag}@example.test"}
    _, left = api("/usuarios", (201,), "POST", first)
    left_path = f"/usuarios/{left['usuId']}"
    try:
        _, right = api("/usuarios", (201,), "POST", second)
        right_path = f"/usuarios/{right['usuId']}"
        try:
            api(left_path, (409,), "PUT", first | {"correo": second["correo"]})
            assert get(left_path)["correo"] == first["correo"]
        finally:
            api(right_path, (204,), "DELETE")
        api(right_path, (404,), "PUT", second)
    finally:
        api(left_path, (204,), "DELETE")
    print("El conflicto conservó los datos y editar un ID eliminado devolvió 404.")
