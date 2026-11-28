# Microcommit 06

Fecha de autor asignada al ordenar los cambios existentes: 2026-11-28T18:00:00-05:00. La fecha de registro se conserva en Git.

## Qué se hizo y por qué

Expone perfiles sin devolver claves y conecta el plan, la auditoría y el Top 4 a PostgreSQL.

## Archivos

- `cinebox-api/src/main/java/com/cinebox/comun/Claves.java`
- `cinebox-api/src/main/java/com/cinebox/usuarios/CambioPlan.java`
- `cinebox-api/src/main/java/com/cinebox/usuarios/Favorita.java`
- `cinebox-api/src/main/java/com/cinebox/usuarios/Usuario.java`
- `cinebox-api/src/main/java/com/cinebox/usuarios/UsuarioController.java`
- `cinebox-api/src/main/java/com/cinebox/usuarios/UsuarioEntrada.java`
- `cinebox-api/src/main/java/com/cinebox/usuarios/UsuarioRepository.java`
- `cinebox-api/src/main/java/com/cinebox/usuarios/UsuarioService.java`

## Verificación

```text
$ javac --release 17 -parameters -cp <dependencias del JAR> -d <clases temporales> <fuentes del lote acumulado>
(salida 0)
```
