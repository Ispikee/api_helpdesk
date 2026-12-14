package br.com.senai.helpdesk.dto;

import br.com.senai.helpdesk.entity.Area;
import br.com.senai.helpdesk.entity.Tecnico;

/*
 *  TecnicoResponseDTO   (na base: ItemResponseDTO)
 */
public record TecnicoResponseDTO(
        Long id,
        String nome,
        String email,
        Area area,
        Boolean ativo
) {
    public static TecnicoResponseDTO fromEntity(Tecnico t) {
        return new TecnicoResponseDTO(t.getId(), t.getNome(), t.getEmail(), t.getArea(), t.getAtivo());
    }
}
