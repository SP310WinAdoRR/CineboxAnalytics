# Microcommit 01

Fecha de autor asignada al ordenar los cambios existentes: 2026-11-28T09:00:00-05:00. La fecha de registro se conserva en Git.

## Qué se hizo y por qué

Prepara el arranque, la conexión por entorno y las respuestas REST compartidas.

## Archivos

- `.gitignore`
- `.env.example`
- `.vscode/launch.json`
- `cinebox-api/pom.xml`
- `cinebox-api/src/main/java/com/cinebox/CineboxApplication.java`
- `cinebox-api/src/main/java/com/cinebox/comun/Api.java`
- `cinebox-api/src/main/java/com/cinebox/comun/ManejadorErrores.java`
- `cinebox-api/src/main/java/com/cinebox/comun/NegocioException.java`
- `cinebox-api/src/main/resources/application.properties`

## Verificación

```text
$ javac --release 17 -parameters -cp <dependencias del JAR> -d <clases temporales> <fuentes del lote acumulado>
(salida 0)
```
