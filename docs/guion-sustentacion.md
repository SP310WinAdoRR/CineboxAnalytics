# Guion de sustentación

1. Abrir el catálogo, buscar una película y mostrar una operación CRUD con registros de prueba.
2. Crear una lista válida y consultar su detalle ordenado.
3. Ejecutar el script de verificación de conteos (`sql/05_verificar_rollback.sql`) y crear una lista cuya segunda película falle. Mostrar el mensaje HTTP 409 y ejecutar las mismas consultas otra vez.
4. Cambiar el plan de un usuario y abrir la auditoría. Configurar cuatro favoritas y mostrar el rechazo de la quinta.
5. Explicar cómo se consultan la vista (`v_catalogo_peliculas`) y el ranking (`GET /peliculas/mejor-calificadas`). Tener disponibles los planes de consulta revisados en `docs/consultas-catalogo.md`.
6. Explicar los bloqueos del cambio de plan (`FOR SHARE` / `FOR UPDATE`) y la concurrencia de favoritas. Diferenciar un error de regla de negocio (`400`, `P0001` / `NegocioException`) del `409` de integridad (`SQLState 23*`).

Preparar datos semilla y ensayar el recorrido con los dos integrantes.
