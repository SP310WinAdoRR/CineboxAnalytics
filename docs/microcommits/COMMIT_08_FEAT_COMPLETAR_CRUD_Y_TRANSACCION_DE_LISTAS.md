# Microcommit 08

Fecha de autor asignada al ordenar los cambios existentes: 2026-11-29T10:30:00-05:00. La fecha de registro se conserva en Git.

## Qué se hizo y por qué

Guarda cabecera e ítems en orden dentro de la misma transacción.

## Archivos

- `cinebox-api/src/main/java/com/cinebox/listas/CrearListaRequest.java`
- `cinebox-api/src/main/java/com/cinebox/listas/Lista.java`
- `cinebox-api/src/main/java/com/cinebox/listas/ListaController.java`
- `cinebox-api/src/main/java/com/cinebox/listas/ListaEdicion.java`
- `cinebox-api/src/main/java/com/cinebox/listas/ListaRepository.java`
- `cinebox-api/src/main/java/com/cinebox/listas/ListaResponse.java`
- `cinebox-api/src/main/java/com/cinebox/listas/ListaService.java`
- `cinebox-api/src/main/java/com/cinebox/listas/PeliculaEnLista.java`

## Verificación

```text
$ javac --release 17 -parameters -cp <dependencias del JAR> -d <clases temporales> <fuentes del lote acumulado>
(salida 0)
```
