# CineBox Analytics

CineBox Analytics permite explorar un catálogo de cine, publicar reseñas, organizar listas de películas y administrar perfiles de usuario. La aplicación integra una interfaz web, una API REST en Java 17 con Spring Boot y una base PostgreSQL con las 17 tablas del Avance 2.

## Funcionalidades

- Consultar el catálogo y buscar por el inicio del título, sin distinguir mayúsculas.
- Consultar la ficha de una película con sus reseñas y revelar comentarios marcados como spoilers bajo demanda.
- Crear, editar y eliminar reseñas con calificación.
- Crear, consultar, editar y eliminar películas, usuarios y directores.
- Crear una lista con varias películas en una sola transacción y consultar su detalle ordenado.
- Editar el título, la descripción y la visibilidad de una lista, o eliminarla con su detalle.
- Cambiar el plan de un usuario y consultar el historial generado por el trigger de auditoría.
- Configurar el Top 4 de favoritas, añadir una favorita a una posición libre y mostrar el rechazo de una quinta.
- Consultar las películas cuyo promedio de calificación supera el promedio global.

## Instalación

Requisitos para el entorno de referencia: PostgreSQL 16, Java 17 o superior y Maven. Desde la raíz del repositorio, crea una base vacía y ejecuta los scripts:

```bash
createdb -h localhost -U postgres cinebox_avance2
psql -h localhost -U postgres -d cinebox_avance2 -v ON_ERROR_STOP=1 -f sql/01_create.sql
psql -h localhost -U postgres -d cinebox_avance2 -v ON_ERROR_STOP=1 -f sql/02_datos.sql
psql -h localhost -U postgres -d cinebox_avance2 -v ON_ERROR_STOP=1 -f sql/03_procedimientos_triggers.sql
psql -h localhost -U postgres -d cinebox_avance2 -v ON_ERROR_STOP=1 -f sql/04_vistas_indices.sql
```

Usa una base vacía para la instalación. El primer script elimina las tablas existentes del modelo. Los scripts numerados usan inclusiones de `psql` mediante `\ir`.

Configura la conexión y arranca la aplicación:

```bash
export CINEBOX_DB_URL=jdbc:postgresql://localhost:5432/cinebox_avance2
export CINEBOX_DB_USER=postgres
read -rsp 'Contraseña de PostgreSQL: ' CINEBOX_DB_PASSWORD
export CINEBOX_DB_PASSWORD
printf '\n'
mvn -f cinebox-api/pom.xml spring-boot:run
```

Abre [localhost:8080](http://localhost:8080). Spring Boot sirve la interfaz y la API en el mismo origen. La aplicación es una demostración académica local. La selección de un usuario en la interfaz permite probar los flujos y carece de autenticación.

## Módulos

| Módulo | Responsabilidad |
| --- | --- |
| `peliculas` | CRUD, ficha, catálogo y ranking |
| `resenas` | CRUD de críticas y filtro por película |
| `listas` | CRUD y transacción de cabecera y detalle |
| `usuarios` | CRUD, plan, auditoría y Top 4 |
| `directores` | CRUD y restricciones del catálogo |
| `comun` | Respuestas HTTP, errores de negocio y de PostgreSQL, hash de contraseñas |
| `static/js` | Módulos de interfaz para catálogo, reseñas, listas, perfil y gestión |
| `sql` | Modelo, datos, procedimientos, triggers, vista, índices y verificación |

[Diagrama entidad–relación del Avance 2](docs/diagrama_er.png)

## API

En los cinco CRUD, usa `GET /recurso` para listar, `GET /recurso/{id}` para consultar, `POST /recurso` para crear, `PUT /recurso/{id}` para editar y `DELETE /recurso/{id}` para eliminar. Las rutas base son `/peliculas`, `/usuarios`, `/reviews`, `/listas` y `/directores`.

| Método | Ruta | Operación |
| --- | --- | --- |
| GET | `/peliculas/catalogo?titulo=In` | Consulta la vista del catálogo con un prefijo opcional |
| GET | `/peliculas/mejor-calificadas` | Consulta las películas por encima del promedio global |
| GET | `/reviews?peliculaId=1` | Consulta las reseñas de una película |
| GET | `/listas/usuario/{id}` | Filtra listas por usuario |
| GET | `/listas/{id}/peliculas` | Consulta el detalle de una lista en orden |
| POST | `/listas/completa` | Crea una lista y sus películas mediante `@Transactional` |
| PUT | `/usuarios/{id}/plan` | Ejecuta el procedimiento de cambio de plan y activa la auditoría |
| GET | `/usuarios/{id}/auditoria` | Consulta el historial de cambios de plan |
| GET | `/usuarios/{id}/favoritas` | Lista las favoritas por posición |
| PUT | `/usuarios/{id}/favoritas` | Ejecuta el procedimiento de reemplazo del Top 4 |
| POST | `/usuarios/{id}/favoritas` | Agrega la película en la primera posición libre o activa el trigger del límite |

El cuerpo de `POST /listas/completa` y `POST /listas` incluye `usuId`, `titulo`, `descripcion`, `esPublica` y `peliculasIds`. El `PUT` de listas edita título, descripción y visibilidad. El `PUT` de plan recibe `{"plan":"PATRON"}`. El `PUT` de Top 4 recibe `{"peliculasIds":[1,2,3,4]}` y el `POST` de favoritas recibe `{"peliId":5}`.

La API usa `200` para consultas y ediciones, `201` para creaciones y `204` para eliminaciones. Los errores devuelven `{"error":"mensaje"}` con `400` para negocio o entrada inválida, `404` para recursos inexistentes y `409` para restricciones de integridad.

## Demostración del rollback

1. Abre **Listas**, selecciona el usuario 1, escribe un título y crea una lista pública con los IDs `1, 2`.
2. Ejecuta las consultas de [verificación](sql/05_verificar_rollback.sql).
3. Crea una lista pública titulada `Lista prueba rollback` con los IDs `1, 9999` sobre la base semilla. La API responde `409` cuando PostgreSQL intenta guardar el segundo detalle.
4. Ejecuta de nuevo las consultas. Los conteos deben coincidir con los del paso 2 y la consulta por título debe regresar cero filas.

Spring abre la transacción en `ListaService`. PostgreSQL inserta la cabecera y valida cada detalle contra sus llaves foráneas. El primer detalle queda sin confirmar mientras se procesa el segundo y ambos se revierten junto con la cabecera si una sentencia falla. Para una lista privada, la lectura del plan usa `FOR SHARE` para coordinarse con cambios concurrentes del plan. El procedimiento original de creación de listas se conserva como alternativa SQL.

## Verificación automatizada

Con la aplicación en ejecución y una base de pruebas cargada con los scripts 01 a 04, configura `PGHOST`, `PGPORT`, `PGUSER` y `PGDATABASE` para esa misma base. Usa `CINEBOX_TEST_URL` si el puerto HTTP difiere de 8080. Ejecuta:

```bash
python3 scripts/verificar_sistema.py
```

La prueba crea y elimina registros temporales y compara los conteos antes y después del fallo transaccional.

## Integrantes

- Andrés Felipe Carvajal Forero
- Juan David Córdoba Aguirre
