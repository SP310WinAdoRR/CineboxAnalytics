# CineBox Analytics

Cartelera de cine con búsqueda por título, calificaciones, reseñas, listas y favoritas. Spring Boot sirve la interfaz web y la API REST en el mismo origen, y accede a PostgreSQL mediante JDBC. El esquema conserva las 17 tablas del Avance 2 y añade `UsuarioCredencial`.

## Funciones por cuenta

| Acceso | Funciones |
| --- | --- |
| Visitante | Explorar el catálogo y el ranking, buscar películas y leer reseñas. |
| GRATUITO | Gestionar sus reseñas, listas públicas y Top 4. Ver su historial de plan y los afiches predeterminados. |
| PATRON | Tiene las funciones de GRATUITO. Puede crear listas privadas y elegir un afiche alternativo para cada película del catálogo ilustrado. Su elección queda en su cuenta. |

Las reseñas se califican entre media y cinco estrellas, en incrementos de media estrella. La cartelera incluye nueve afiches originales para cuatro películas generados con Gemini a través de Antigravity CLI.

## Instalación

Usa PostgreSQL 16, Java 17 o superior y Maven. Para una base nueva:

```bash
createdb -h localhost -U postgres cinebox_avance2
for script in 01_create 02_datos 03_procedimientos_triggers 04_vistas_indices 06_cuentas_y_afiches 07_afiches_locales; do
  psql -h localhost -U postgres -d cinebox_avance2 -v ON_ERROR_STOP=1 -f "sql/$script.sql" || break
done
```

En una base existente que ya tenga los scripts 01 a 04, ejecuta **solo 06 y 07** para conservar los datos. El script 01 elimina las tablas antes de recrearlas. Los hashes PBKDF2 válidos se migran. Los placeholders de la semilla histórica no habilitan acceso.

```bash
export CINEBOX_DB_URL=jdbc:postgresql://localhost:5432/cinebox_avance2
export CINEBOX_DB_USER=postgres
read -rsp 'Contraseña de PostgreSQL: ' CINEBOX_DB_PASSWORD
export CINEBOX_DB_PASSWORD
printf '\n'
mvn -f cinebox-api/pom.xml spring-boot:run
```

Abre [localhost:8080](http://localhost:8080). Usa **Crear una cuenta** para registrarte como GRATUITO. Para probar ambos planes en una base local de demostración, ejecuta:

```bash
psql -h localhost -U postgres -d cinebox_avance2 -v ON_ERROR_STOP=1 -f sql/demo/cuentas_locales.sql
```

Las cuentas ficticias son `demo@cinebox.test` (GRATUITO) y `patron@cinebox.test` (PATRON). La contraseña pública de demostración de ambas es `CineBox-Demo-2026!`. Carga estas cuentas únicamente en una base aislada. Si sirves la aplicación por HTTPS, configura `CINEBOX_SECURE_COOKIE=true`.

## API

Antes de escribir, consulta `GET /sesion` para iniciar el estado de sesión y obtener el token. Envía la cookie de sesión y `X-CineBox-CSRF` en toda operación de escritura. Usa el nuevo token después de iniciar sesión o registrarte.

| Método | Ruta | Operación |
| --- | --- | --- |
| GET, POST, DELETE | `/sesion` | Consultar sesión, iniciar con `correo` y `clave`, cerrar sesión. |
| POST | `/sesion/registro` | Crear una cuenta GRATUITO con `nombre`, `correo`, `clave` y `fechaNacimiento`. |
| GET | `/peliculas/catalogo?titulo=In`, `/peliculas/mejor-calificadas`, `/peliculas/{id}` | Consultar catálogo, ranking o ficha. |
| GET | `/reviews?peliculaId=1` | Leer reseñas de una película. |
| POST, PUT, DELETE | `/reviews`, `/reviews/{id}` | Crear, editar o eliminar reseñas propias. Para escribir, envía `peliId`, `score`, `comentario` y `esSpoiler`. |
| GET, PUT | `/mi/plan` | Consultar el plan o cambiarlo en la demostración con `{"plan":"PATRON"}` o `{"plan":"GRATUITO"}`. |
| GET | `/mi/resenas`, `/mi/listas`, `/mi/auditoria` | Leer reseñas, listas e historial de plan de la sesión. |
| GET, POST, PUT, DELETE | `/mi/favoritas`, `/mi/favoritas/{pelicula}` | Consultar, añadir, guardar de una a cuatro favoritas en el orden elegido o quitar una. |
| GET | `/listas`, `/listas/{id}`, `/listas/{id}/peliculas` | Consultar listas públicas. Solo su propietario accede a una lista privada. |
| POST | `/listas/completa` | Crear lista y detalles en una transacción con `titulo`, `descripcion`, `esPublica` y `peliculasIds`. |
| PUT, DELETE | `/listas/{id}` | Editar título, descripción y visibilidad, o eliminar una lista propia. |
| GET | `/peliculas/afiches?pelicula=1` | Consultar afiches para una película según el plan. Omite el filtro para toda la cartelera. |
| PUT, DELETE | `/peliculas/{id}/afiche` | Guardar la preferencia de afiche con `aficheId`, o volver al predeterminado. Solo PATRON. |

La sesión determina el autor de cada escritura. Las reseñas muestran el nombre público registrado por el autor.

En **Mi cine → Plan de demostración** puedes alternar entre GRATUITO y PATRON cuando el servidor escucha en la interfaz local. El cambio afecta a tu cuenta, se guarda mediante `pr_cambiar_plan_usuario` y aparece en el historial. Configura `CINEBOX_DEMO_PLAN=false` para desactivar el selector. El afiche elegido como PATRON también se usa en el banner de la ficha y, si es la película destacada, en la portada. Al bajar a GRATUITO se muestra el predeterminado y la preferencia se recupera al volver a PATRON.

## Verificación

`scripts/preparar_bd_pruebas.sh` instala el esquema completo en una base de pruebas vacía indicada en `PGDATABASE`. Las cuentas ficticias se cargan por separado.

Con la API en marcha, una base **aislada** instalada hasta 07 y ambas cuentas demo, apunta `PGHOST`, `PGPORT`, `PGUSER`, `PGDATABASE` y, si aplica, `PGPASSWORD` a la misma base. Ajusta `CINEBOX_TEST_URL` si el puerto HTTP difiere de 8080.

```bash
python3 scripts/verificar_cuentas.py
```

La prueba cubre inicio y cierre de sesión, registro, CSRF, ámbito por propietario, media estrella, listas privadas, rollback, Top 4 y afiches PATRON. El rollback se verifica comparando cabeceras y detalles tras un fallo de clave foránea al guardar la segunda película. Los scripts previos de CRUD y navegador en `scripts/` documentan los flujos históricos de `main`.

## Documentación

- [Arquitectura y reglas del Avance 2 frente a la edición cinéfila](docs/evolucion-arquitectura.md)
- [Bitácora de los microcommits de esta rama](docs/microcommits/edicion-cinefila)
- [Diagrama original de las 17 tablas del Avance 2](docs/diagrama_er.png)

## Integrantes

- Andrés Felipe Carvajal Forero
- Juan David Córdoba Aguirre
