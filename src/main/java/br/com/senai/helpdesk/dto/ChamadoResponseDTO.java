package br.com.senai.helpdesk.dto;

import br.com.senai.helpdesk.entity.Area;
import br.com.senai.helpdesk.entity.Chamado;
import br.com.senai.helpdesk.entity.Prioridade;
import br.com.senai.helpdesk.entity.StatusChamado;

import java.time.LocalDateTime;

/*
 * ============================================================================
 *  ChamadoResponseDTO   (na base: SolicitacaoResponseDTO)
 * ============================================================================
 *  Campos vazios (datas, solução, técnico) aparecem como null no JSON,
 *  igual ao exemplo do enunciado.
 * ============================================================================
 */
public record ChamadoResponseDTO(
        Long id,
        String titulo,
        String descricao,
        String solicitante,
        String emailSolicitante,
        Area area,
        Prioridade prioridade,
        StatusChamado status,
        LocalDateTime dataAbertura,
        LocalDateTime dataInicioAtendimento,
        LocalDateTime dataResolucao,
        String solucao,
        TecnicoResumoDTO tecnico
) {
    public static ChamadoResponseDTO fromEntity(Chamado c) {
        return new ChamadoResponseDTO(
                c.getId(),
                c.getTitulo(),
                c.getDescricao(),
                c.getSolicitante(),
                c.getEmailSolicitante(),
                c.getArea(),
                c.getPrioridade(),
                c.getStatus(),
                c.getDataAbertura(),
                c.getDataInicioAtendimento(),
                c.getDataResolucao(),
                c.getSolucao(),
                TecnicoResumoDTO.fromEntity(c.getTecnico())   // null-safe
        );
    }
}
