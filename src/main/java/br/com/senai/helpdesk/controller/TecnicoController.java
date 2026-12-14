package br.com.senai.helpdesk.controller;

import br.com.senai.helpdesk.dto.TecnicoRequestDTO;
import br.com.senai.helpdesk.dto.TecnicoResponseDTO;
import br.com.senai.helpdesk.entity.Area;
import br.com.senai.helpdesk.service.TecnicoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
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
 *  TecnicoController - /tecnicos   (na base: ItemController)
 * ============================================================================
 *   POST /tecnicos               -> 201 + Location
 *   GET  /tecnicos[?area=]       -> 200
 *   GET  /tecnicos/{id}          -> 200 / 404
 *   PUT  /tecnicos/{id}          -> 200 / 404 / 409 / 422
 * ============================================================================
 */
@RestController
@RequestMapping("/tecnicos")
public class TecnicoController {

    private final TecnicoService tecnicoService;

    public TecnicoController(TecnicoService tecnicoService) {
        this.tecnicoService = tecnicoService;
    }

    @PostMapping
    public ResponseEntity<TecnicoResponseDTO> cadastrar(@Valid @RequestBody TecnicoRequestDTO dto) {
        TecnicoResponseDTO criado = tecnicoService.cadastrar(dto);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(criado.id()).toUri();
        return ResponseEntity.created(location).body(criado);
    }

    @GetMapping
    public ResponseEntity<List<TecnicoResponseDTO>> listar(@RequestParam(required = false) Area area) {
        return ResponseEntity.ok(tecnicoService.listar(area));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TecnicoResponseDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(tecnicoService.buscarPorId(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TecnicoResponseDTO> atualizar(@PathVariable Long id,
                                                        @Valid @RequestBody TecnicoRequestDTO dto) {
        return ResponseEntity.ok(tecnicoService.atualizar(id, dto));
    }
}
