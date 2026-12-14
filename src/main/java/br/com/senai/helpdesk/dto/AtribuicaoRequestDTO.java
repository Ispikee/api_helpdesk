package br.com.senai.helpdesk.dto;

import jakarta.validation.constraints.NotNull;

/*
 * ============================================================================
 *  AtribuicaoRequestDTO - corpo do PATCH /chamados/{id}/atribuicao
 * ============================================================================
 *  NOVIDADE: PATCH COM CORPO. Quando a ação precisa de um dado (aqui, qual
 *  técnico), crie um DTO pequeno só com esse campo e use @Valid no controller.
 *  Sem tecnicoId -> 400.
 * ============================================================================
 */
public record AtribuicaoRequestDTO(
        @NotNull(message = "O técnico é obrigatório")
        Long tecnicoId
) {
}
