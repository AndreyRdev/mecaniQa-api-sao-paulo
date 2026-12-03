package br.com.mecaniQA.api.controller;

import br.com.mecaniQA.api.Dto.VeiculoDTO;
import br.com.mecaniQA.api.service.VeiculoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/veiculos")
public class VeiculoController {

    private final VeiculoService veiculoService;

    public VeiculoController(VeiculoService veiculoService) {
        this.veiculoService = veiculoService;
    }

    @PostMapping
    public ResponseEntity<VeiculoDTO> criarVeiculo(@RequestBody VeiculoDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(veiculoService.criar(dto));
    }

    // GET /api/veiculos            -> todos
    // GET /api/veiculos?idCliente=1 -> só os do cliente
    @GetMapping
    public ResponseEntity<List<VeiculoDTO>> listarVeiculos(@RequestParam(required = false) Long idCliente) {
        List<VeiculoDTO> veiculos = idCliente != null
                ? veiculoService.listarPorCliente(idCliente)
                : veiculoService.listar();
        return ResponseEntity.ok(veiculos);
    }

    @GetMapping("/{idVeiculo}")
    public ResponseEntity<VeiculoDTO> buscarVeiculo(@PathVariable Long idVeiculo) {
        return ResponseEntity.ok(veiculoService.buscar(idVeiculo));
    }

    @PutMapping("/{idVeiculo}")
    public ResponseEntity<VeiculoDTO> atualizarVeiculo(@PathVariable Long idVeiculo, @RequestBody VeiculoDTO dto) {
        return ResponseEntity.ok(veiculoService.atualizar(idVeiculo, dto));
    }

    @DeleteMapping("/{idVeiculo}")
    public ResponseEntity<Void> deletarVeiculo(@PathVariable Long idVeiculo) {
        veiculoService.deletar(idVeiculo);
        return ResponseEntity.noContent().build();
    }
}
