# Microcommit 09

Fecha de autor asignada al ordenar los cambios existentes: 2026-11-29T12:00:00-05:00. La fecha de registro se conserva en Git.

## Qué se hizo y por qué

Completa la quinta entidad y conserva la integridad de las referencias del catálogo.

## Archivos

- `cinebox-api/src/main/java/com/cinebox/directores/Director.java`
- `cinebox-api/src/main/java/com/cinebox/directores/DirectorController.java`
- `cinebox-api/src/main/java/com/cinebox/directores/DirectorEntrada.java`
- `cinebox-api/src/main/java/com/cinebox/directores/DirectorRepository.java`

## Verificación

```text
$ javac --release 17 -parameters -cp <dependencias del JAR> -d <clases temporales> <fuentes del lote acumulado>
(salida 0)
```
