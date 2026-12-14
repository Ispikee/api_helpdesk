package br.com.senai.helpdesk.entity;

/*
 * ============================================================================
 *  StatusChamado   (na base: StatusSolicitacao)
 * ============================================================================
 *  NOVIDADE: um FLUXO com etapas (máquina de estados):
 *
 *      ABERTO --atribuição--> EM_ATENDIMENTO --resolução--> RESOLVIDO
 *        |
 *        +--cancelamento--> CANCELADO
 *
 *  Cada ação (PATCH) começa com um "if" conferindo o status ATUAL.
 *  Se não for o esperado -> 409 (o estado atual não permite a ação).
 * ============================================================================
 */
public enum StatusChamado {
    ABERTO,
    EM_ATENDIMENTO,
    RESOLVIDO,
    CANCELADO
}
