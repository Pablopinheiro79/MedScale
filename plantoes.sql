CREATE TABLE IF NOT EXISTS plantoes (
    id BIGINT PRIMARY KEY,
    medico_id BIGINT NOT NULL REFERENCES medicos(id),
    hospital_id BIGINT NOT NULL REFERENCES hospitais(id),
    inicio TIMESTAMP NOT NULL,
    termino TIMESTAMP NOT NULL,
    CHECK (termino > inicio)
);
