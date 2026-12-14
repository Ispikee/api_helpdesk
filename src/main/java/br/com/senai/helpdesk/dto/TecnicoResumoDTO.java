package br.com.senai.helpdesk.dto;

import br.com.senai.helpdesk.entity.Area;
import br.com.senai.helpdesk.entity.Tecnico;

/*
 * ============================================================================
 *  TecnicoResumoDTO   (na base: ItemResumoDTO)
 * ============================================================================
 *  NOVIDADE: o técnico pode NÃO existir no chamado (relacionamento opcional).
 *  Por isso o fromEntity devolve null quando recebe null; senão daria
 *  NullPointerException (500) ao listar um chamado ainda sem técnico.
 *  No JSON aparece "tecnico": null.
 * ============================================================================
 */
public record TecnicoResumoDTO(
        Long id,
        String nome,
        Area area
) {
    public static TecnicoResumoDTO fromEntity(Tecnico t) {
        if (t == null) {
            return null;
        }
        return new TecnicoResumoDTO(t.getId(), t.getNome(), t.getArea());
    }
}
