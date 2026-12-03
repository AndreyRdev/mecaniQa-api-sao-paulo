package br.com.mecaniQA.api.controller;

import br.com.mecaniQA.api.Dto.ServicosDTO;
import br.com.mecaniQA.api.service.ServicosService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/servicos")
public class ServicosController {

    private final ServicosService servicosService;

    public ServicosController(ServicosService servicosService) {
        this.servicosService = servicosService;
    }

    @GetMapping
    public ResponseEntity<List<ServicosDTO>> listarServicos() {
        return ResponseEntity.ok(servicosService.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ServicosDTO> buscarServico(@PathVariable Long id) {
        return ResponseEntity.ok(servicosService.buscar(id));
    }

    // "/cadastar" é o caminho (com typo) que existia na OAT 2; mantido por compatibilidade
    @PostMapping({"/cadastar", "/cadastrar"})
    public ResponseEntity<ServicosDTO> cadastrarServico(@RequestBody ServicosDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicosService.cadastrar(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ServicosDTO> atualizarServico(@PathVariable Long id, @RequestBody ServicosDTO dto) {
        return ResponseEntity.ok(servicosService.atualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletarServico(@PathVariable Long id) {
        servicosService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
