# Incorpora afiches generados con Gemini

## Cambios

Añade 9 archivos WebP para 4 películas, registra el afiche principal y las variantes y actualiza el instalador de pruebas.

## Motivo

El catálogo sirve en el mismo origen los recursos creados con Gemini. La semilla reutiliza los identificadores de los afiches predeterminados existentes.

## Verificación

Ejecutar 07 dos veces y consultar `/peliculas/afiches`. PostgreSQL conservó 9 afiches para 4 películas. Los WebP se sirvieron completos por HTTP.

## Archivos

- `sql/07_afiches_locales.sql`
- `scripts/preparar_bd_pruebas.sh`
- `cinebox-api/src/main/resources/static/afiches/inception-1.webp`
- `cinebox-api/src/main/resources/static/afiches/inception-2.webp`
- `cinebox-api/src/main/resources/static/afiches/parasite-1.webp`
- `cinebox-api/src/main/resources/static/afiches/parasite-2.webp`
- `cinebox-api/src/main/resources/static/afiches/secreto-ojos-1.webp`
- `cinebox-api/src/main/resources/static/afiches/secreto-ojos-2.webp`
- `cinebox-api/src/main/resources/static/afiches/dune-1.webp`
- `cinebox-api/src/main/resources/static/afiches/dune-2.webp`
- `cinebox-api/src/main/resources/static/afiches/dune-3.webp`
