-- Ejecutar antes y después de POST /listas/completa con titulo = 'Lista prueba rollback'
-- y peliculasIds = [1, 9999] en la base semilla. Los conteos deben permanecer iguales.
SELECT COUNT(*) AS cabeceras FROM Lista;
SELECT COUNT(*) AS detalles FROM ListaPelicula;

-- Esta consulta no debe encontrar la lista ni ninguna película asociada por ese intento.
SELECT l.lista_id, l.lista_titulo, lp.peli_id, lp.orden_en_lista
FROM Lista l
LEFT JOIN ListaPelicula lp ON lp.lista_id = l.lista_id
WHERE l.lista_titulo = 'Lista prueba rollback';
