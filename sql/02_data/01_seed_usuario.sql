-- =============================================================================
-- ARCHIVO: 02_data/01_seed_usuario.sql
-- REGISTROS: 25 usuarios realistas (12 PATRON y 13 GRATUITO)
-- =============================================================================

INSERT INTO Usuario (usu_nombre, usu_correo, usu_clave, usu_fnacimiento, usu_genero, usu_bio, usu_esPago, usu_fechaRegistro) VALUES
('Andres Carvajal', 'andres@cinebox.com', 'scrypt$9f8e1a2b3c4d5e6f', '2001-05-14', 'Masculino', 'Cinéfilo apasionado del cine de ciencia ficción y narrativas no lineales.', 'PATRON', '2025-01-05'),
('Juan Cordoba', 'juan@cinebox.com', 'scrypt$7a6b5c4d3e2f1a9b', '2002-08-22', 'Masculino', 'Crítico independiente y coleccionista de ediciones restauradas en 35mm.', 'PATRON', '2025-01-06'),
('Camila Torres', 'camila.torres@gmail.com', 'scrypt$1c2d3e4f5a6b7c8d', '1998-11-03', 'Femenino', 'Estudiante de dirección cinematográfica y guión documental.', 'GRATUITO', '2025-01-08'),
('Diana Mendoza', 'diana.mendoza@yahoo.com', 'scrypt$2d3e4f5a6b7c8d9e', '2000-03-30', 'Femenino', 'Maratoneadora de festivales internacionales los fines de semana.', 'GRATUITO', '2025-01-10'),
('Carlos Gomez', 'carlos.gomez@outlook.com', 'scrypt$3e4f5a6b7c8d9e0f', '1995-07-19', 'Masculino', 'Fanático del terror psicológico y el thriller surcoreano.', 'GRATUITO', '2025-01-11'),
('Sophia Lorca', 'sophia.lorca@cinebox.com', 'scrypt$4f5a6b7c8d9e0f1a', '1992-12-05', 'Femenino', 'Directora de cortometrajes y curadora de ciclos de cine europeo.', 'PATRON', '2025-01-12'),
('Mateo Restrepo', 'mateo.restrepo@cinebox.com', 'scrypt$5a6b7c8d9e0f1a2b', '1997-04-18', 'Masculino', 'Editor de sonido y entusiasta del cine IMAX.', 'PATRON', '2025-01-13'),
('Valentina Silva', 'valentina.silva@gmail.com', 'scrypt$6b7c8d9e0f1a2b3c', '2003-01-25', 'Femenino', 'Amante de la animación japonesa y el cine de autor.', 'GRATUITO', '2025-01-14'),
('Santiago Vargas', 'santiago.vargas@cinebox.com', 'scrypt$7c8d9e0f1a2b3c4d', '1994-09-09', 'Masculino', 'Investigador de estética audiovisual y fotografía cinematográfica.', 'PATRON', '2025-01-15'),
('Isabella Rojas', 'isabella.rojas@hotmail.com', 'scrypt$8d9e0f1a2b3c4d5e', '1999-06-12', 'Femenino', 'Seguidora del nuevo cine latinoamericano y argentino.', 'GRATUITO', '2025-01-16'),
('Sebastian Mora', 'sebastian.mora@cinebox.com', 'scrypt$9e0f1a2b3c4d5e6f', '1991-02-28', 'Masculino', 'Programador de cineclub universitario en Bogotá.', 'PATRON', '2025-01-17'),
('Natalia Castro', 'natalia.castro@gmail.com', 'scrypt$0f1a2b3c4d5e6f7a', '2001-10-15', 'Femenino', 'Reseñadora de bandas sonoras y partituras orquestales.', 'GRATUITO', '2025-01-18'),
('Alejandro Duarte', 'alejandro.duarte@cinebox.com', 'scrypt$1a2b3c4d5e6f7a8b', '1989-07-04', 'Masculino', 'Coleccionista de afiches alternativos y arte conceptual.', 'PATRON', '2025-01-19'),
('Gabriela Pineda', 'gabriela.pineda@outlook.com', 'scrypt$2b3c4d5e6f7a8b9c', '2000-12-20', 'Femenino', 'Aficionada al cine negro clásico de los años 50.', 'GRATUITO', '2025-01-20'),
('Daniel Quintero', 'daniel.quintero@cinebox.com', 'scrypt$3c4d5e6f7a8b9c0d', '1996-03-08', 'Masculino', 'Productor audiovisual y analista de taquilla global.', 'PATRON', '2025-01-21'),
('Mariana Lozano', 'mariana.lozano@gmail.com', 'scrypt$4d5e6f7a8b9c0d1e', '2004-05-29', 'Femenino', 'Explorando la filmografía de Cannes y Venecia.', 'GRATUITO', '2025-01-22'),
('Nicolas Herrera', 'nicolas.herrera@cinebox.com', 'scrypt$5e6f7a8b9c0d1e2f', '1993-11-11', 'Masculino', 'Guionista de ficción especulativa y cyberpunk.', 'PATRON', '2025-01-23'),
('Paula Villamizar', 'paula.villamizar@yahoo.com', 'scrypt$6f7a8b9c0d1e2f3a', '1998-08-14', 'Femenino', 'Apasionada del drama histórico y diseño de vestuario.', 'GRATUITO', '2025-01-24'),
('Felipe Delgado', 'felipe.delgado@cinebox.com', 'scrypt$7a8b9c0d1e2f3a4b', '1990-01-31', 'Masculino', 'Director de fotografía especializado en óptica anamórfica.', 'PATRON', '2025-01-25'),
('Laura Benitez', 'laura.benitez@gmail.com', 'scrypt$8b9c0d1e2f3a4b5c', '2002-04-02', 'Femenino', 'Creadora de listas temáticas por décadas.', 'GRATUITO', '2025-01-26'),
('Julian Cárdenas', 'julian.cardenas@cinebox.com', 'scrypt$9c0d1e2f3a4b5c6d', '1995-10-27', 'Masculino', 'Crítico de cine asiático contemporáneo.', 'PATRON', '2025-01-27'),
('Andrea Fajardo', 'andrea.fajardo@outlook.com', 'scrypt$0d1e2f3a4b5c6d7e', '1999-09-17', 'Femenino', 'Entusiasta de documentales musicales y biopics.', 'GRATUITO', '2025-01-28'),
('Esteban Navas', 'esteban.navas@cinebox.com', 'scrypt$1e2f3a4b5c6d7e8f', '1988-06-23', 'Masculino', 'Restaurador fílmico y archivero cinematográfico.', 'PATRON', '2025-01-29'),
('Valeria Ocampo', 'valeria.ocampo@gmail.com', 'scrypt$2f3a4b5c6d7e8f9a', '2001-02-09', 'Femenino', 'Amante del cine independiente norteamericano (A24).', 'GRATUITO', '2025-01-30'),
('Rodrigo Salazar', 'rodrigo.salazar@hotmail.com', 'scrypt$3a4b5c6d7e8f9a0b', '1997-12-01', 'Masculino', 'Cinéfilo nocturno y seguidor del cine de misterio.', 'GRATUITO', '2025-01-31');
