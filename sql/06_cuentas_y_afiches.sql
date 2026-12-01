-- Aplicar después de 01 a 04, sobre una instalación nueva o existente.
-- Los afiches y credenciales de prueba se instalan por separado.
\set ON_ERROR_STOP on
BEGIN;

CREATE TABLE IF NOT EXISTS UsuarioCredencial (
    usu_id INT PRIMARY KEY REFERENCES Usuario(usu_id) ON DELETE CASCADE,
    clave_hash VARCHAR(255) NOT NULL
        CHECK (clave_hash ~ '^pbkdf2-sha256\$600000\$[A-Za-z0-9+/]{22}==\$[A-Za-z0-9+/]{43}=$')
);

DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM information_schema.columns
               WHERE table_schema = current_schema() AND table_name = 'usuario' AND column_name = 'usu_clave') THEN
        INSERT INTO UsuarioCredencial (usu_id, clave_hash)
        SELECT usu_id, usu_clave FROM Usuario
        WHERE usu_clave ~ '^pbkdf2-sha256\$600000\$[A-Za-z0-9+/]{22}==\$[A-Za-z0-9+/]{43}=$'
        ON CONFLICT (usu_id) DO NOTHING;
        ALTER TABLE Usuario DROP COLUMN usu_clave;
    END IF;
END;
$$;

CREATE UNIQUE INDEX IF NOT EXISTS uq_poster_predeterminado
    ON PeliculaPoster (peli_id) WHERE poster_espredeterminado;
CREATE UNIQUE INDEX IF NOT EXISTS uq_poster_pelicula_id
    ON PeliculaPoster (peli_id, poster_id);

-- Los datos históricos conservan sus afiches. NOT VALID permite migrar si
-- existen datos anteriores que requieran limpieza y valida toda nueva escritura.
ALTER TABLE UsuarioPeliculaPoster DROP CONSTRAINT IF EXISTS fk_preferencia_poster_de_pelicula;
ALTER TABLE UsuarioPeliculaPoster ADD CONSTRAINT fk_preferencia_poster_de_pelicula
    FOREIGN KEY (peli_id, poster_id) REFERENCES PeliculaPoster (peli_id, poster_id) NOT VALID;

ALTER TABLE Review DROP CONSTRAINT IF EXISTS review_incremento_medio;
ALTER TABLE Review ADD CONSTRAINT review_incremento_medio
    CHECK (mod(review_score, 0.5) = 0) NOT VALID;

\ir 03_programmability/triggers/02_trg_validar_poster_patron.sql
COMMIT;
