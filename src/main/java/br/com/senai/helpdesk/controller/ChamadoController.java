package br.com.senai.helpdesk.controller;

import br.com.senai.helpdesk.dto.AtribuicaoRequestDTO;
import br.com.senai.helpdesk.dto.ChamadoRequestDTO;
import br.com.senai.helpdesk.dto.ChamadoResponseDTO;
import br.com.senai.helpdesk.dto.ResolucaoRequestDTO;
import br.com.senai.helpdesk.entity.Prioridade;
import br.com.senai.helpdesk.entity.StatusChamado;
import br.com.senai.helpdesk.service.ChamadoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/*
 * ============================================================================
 *  ChamadoController - /chamados   (na base: SolicitacaoController)
 * ============================================================================
 *   POST  /chamados                                     -> 201 + Location
 *   GET   /chamados[?status=&prioridade=&tecnicoId=]    -> 200
 *   GET   /chamados/{id}                                -> 200 / 404
 *   PUT   /chamados/{id}                                -> 200
 *   PATCH /chamados/{id}/atribuicao   {tecnicoId}       -> 200
 *   PATCH /chamados/{id}/resolucao    {solucao}         -> 200
 *   PATCH /chamados/{id}/cancelamento (sem corpo)       -> 200
 *
 *  NOVIDADE: PATCH COM CORPO. Igual ao POST: @Valid @RequestBody + DTO.
 *  O controller "desembrulha" o DTO e passa só o valor ao service.
 * ============================================================================
 */
@RestController
@RequestMapping("/chamados")
public class ChamadoController {

    private final ChamadoService chamadoService;

    public ChamadoController(ChamadoService chamadoService) {
        this.chamadoService = chamadoService;
    }

    @PostMapping
    public ResponseEntity<ChamadoResponseDTO> abrir(@Valid @RequestBody ChamadoRequestDTO dto) {
        ChamadoResponseDTO criado = chamadoService.abrir(dto);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(criado.id()).toUri();
        return ResponseEntity.created(location).body(criado);
    }

    @GetMapping
    public ResponseEntity<List<ChamadoResponseDTO>> listar(
            @RequestParam(required = false) StatusChamado status,
            @RequestParam(required = false) Prioridade prioridade,
            @RequestParam(required = false) Long tecnicoId) {
        return ResponseEntity.ok(chamadoService.listar(status, prioridade, tecnicoId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ChamadoResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(chamadoService.buscarPorId(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ChamadoResponseDTO> atualizar(@PathVariable Long id,
                                                        @Valid @RequestBody ChamadoRequestDTO dto) {
        return ResponseEntity.ok(chamadoService.atualizar(id, dto));
    }

    @PatchMapping("/{id}/atribuicao")
    public ResponseEntity<ChamadoResponseDTO> atribuir(@PathVariable Long id,
                                                       @Valid @RequestBody AtribuicaoRequestDTO dto) {
        return ResponseEntity.ok(chamadoService.atribuir(id, dto.tecnicoId()));
    }

    @PatchMapping("/{id}/resolucao")
    public ResponseEntity<ChamadoResponseDTO> resolver(@PathVariable Long id,
                                                       @Valid @RequestBody ResolucaoRequestDTO dto) {
        return ResponseEntity.ok(chamadoService.resolver(id, dto.solucao()));
    }

    @PatchMapping("/{id}/cancelamento")
    public ResponseEntity<ChamadoResponseDTO> cancelar(@PathVariable Long id) {
        return ResponseEntity.ok(chamadoService.cancelar(id));
    }
}
