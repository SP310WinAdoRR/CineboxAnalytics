# Revisión del diagrama relacional

Comparación de `docs/diagrama_er.png` y `sql/01_schema/` sobre una instalación limpia en PostgreSQL 18.6:

- [x] Confirmar las 17 tablas, incluyendo las tablas puente.
- [x] Identificar las claves primarias simples y compuestas (`17` claves primarias en `information_schema.table_constraints`).
- [x] Comparar las referencias foráneas y las cardinalidades (`21` llaves foráneas registradas, `38` restricciones PK/FK en total).
- [x] Revisar las reglas de eliminación de reseñas, detalles de lista y relaciones con directores.
- [ ] Contraste visual final de `docs/diagrama_er.png` frente al DDL para ajustar la imagen o leyenda si hiciera falta.

```sql
SELECT table_name, constraint_name, constraint_type
FROM information_schema.table_constraints
WHERE table_schema = 'public'
  AND constraint_type IN ('PRIMARY KEY', 'FOREIGN KEY')
ORDER BY table_name, constraint_type, constraint_name;
```

## Resultados observados en PostgreSQL 18.6

- **Tablas**: `17` tablas en el esquema `public` (`actor`, `auditoriasuscripcion`, `director`, `lista`, `listapelicula`, `pelicula`, `peliculadirector`, `peliculaelenco`, `peliculagenero`, `peliculaposter`, `peliculapremio`, `peliculaproductora`, `productora`, `review`, `usuario`, `usuariofavorita`, `usuariopeliculaposter`).
- **Reglas de eliminación verificadas en `information_schema.referential_constraints`**:
  - `listapelicula`: `listapelicula_lista_id_fkey` (`CASCADE`), `listapelicula_peli_id_fkey` (`CASCADE`).
  - `peliculadirector`: `peliculadirector_dir_id_fkey` (`RESTRICT`), `peliculadirector_peli_id_fkey` (`CASCADE`).
  - `review`: `review_peli_id_fkey` (`CASCADE`), `review_poster_id_fkey` (`SET NULL`), `review_usu_id_fkey` (`CASCADE`).
