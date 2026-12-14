package br.com.senai.helpdesk.dto;

/*
 * ============================================================================
 *  [FIXO] StatusResponseDTO - resposta da rota pública GET /status
 * ============================================================================
 *  Gera exatamente:  { "status": "online" }
 *  Copie igual.
 * ============================================================================
 */
public record StatusResponseDTO(String status) {
}
