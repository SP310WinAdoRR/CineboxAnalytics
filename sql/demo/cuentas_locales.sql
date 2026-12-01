-- Datos ficticios de demostración local. Ejecutar después de la migración 06.
\set ON_ERROR_STOP on
BEGIN;
WITH cuentas AS (
    INSERT INTO Usuario (usu_nombre, usu_correo, usu_fnacimiento, usu_genero, usu_espago)
    VALUES ('Cuenta de demostración', 'demo@cinebox.test', '2000-01-01', 'Otro', 'GRATUITO'),
           ('Cuenta PATRON', 'patron@cinebox.test', '2000-01-01', 'Otro', 'PATRON')
    ON CONFLICT (usu_correo) DO NOTHING
    RETURNING usu_id, usu_correo
)
INSERT INTO UsuarioCredencial (usu_id, clave_hash)
SELECT usu_id, CASE usu_correo
    WHEN 'demo@cinebox.test' THEN 'pbkdf2-sha256$600000$idUUFAw8CjV0whdsO1GS1w==$0XOH+duRCRUBqkPi3/q5j7EOWt7jOXKaIWQfLcrsb+w='
    ELSE 'pbkdf2-sha256$600000$4SUlvaiFyiRR5mCQ3m/E2A==$QWlkb64FheaElskw0IzOKWUrPcSOpIGwBEpl+kSjX2o='
END FROM cuentas;
COMMIT;
