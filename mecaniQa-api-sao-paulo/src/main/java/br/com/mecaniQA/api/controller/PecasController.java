package br.com.mecaniQA.api.controller;

import br.com.mecaniQA.api.Dto.PecasDTO;
import br.com.mecaniQA.api.service.PecasService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pecas")
public class PecasController {

    private final PecasService pecasService;

    public PecasController(PecasService pecasService) {
        this.pecasService = pecasService;
    }

    @GetMapping
    public ResponseEntity<List<PecasDTO>> listarTodas() {
        return ResponseEntity.ok(pecasService.listar());
    }

    @PostMapping("/cadastrar")
    public ResponseEntity<PecasDTO> cadastrarPeca(@RequestBody PecasDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pecasService.cadastrar(dto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PecasDTO> buscarPorCodigo(@PathVariable Long id) {
        return ResponseEntity.ok(pecasService.buscar(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PecasDTO> alterarPeca(@PathVariable Long id, @RequestBody PecasDTO dto) {
        return ResponseEntity.ok(pecasService.atualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletarPeca(@PathVariable Long id) {
        pecasService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
