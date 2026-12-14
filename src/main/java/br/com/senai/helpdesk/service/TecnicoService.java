package br.com.senai.helpdesk.service;

import br.com.senai.helpdesk.dto.TecnicoRequestDTO;
import br.com.senai.helpdesk.dto.TecnicoResponseDTO;
import br.com.senai.helpdesk.entity.Area;
import br.com.senai.helpdesk.entity.StatusChamado;
import br.com.senai.helpdesk.entity.Tecnico;
import br.com.senai.helpdesk.exception.ConflitoException;
import br.com.senai.helpdesk.exception.RecursoNaoEncontradoException;
import br.com.senai.helpdesk.exception.RegraNegocioException;
import br.com.senai.helpdesk.repository.ChamadoRepository;
import br.com.senai.helpdesk.repository.TecnicoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/*
 * ============================================================================
 *  TecnicoService   (na base: ItemService)
 * ============================================================================
 *  [REGRA 1] e-mail único (sem diferenciar maiúsculas)            -> 409
 *  [REGRA 2] não inativar técnico com chamados EM_ATENDIMENTO     -> 422
 *            (senão esses chamados ficariam "órfãos")
 * ============================================================================
 */
@Service
public class TecnicoService {

    private final TecnicoRepository tecnicoRepository;
    private final ChamadoRepository chamadoRepository;

    public TecnicoService(TecnicoRepository tecnicoRepository, ChamadoRepository chamadoRepository) {
        this.tecnicoRepository = tecnicoRepository;
        this.chamadoRepository = chamadoRepository;
    }

    @Transactional
    public TecnicoResponseDTO cadastrar(TecnicoRequestDTO dto) {
        // [REGRA 1]
        if (tecnicoRepository.existsByEmailIgnoreCase(dto.email())) {
            throw new ConflitoException("Já existe um técnico cadastrado com o e-mail " + dto.email());
        }
        Tecnico tecnico = new Tecnico();
        copiarDados(dto, tecnico);
        return TecnicoResponseDTO.fromEntity(tecnicoRepository.save(tecnico));
    }

    @Transactional(readOnly = true)
    public List<TecnicoResponseDTO> listar(Area area) {
        List<Tecnico> tecnicos = (area == null)
                ? tecnicoRepository.findAllByOrderByIdAsc()
                : tecnicoRepository.findByAreaOrderByIdAsc(area);
        return tecnicos.stream().map(TecnicoResponseDTO::fromEntity).toList();
    }

    @Transactional(readOnly = true)
    public TecnicoResponseDTO buscarPorId(Long id) {
        return TecnicoResponseDTO.fromEntity(buscarEntidadePorId(id));
    }

    @Transactional
    public TecnicoResponseDTO atualizar(Long id, TecnicoRequestDTO dto) {
        Tecnico tecnico = buscarEntidadePorId(id);

        // [REGRA 1] no PUT ignora o próprio técnico
        if (tecnicoRepository.existsByEmailIgnoreCaseAndIdNot(dto.email(), id)) {
            throw new ConflitoException("Já existe outro técnico cadastrado com o e-mail " + dto.email());
        }

        // [REGRA 2] só verifica se o pedido é para INATIVAR
        boolean vaiInativar = Boolean.FALSE.equals(dto.ativo());
        if (vaiInativar
                && chamadoRepository.countByTecnicoIdAndStatus(id, StatusChamado.EM_ATENDIMENTO) > 0) {
            throw new RegraNegocioException(
                    "O técnico possui chamados em atendimento e não pode ser inativado.");
        }

        copiarDados(dto, tecnico);
        return TecnicoResponseDTO.fromEntity(tecnicoRepository.save(tecnico));
    }

    /** Também usado pelo ChamadoService na atribuição. */
    @Transactional(readOnly = true)
    public Tecnico buscarEntidadePorId(Long id) {
        return tecnicoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Técnico não encontrado com o id " + id));
    }

    private void copiarDados(TecnicoRequestDTO dto, Tecnico tecnico) {
        tecnico.setNome(dto.nome());
        tecnico.setEmail(dto.email());
        tecnico.setArea(dto.area());
        tecnico.setAtivo(dto.ativo() != null ? dto.ativo() : Boolean.TRUE);
    }
}
