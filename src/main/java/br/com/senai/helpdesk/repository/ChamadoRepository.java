package br.com.senai.helpdesk.repository;

import br.com.senai.helpdesk.entity.Chamado;
import br.com.senai.helpdesk.entity.Prioridade;
import br.com.senai.helpdesk.entity.StatusChamado;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/*
 * ============================================================================
 *  ChamadoRepository   (na base: SolicitacaoRepository)
 * ============================================================================
 */
public interface ChamadoRepository extends JpaRepository<Chamado, Long> {

    /*
     * *** PEGADINHA DO RELACIONAMENTO OPCIONAL ***
     *  Se escrever  "c.tecnico.id = :tecnicoId"  direto no WHERE, o JPA cria
     *  um INNER JOIN com tecnicos, e os chamados SEM técnico SOMEM da lista,
     *  mesmo quando o filtro tecnicoId não foi informado.
     *
     *  Solução: LEFT JOIN c.tecnico t  ->  mantém os chamados sem técnico
     *  (t fica null) e o filtro usa t.id.
     *
     *  Long e enum podem ir null com "IS NULL" sem problema.
     */
    @Query("""
            SELECT c FROM Chamado c
            LEFT JOIN c.tecnico t
            WHERE (:status IS NULL OR c.status = :status)
              AND (:prioridade IS NULL OR c.prioridade = :prioridade)
              AND (:tecnicoId IS NULL OR t.id = :tecnicoId)
            ORDER BY c.id
            """)
    List<Chamado> filtrar(@Param("status") StatusChamado status,
                          @Param("prioridade") Prioridade prioridade,
                          @Param("tecnicoId") Long tecnicoId);

    /** Quantos chamados com esse status o técnico tem (limite de 3). */
    long countByTecnicoIdAndStatus(Long tecnicoId, StatusChamado status);
}
