# Arquitectura de CineBox Analytics

La entrega 2 documentó el modelo PostgreSQL de 17 tablas en `Entrega2_CineBoxAnalytics.pdf`, el informe Word y los fuentes LaTeX `Documento/secciones/01_modelo_datos.tex`, `02_script_creacion.tex`, `04_procedimientos_triggers.tex` y `05_diseno_transaccional.tex`. El [diagrama de la entrega 2](diagrama_er.png) conserva ese modelo. La edición cinéfila añade una interfaz para la cuenta personal y mantiene el acceso relacional a través de Spring Boot y JdbcTemplate.

## Capas y modelo

| Capa | Implementación de la edición cinéfila |
| --- | --- |
| Interfaz | HTML y CSS responsivos. Los módulos JavaScript gestionan APIs, sesión, catálogo, ficha con cinco estrellas y medias estrellas, y espacio personal. |
| API | `sesion` autentica y protege escrituras con token CSRF. Reseñas, listas, afiches y favoritas usan el identificador de la sesión. La ruta `/mi` consulta datos del titular. |
| Datos | `06_cuentas_y_afiches.sql` añade `UsuarioCredencial`, relacionada 1:0..1 con `Usuario`. El perfil se conserva cuando carece de una credencial compatible. |
| Contraseñas | PBKDF2-HMAC-SHA256 con sal aleatoria y 600 000 iteraciones. La migración mueve hashes compatibles y elimina la columna anterior. La sesión rota su cookie y su token al autenticar. El cierre invalida la sesión. |
| Afiches | `07_afiches_locales.sql` registra nueve WebP generados mediante la herramienta de imágenes de Gemini en Antigravity CLI, ejecutada desde el equipo. Dune tiene tres variantes. Inception, Parasite y El Secreto de sus Ojos tienen dos cada una. El servidor sirve los archivos locales. |
| Integridad | Cada película admite un afiche predeterminado. Una clave foránea compuesta comprueba que la preferencia pertenezca a la película. La API y PostgreSQL comprueban los incrementos de media estrella. Los datos históricos se conservan y las restricciones nuevas se aplican en las escrituras. |

## Triggers, funciones y procedimientos del Avance 2

[Orquestador de objetos programables](../sql/03_procedimientos_triggers.sql)

| Objeto y regla | Estado e integración |
| --- | --- |
| `trg_auditar_cambio_suscripcion` / `fn_auditar_cambio_suscripcion` (RN-11) | Se conserva. Captura cambios de plan después de actualizar `Usuario`. El dueño consulta su historial por `GET /mi/auditoria`. |
| `trg_validar_poster_patron` / `fn_validar_poster_patron` (RN-08) | Se conserva y usa `FOR SHARE`. Impide guardar o actualizar la preferencia sin plan PATRON. La API también comprueba el plan antes de elegir o restablecer. |
| `trg_validar_fecha_publicacion` / `fn_validar_fecha_publicacion` (RN-09) | Se conserva sobre `Review`. Impide registrar una reseña anterior al alta del usuario. El servidor asigna la fecha de las reseñas nuevas. |
| `trg_validar_limite_favoritas` / `fn_validar_limite_favoritas` (RN-10) | Se conserva. Aplica el límite de cuatro favoritas antes de insertar y bloquea la fila del usuario con `FOR UPDATE`. |
| `pr_cambiar_plan_usuario` (RF-04) | Disponible bajo operación administrativa en PostgreSQL. Bloquea el usuario y activa la auditoría. La cuenta puede leer el historial sin cambiar su propio plan. |
| `pr_configurar_top4_favoritas` (RF-08) | Integrado en **Mi cine** por `PUT /mi/favoritas`. Valida que las cuatro películas sean distintas y existan antes de reemplazarlas en una transacción. |
| `pr_crear_lista_personalizada` (RF-09) | Disponible para invocación SQL. El recorrido web ejecuta `ListaService` con `@Transactional` y revierte cabecera y detalles cuando falla una película. |

La entrega final añade la vista `v_catalogo_peliculas` y dos índices de consulta para prefijos de título y orden de reseñas. La migración 06 añade los índices de afiche predeterminado y pertenencia a película.

## Pendientes identificados al contrastar la entrega 2

- **Póster asociado a una reseña.** La entrega 2 prevé `Review.poster_id` como elección por reseña, con el predeterminado cuando el campo es nulo. La edición actual personaliza el afiche por cuenta y película mediante `UsuarioPeliculaPoster`. Queda pendiente permitir una elección independiente al redactar una reseña.
- **Cambio de plan desde la web.** El procedimiento y la auditoría están disponibles en PostgreSQL y el historial está en el perfil. Queda pendiente un flujo de otorgamiento o cancelación con autoridad separada, si el alcance incluye la gestión de suscripciones.
- **Inmutabilidad de la auditoría.** El trigger registra cambios, pero la tabla admite modificaciones con permisos SQL suficientes y se elimina en cascada al borrar un usuario. La restricción de solo anexado prevista requiere definir permisos y retención.
- **Fecha de listas.** El Word de la entrega 2 menciona listas en RN-09. El código de esa misma entrega, su prueba y el PDF solo aplican el trigger a `Review`. La app fecha automáticamente las listas. Si se habilitan importaciones fechadas, queda por confirmar y definir la regla para esos registros.
- **Metadatos y comentarios por elemento.** El elenco, los géneros, los premios y `ListaPelicula.comentario_item` están en el modelo y sus datos de prueba. Queda pendiente exponer esos datos en el API y en la interfaz.

Documentos existentes como `docs/casos-de-uso.md`, `docs/evidencia-rollback.md` y `docs/guion-sustentacion.md` conservan la evidencia y el alcance de la edición anterior.
