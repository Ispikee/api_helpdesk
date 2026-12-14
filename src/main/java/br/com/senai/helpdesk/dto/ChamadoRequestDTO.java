package br.com.senai.helpdesk.dto;

import br.com.senai.helpdesk.entity.Area;
import br.com.senai.helpdesk.entity.Prioridade;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/*
 * ============================================================================
 *  ChamadoRequestDTO - corpo do POST /chamados e PUT /chamados/{id}
 *  (na base: SolicitacaoRequestDTO)
 * ============================================================================
 *  NÃO tem tecnicoId! O técnico entra por uma AÇÃO separada
 *  (PATCH /chamados/{id}/atribuicao), com regras próprias.
 *  Também não tem status, datas nem solução: o service controla.
 * ============================================================================
 */
public record ChamadoRequestDTO(

        @NotBlank(message = "O título é obrigatório")
        @Size(max = 120, message = "O título deve ter no máximo 120 caracteres")
        String titulo,

        @NotBlank(message = "A descrição é obrigatória")
        @Size(max = 1000, message = "A descrição deve ter no máximo 1000 caracteres")
        String descricao,

        @NotBlank(message = "O nome do solicitante é obrigatório")
        @Size(max = 150, message = "O nome do solicitante deve ter no máximo 150 caracteres")
        String solicitante,

        @NotBlank(message = "O e-mail do solicitante é obrigatório")
        @Email(message = "O e-mail do solicitante deve estar em um formato válido")
        String emailSolicitante,

        @NotNull(message = "A área é obrigatória")
        Area area,

        @NotNull(message = "A prioridade é obrigatória")
        Prioridade prioridade
) {
}
