package br.com.senai.helpdesk.dto;

import br.com.senai.helpdesk.entity.Area;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/*
 * ============================================================================
 *  TecnicoRequestDTO - corpo do POST /tecnicos e PUT /tecnicos/{id}
 *  (na base: ItemRequestDTO)
 * ============================================================================
 *  @Email sozinho ACEITA null -> sempre junte com @NotBlank.
 *  Enum: só @NotNull (valor inexistente -> 400 automático).
 * ============================================================================
 */
public record TecnicoRequestDTO(

        @NotBlank(message = "O nome é obrigatório")
        @Size(max = 150, message = "O nome deve ter no máximo 150 caracteres")
        String nome,

        @NotBlank(message = "O e-mail é obrigatório")
        @Email(message = "O e-mail deve estar em um formato válido")
        @Size(max = 150, message = "O e-mail deve ter no máximo 150 caracteres")
        String email,

        @NotNull(message = "A área é obrigatória")
        Area area,

        Boolean ativo
) {
}
