-- =============================================================================
-- ARCHIVO: 02_data/08_seed_pelicula_premio.sql
-- REGISTROS: 25 galardones internacionales (cumple RN-12: premio_anio >= 1895)
-- =============================================================================

INSERT INTO PeliculaPremio (peli_id, premio_nombre, festival, premio_anio) VALUES
(1, 'Mejor Fotografía', 'Academy Awards (Oscars)', 2011),
(1, 'Mejor Edición de Sonido', 'Academy Awards (Oscars)', 2011),
(2, 'Palma de Oro', 'Festival de Cannes', 2019),
(2, 'Mejor Película', 'Academy Awards (Oscars)', 2020),
(3, 'Mejor Película de Habla No Inglesa', 'Academy Awards (Oscars)', 2010),
(4, 'Mejor Sonido', 'Academy Awards (Oscars)', 2025),
(5, 'Mejor Montaje', 'Academy Awards (Oscars)', 2015),
(5, 'Mejor Actor de Reparto', 'Academy Awards (Oscars)', 2015),
(6, 'Palma de Oro', 'Festival de Cannes', 1994),
(7, 'Mejores Efectos Visuales', 'Academy Awards (Oscars)', 2015),
(8, 'Oso de Oro', 'Festival Internacional de Cine de Berlín', 2002),
(9, 'Mejor Montaje Internacional', 'BAFTA Awards', 2003),
(10, 'Gran Premio del Jurado', 'Festival Internacional de Cine de Berlín', 2014),
(11, 'Gran Premio del Jurado', 'Festival de Cannes', 2004),
(12, 'Mejor Edición de Sonido', 'Academy Awards (Oscars)', 2017),
(13, 'Mejor Dirección de Arte', 'Academy Awards (Oscars)', 2007),
(14, 'Mejor Película', 'Academy Awards (Oscars)', 2023),
(15, 'León de Oro', 'Festival Internacional de Cine de Venecia', 2018),
(16, 'Palma de Oro', 'Festival de Cannes', 2023),
(17, 'Gran Premio', 'Festival de Cannes', 2023),
(18, 'Mejor Película', 'Academy Awards (Oscars)', 2024),
(19, 'León de Oro', 'Festival Internacional de Cine de Venecia', 2023),
(20, 'Mejor Diseño de Producción', 'Academy Awards (Oscars)', 2016),
(23, 'Premio Art Cinema', 'Quincena de Realizadores - Cannes', 2015),
(25, 'Mejor Guión', 'Festival de Cannes', 2021);
