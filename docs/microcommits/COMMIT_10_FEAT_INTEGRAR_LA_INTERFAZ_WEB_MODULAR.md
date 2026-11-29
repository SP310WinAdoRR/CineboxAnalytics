# Microcommit 10

Fecha de autor asignada al ordenar los cambios existentes: 2026-11-29T15:00:00-05:00. La fecha de registro se conserva en Git.

## Qué se hizo y por qué

Conecta los módulos del navegador con la API y muestra sus mensajes de error.

## Archivos

- `cinebox-api/src/main/resources/static/index.html`
- `cinebox-api/src/main/resources/static/styles.css`
- `cinebox-api/src/main/resources/static/js/api.js`
- `cinebox-api/src/main/resources/static/js/app.js`
- `cinebox-api/src/main/resources/static/js/catalogo.js`
- `cinebox-api/src/main/resources/static/js/gestion.js`
- `cinebox-api/src/main/resources/static/js/listas.js`
- `cinebox-api/src/main/resources/static/js/perfil.js`
- `cinebox-api/src/main/resources/static/js/resenas.js`

## Verificación

```text
$ node --input-type=module --check < cinebox-api/src/main/resources/static/js/api.js
(salida 0)

$ node --input-type=module --check < cinebox-api/src/main/resources/static/js/app.js
(salida 0)

$ node --input-type=module --check < cinebox-api/src/main/resources/static/js/catalogo.js
(salida 0)

$ node --input-type=module --check < cinebox-api/src/main/resources/static/js/gestion.js
(salida 0)

$ node --input-type=module --check < cinebox-api/src/main/resources/static/js/listas.js
(salida 0)

$ node --input-type=module --check < cinebox-api/src/main/resources/static/js/perfil.js
(salida 0)

$ node --input-type=module --check < cinebox-api/src/main/resources/static/js/resenas.js
(salida 0)
```
