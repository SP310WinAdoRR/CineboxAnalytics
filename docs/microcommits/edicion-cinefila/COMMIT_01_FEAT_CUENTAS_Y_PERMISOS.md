# Agrega cuentas y permisos por sesión

## Cambios

Crea UsuarioCredencial, migra hashes PBKDF2, protege escrituras con CSRF y delimita reseñas, listas, favoritas, auditoría y preferencias al titular.

## Motivo

El servidor determina la identidad y las reglas de cada plan. PostgreSQL conserva los datos y valida la integridad del afiche.

## Verificación

Compilar con `mvn -f cinebox-api/pom.xml package`. Ejecutar 06 dos veces sobre una base con 01 a 04. Se conservaron 25 perfiles y 110 reseñas de semilla y se migró el hash compatible de prueba.

## Archivos

- `cinebox-api/src/main/java/com/cinebox/afiches/AficheController.java`
- `cinebox-api/src/main/java/com/cinebox/afiches/AficheService.java`
- `cinebox-api/src/main/java/com/cinebox/comun/Claves.java`
- `cinebox-api/src/main/java/com/cinebox/comun/ManejadorErrores.java`
- `cinebox-api/src/main/java/com/cinebox/listas/ListaController.java`
- `cinebox-api/src/main/java/com/cinebox/listas/ListaRepository.java`
- `cinebox-api/src/main/java/com/cinebox/listas/ListaService.java`
- `cinebox-api/src/main/java/com/cinebox/resenas/ResenaController.java`
- `cinebox-api/src/main/java/com/cinebox/resenas/ResenaRepository.java`
- `cinebox-api/src/main/java/com/cinebox/sesion/AccesoWeb.java`
- `cinebox-api/src/main/java/com/cinebox/sesion/Sesion.java`
- `cinebox-api/src/main/java/com/cinebox/sesion/SesionController.java`
- `cinebox-api/src/main/java/com/cinebox/usuarios/MiCuentaController.java`
- `cinebox-api/src/main/java/com/cinebox/usuarios/UsuarioRepository.java`
- `cinebox-api/src/main/java/com/cinebox/usuarios/UsuarioService.java`
- `cinebox-api/src/main/resources/application.properties`
- `sql/01_schema/00_drop_tables.sql`
- `sql/03_programmability/triggers/02_trg_validar_poster_patron.sql`
- `sql/06_cuentas_y_afiches.sql`
- `sql/demo/cuentas_locales.sql`
