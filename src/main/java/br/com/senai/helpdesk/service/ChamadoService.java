package br.com.senai.helpdesk.service;

import br.com.senai.helpdesk.dto.ChamadoRequestDTO;
import br.com.senai.helpdesk.dto.ChamadoResponseDTO;
import br.com.senai.helpdesk.entity.Chamado;
import br.com.senai.helpdesk.entity.Prioridade;
import br.com.senai.helpdesk.entity.StatusChamado;
import br.com.senai.helpdesk.entity.Tecnico;
import br.com.senai.helpdesk.exception.ConflitoException;
import br.com.senai.helpdesk.exception.RecursoNaoEncontradoException;
import br.com.senai.helpdesk.exception.RegraNegocioException;
import br.com.senai.helpdesk.repository.ChamadoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

/*
 * ============================================================================
 *  ChamadoService   (na base: SolicitacaoService)   *** O CORAÇÃO DA NOTA ***
 * ============================================================================
 *  ABRIR
 *   [REGRA 1] status ABERTO, dataAbertura = agora, sem técnico
 *  ATUALIZAR
 *   [REGRA 2] só ABERTO -> 409; preserva status, datas e técnico
 *  ATRIBUIR
 *   [REGRA 3] só ABERTO                               -> 409
 *   [REGRA 4] técnico existe (404) e ativo            -> 422
 *   [REGRA 5] área do técnico = área do chamado       -> 422
 *   [REGRA 6] técnico com no máximo 3 EM_ATENDIMENTO  -> 422
 *   [REGRA 7] status EM_ATENDIMENTO + dataInicioAtendimento = agora
 *  RESOLVER
 *   [REGRA 8] só EM_ATENDIMENTO                       -> 409
 *   [REGRA 9] status RESOLVIDO + dataResolucao + solucao
 *  CANCELAR
 *   [REGRA 10] só ABERTO                              -> 409
 *
 *  DICA DE PROVA - MÁQUINA DE ESTADOS:
 *   Todo método de ação segue o mesmo molde de 4 linhas:
 *     1. busca (404)
 *     2. confere o status atual (409)
 *     3. confere as outras regras (422)
 *     4. muda o status/datas e salva
 *   Os três métodos de ação usam o mesmo "exigirStatus" para o passo 2.
 * ============================================================================
 */
@Service
public class ChamadoService {

    private static final int LIMITE_EM_ATENDIMENTO = 3;

    private final ChamadoRepository chamadoRepository;
    private final TecnicoService tecnicoService;

    public ChamadoService(ChamadoRepository chamadoRepository, TecnicoService tecnicoService) {
        this.chamadoRepository = chamadoRepository;
        this.tecnicoService = tecnicoService;
    }

    // =========================================================================
    // POST /chamados
    // =========================================================================
    @Transactional
    public ChamadoResponseDTO abrir(ChamadoRequestDTO dto) {
        Chamado chamado = new Chamado();
        copiarDados(dto, chamado);
        // [REGRA 1] o resto (técnico, datas de atendimento, solução) fica null
        chamado.setStatus(StatusChamado.ABERTO);
        chamado.setDataAbertura(agora());
        return ChamadoResponseDTO.fromEntity(chamadoRepository.save(chamado));
    }

    @Transactional(readOnly = true)
    public List<ChamadoResponseDTO> listar(StatusChamado status, Prioridade prioridade, Long tecnicoId) {
        return chamadoRepository.filtrar(status, prioridade, tecnicoId)
                .stream().map(ChamadoResponseDTO::fromEntity).toList();
    }

    @Transactional(readOnly = true)
    public ChamadoResponseDTO buscarPorId(Long id) {
        return ChamadoResponseDTO.fromEntity(buscarEntidadePorId(id));
    }

    // =========================================================================
    // PUT /chamados/{id}
    // =========================================================================
    @Transactional
    public ChamadoResponseDTO atualizar(Long id, ChamadoRequestDTO dto) {
        Chamado chamado = buscarEntidadePorId(id);
        exigirStatus(chamado, StatusChamado.ABERTO, "alterados");   // [REGRA 2]
        copiarDados(dto, chamado);   // não mexe em status, datas nem técnico
        return ChamadoResponseDTO.fromEntity(chamadoRepository.save(chamado));
    }

    // =========================================================================
    // PATCH /chamados/{id}/atribuicao   { "tecnicoId": 1 }
    // =========================================================================
    @Transactional
    public ChamadoResponseDTO atribuir(Long id, Long tecnicoId) {
        Chamado chamado = buscarEntidadePorId(id);                          // 404
        exigirStatus(chamado, StatusChamado.ABERTO, "atribuídos");          // [REGRA 3]

        Tecnico tecnico = tecnicoService.buscarEntidadePorId(tecnicoId);   // [REGRA 4] 404
        if (!Boolean.TRUE.equals(tecnico.getAtivo())) {
            throw new RegraNegocioException("O técnico informado está inativo.");
        }
        // [REGRA 5] enum compara com == (ou !=)
        if (tecnico.getArea() != chamado.getArea()) {
            throw new RegraNegocioException("A área do técnico (" + tecnico.getArea()
                    + ") é diferente da área do chamado (" + chamado.getArea() + ").");
        }
        // [REGRA 6] contagem feita no BANCO
        long emAtendimento = chamadoRepository.countByTecnicoIdAndStatus(tecnicoId, StatusChamado.EM_ATENDIMENTO);
        if (emAtendimento >= LIMITE_EM_ATENDIMENTO) {
            throw new RegraNegocioException("O técnico já possui " + LIMITE_EM_ATENDIMENTO
                    + " chamados em atendimento.");
        }

        // [REGRA 7]
        chamado.setTecnico(tecnico);
        chamado.setStatus(StatusChamado.EM_ATENDIMENTO);
        chamado.setDataInicioAtendimento(agora());
        return ChamadoResponseDTO.fromEntity(chamadoRepository.save(chamado));
    }

    // =========================================================================
    // PATCH /chamados/{id}/resolucao   { "solucao": "..." }
    // =========================================================================
    @Transactional
    public ChamadoResponseDTO resolver(Long id, String solucao) {
        Chamado chamado = buscarEntidadePorId(id);
        exigirStatus(chamado, StatusChamado.EM_ATENDIMENTO, "resolvidos");   // [REGRA 8]

        // [REGRA 9]
        chamado.setSolucao(solucao);
        chamado.setStatus(StatusChamado.RESOLVIDO);
        chamado.setDataResolucao(agora());
        return ChamadoResponseDTO.fromEntity(chamadoRepository.save(chamado));
    }

    // =========================================================================
    // PATCH /chamados/{id}/cancelamento
    // =========================================================================
    @Transactional
    public ChamadoResponseDTO cancelar(Long id) {
        Chamado chamado = buscarEntidadePorId(id);
        exigirStatus(chamado, StatusChamado.ABERTO, "cancelados");   // [REGRA 10]
        chamado.setStatus(StatusChamado.CANCELADO);
        return ChamadoResponseDTO.fromEntity(chamadoRepository.save(chamado));
    }

    @Transactional(readOnly = true)
    public Chamado buscarEntidadePorId(Long id) {
        return chamadoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Chamado não encontrado com o id " + id));
    }

    // =========================================================================
    // Auxiliares
    // =========================================================================

    /** Passo 2 do molde: se o status atual não for o esperado -> 409. */
    private void exigirStatus(Chamado chamado, StatusChamado esperado, String acao) {
        if (chamado.getStatus() != esperado) {
            throw new ConflitoException("Somente chamados " + esperado + " podem ser " + acao
                    + ". Status atual: " + chamado.getStatus() + ".");
        }
    }

    /** Agora, sem os nanossegundos (o JSON fica "2027-03-10T09:15:00"). */
    private LocalDateTime agora() {
        return LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
    }

    private void copiarDados(ChamadoRequestDTO dto, Chamado chamado) {
        chamado.setTitulo(dto.titulo());
        chamado.setDescricao(dto.descricao());
        chamado.setSolicitante(dto.solicitante());
        chamado.setEmailSolicitante(dto.emailSolicitante());
        chamado.setArea(dto.area());
        chamado.setPrioridade(dto.prioridade());
    }
}
