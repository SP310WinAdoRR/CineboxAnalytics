# Microcommit 07

Fecha de autor asignada al ordenar los cambios existentes: 2026-11-29T09:00:00-05:00. La fecha de registro se conserva en Git.

## Qué se hizo y por qué

Permite gestionar críticas y aprovechar las restricciones de PostgreSQL.

## Archivos

- `cinebox-api/src/main/java/com/cinebox/resenas/Resena.java`
- `cinebox-api/src/main/java/com/cinebox/resenas/ResenaController.java`
- `cinebox-api/src/main/java/com/cinebox/resenas/ResenaEntrada.java`
- `cinebox-api/src/main/java/com/cinebox/resenas/ResenaRepository.java`

## Verificación

```text
$ javac --release 17 -parameters -cp <dependencias del JAR> -d <clases temporales> <fuentes del lote acumulado>
(salida 0)
```
