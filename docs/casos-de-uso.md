# Casos de uso de CineBox Analytics

| Actor | Objetivo | Ruta de referencia |
| --- | --- | --- |
| Visitante | Consultar el catálogo | `GET /peliculas/catalogo` |
| Visitante | Buscar películas por el inicio del título | `GET /peliculas/catalogo?titulo=In` |
| Visitante | Consultar una ficha | `GET /peliculas/{id}` |
| Visitante | Ver reseñas de una película | `GET /reviews?peliculaId={id}` |
| Usuario de la demostración | Publicar una reseña | `POST /reviews` |
| Usuario de la demostración | Crear una lista con películas | `POST /listas/completa` |
| Usuario de la demostración | Consultar el detalle ordenado de una lista | `GET /listas/{id}/peliculas` |
| Usuario de la demostración | Cambiar el plan de suscripción | `PUT /usuarios/{id}/plan` |
| Usuario de la demostración | Consultar la auditoría de su plan | `GET /usuarios/{id}/auditoria` |
| Usuario de la demostración | Configurar el Top 4 | `PUT /usuarios/{id}/favoritas` |
| Visitante | Ver las películas por encima del promedio global | `GET /peliculas/mejor-calificadas` |
| Responsable de gestión | Gestionar directores | `GET y POST /directores`; `GET, PUT y DELETE /directores/{id}` |

## Flujo transaccional principal (`POST /listas/completa`)

1. `ListaService.crearListaCompleta` abre una transacción Spring (`@Transactional`) y valida título no vacío, lista de películas no vacía y `usuId > 0`.
2. Si la lista es privada (`esPublica = false`), `ListaRepository.bloquearYLeerPlan` ejecuta `SELECT usu_espago FROM usuario WHERE usu_id = ? FOR SHARE` para validar que el usuario tenga plan `PATRON`.
3. `ListaRepository.insertarCabecera` inserta la cabecera en `Lista` y obtiene `lista_id` con `RETURNING lista_id`.
4. Para cada `peliId` en orden secuencial, `ListaRepository.agregarPelicula` inserta en `ListaPelicula`; si una película no existe o está repetida, PostgreSQL lanza error de llave foránea o clave primaria (`409 Conflict`) y revierte tanto los detalles previos como la cabecera.
