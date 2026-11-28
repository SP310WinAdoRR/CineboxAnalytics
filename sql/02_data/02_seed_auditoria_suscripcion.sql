-- =============================================================================
-- ARCHIVO: 02_data/02_seed_auditoria_suscripcion.sql
-- REGISTROS: 22 eventos históricos de cambio de suscripción (RNF-05, RN-11)
-- =============================================================================

INSERT INTO AuditoriaSuscripcion (usu_id, aud_planAnterior, aud_planNuevo, aud_fecha) VALUES
(1, 'GRATUITO', 'PATRON', '2025-01-06 09:15:00'),
(2, 'GRATUITO', 'PATRON', '2025-01-07 10:30:00'),
(6, 'GRATUITO', 'PATRON', '2025-01-13 14:20:00'),
(7, 'GRATUITO', 'PATRON', '2025-01-14 16:45:00'),
(9, 'GRATUITO', 'PATRON', '2025-01-16 11:10:00'),
(11, 'GRATUITO', 'PATRON', '2025-01-18 18:05:00'),
(13, 'GRATUITO', 'PATRON', '2025-01-20 08:50:00'),
(15, 'GRATUITO', 'PATRON', '2025-01-22 19:30:00'),
(17, 'GRATUITO', 'PATRON', '2025-01-24 12:00:00'),
(19, 'GRATUITO', 'PATRON', '2025-01-26 15:40:00'),
(21, 'GRATUITO', 'PATRON', '2025-01-28 20:15:00'),
(23, 'GRATUITO', 'PATRON', '2025-01-30 17:25:00'),
(4, 'GRATUITO', 'PATRON', '2025-01-15 10:00:00'),
(4, 'PATRON', 'GRATUITO', '2025-02-15 10:00:00'),
(5, 'GRATUITO', 'PATRON', '2025-01-18 11:30:00'),
(5, 'PATRON', 'GRATUITO', '2025-02-18 11:30:00'),
(8, 'GRATUITO', 'PATRON', '2025-01-20 13:00:00'),
(8, 'PATRON', 'GRATUITO', '2025-02-20 13:00:00'),
(10, 'GRATUITO', 'PATRON', '2025-01-22 09:45:00'),
(10, 'PATRON', 'GRATUITO', '2025-02-22 09:45:00'),
(12, 'GRATUITO', 'PATRON', '2025-01-25 16:10:00'),
(12, 'PATRON', 'GRATUITO', '2025-02-25 16:10:00');
