package br.com.senai.helpdesk.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/*
 *  ResolucaoRequestDTO - corpo do PATCH /chamados/{id}/resolucao
 *  (mesma ideia do AtribuicaoRequestDTO: PATCH com corpo pequeno)
 */
public record ResolucaoRequestDTO(
        @NotBlank(message = "A solução é obrigatória")
        @Size(max = 1000, message = "A solução deve ter no máximo 1000 caracteres")
        String solucao
) {
}
