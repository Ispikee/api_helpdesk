-- ============================================================================
-- V1 - estrutura inicial: tabela de TÉCNICOS
--      (na base: V1__criar_tabela_itens.sql)
-- ============================================================================
-- REGRAS DO FLYWAY (decore):
--   - nome: V<versão>__<descrição>.sql  (DOIS underlines depois do número)
--   - pasta: src/main/resources/db/migration
--   - NUNCA edite uma migration que já rodou: crie uma V3, V4...
--
-- O QUE MUDOU EM RELAÇÃO À BASE:
--   - codigo -> email (UNIQUE)
--   - capacidade saiu; entrou area (ENUM guardado como texto + CHECK)
-- ============================================================================

CREATE TABLE tecnicos (
    id     BIGSERIAL    PRIMARY KEY,
    nome   VARCHAR(150) NOT NULL,
    email  VARCHAR(150) NOT NULL,
    area   VARCHAR(20)  NOT NULL,
    ativo  BOOLEAN      NOT NULL DEFAULT TRUE,

    CONSTRAINT uk_tecnicos_email UNIQUE (email),
    CONSTRAINT ck_tecnicos_area CHECK (area IN ('REDES', 'HARDWARE', 'SOFTWARE', 'SISTEMAS'))
);
