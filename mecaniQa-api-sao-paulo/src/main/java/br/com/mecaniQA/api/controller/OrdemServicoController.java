package br.com.mecaniQA.api.controller;

import br.com.mecaniQA.api.Dto.OrdemServicoDTO;
import br.com.mecaniQA.api.Dto.StatusChangeDTO;
import br.com.mecaniQA.api.Enums.StatusOrdemServico;
import br.com.mecaniQA.api.service.OrdemServicoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ordensServico")
public class OrdemServicoController {

    private final OrdemServicoService ordemServicoService;

    public OrdemServicoController(OrdemServicoService ordemServicoService) {
        this.ordemServicoService = ordemServicoService;
    }

    @PostMapping
    public ResponseEntity<OrdemServicoDTO> criarOrdenServico(@RequestBody OrdemServicoDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ordemServicoService.criar(dto));
    }

    @PutMapping("/{numeroOS}/status")
    public ResponseEntity<OrdemServicoDTO> atualizarStatusOrdenServico(
            @PathVariable Long numeroOS,
            @RequestBody StatusChangeDTO statusChangeDTO) {
        return ResponseEntity.ok(ordemServicoService.atualizarStatus(numeroOS, statusChangeDTO));
    }

    @GetMapping
    public ResponseEntity<List<OrdemServicoDTO>> listarOrdensServico() {
        return ResponseEntity.ok(ordemServicoService.listar());
    }

    @GetMapping("/{numeroOS}")
    public ResponseEntity<OrdemServicoDTO> buscarOrdenServico(@PathVariable Long numeroOS) {
        return ResponseEntity.ok(ordemServicoService.buscar(numeroOS));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<OrdemServicoDTO>> listarPorStatus(@PathVariable StatusOrdemServico status) {
        return ResponseEntity.ok(ordemServicoService.listarPorStatus(status));
    }

    @DeleteMapping("/{numeroOS}")
    public ResponseEntity<Void> deletarOrdenServico(@PathVariable Long numeroOS) {
        ordemServicoService.deletar(numeroOS);
        return ResponseEntity.noContent().build();
    }
}
