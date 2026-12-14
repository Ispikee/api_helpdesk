package br.com.senai.helpdesk.entity;

/*
 * ============================================================================
 *  Area - enum usado em DUAS entidades (Tecnico e Chamado)
 * ============================================================================
 *  Um enum pode ser reaproveitado: a regra "área do técnico = área do
 *  chamado" vira uma simples comparação com == no service.
 *  Os valores precisam ser IGUAIS aos dos CHECK nas migrations V1 e V2.
 * ============================================================================
 */
public enum Area {
    REDES,
    HARDWARE,
    SOFTWARE,
    SISTEMAS
}
