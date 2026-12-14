-- ============================================================================
-- V2 - evolução: CHAMADOS + relacionamento com TÉCNICOS
--      (na base: V2__criar_tabela_solicitacoes.sql)
-- ============================================================================
-- Relacionamento: 1 técnico -> N chamados (FK tecnico_id).
--
-- *** A GRANDE NOVIDADE: A FK É OPCIONAL (aceita NULL) ***
--   tecnico_id BIGINT  (SEM "NOT NULL")
--   O chamado nasce sem técnico e só recebe um na atribuição.
--   Na entidade isso vira @ManyToOne(optional = true) e
--   @JoinColumn(nullable = true).
--
-- Outras diferenças:
--   - TRÊS enums: area, prioridade e status (cada um com seu CHECK)
--   - várias datas que começam NULL e são preenchidas ao longo do fluxo
--   - descricao e solucao maiores -> VARCHAR(1000)
-- ============================================================================

CREATE TABLE chamados (
    id                       BIGSERIAL     PRIMARY KEY,
    titulo                   VARCHAR(120)  NOT NULL,
    descricao                VARCHAR(1000) NOT NULL,
    solicitante              VARCHAR(150)  NOT NULL,
    email_solicitante        VARCHAR(150)  NOT NULL,
    area                     VARCHAR(20)   NOT NULL,
    prioridade               VARCHAR(20)   NOT NULL,
    status                   VARCHAR(20)   NOT NULL,
    data_abertura            TIMESTAMP     NOT NULL,
    data_inicio_atendimento  TIMESTAMP,
    data_resolucao           TIMESTAMP,
    solucao                  VARCHAR(1000),
    tecnico_id               BIGINT,

    CONSTRAINT fk_chamados_tecnico FOREIGN KEY (tecnico_id) REFERENCES tecnicos (id),
    CONSTRAINT ck_chamados_area CHECK (area IN ('REDES', 'HARDWARE', 'SOFTWARE', 'SISTEMAS')),
    CONSTRAINT ck_chamados_prioridade CHECK (prioridade IN ('BAIXA', 'MEDIA', 'ALTA', 'CRITICA')),
    CONSTRAINT ck_chamados_status CHECK (status IN ('ABERTO', 'EM_ATENDIMENTO', 'RESOLVIDO', 'CANCELADO'))
);

CREATE INDEX idx_chamados_tecnico ON chamados (tecnico_id);
CREATE INDEX idx_chamados_status ON chamados (status);
