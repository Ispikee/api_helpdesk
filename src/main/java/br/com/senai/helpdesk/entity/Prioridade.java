package br.com.senai.helpdesk.entity;

/*
 * Prioridade do chamado. Só classifica (não muda regra nenhuma aqui), mas
 * serve de filtro: GET /chamados?prioridade=CRITICA
 */
public enum Prioridade {
    BAIXA,
    MEDIA,
    ALTA,
    CRITICA
}
