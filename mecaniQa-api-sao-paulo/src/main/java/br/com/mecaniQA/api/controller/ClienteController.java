package br.com.mecaniQA.api.controller;

import br.com.mecaniQA.api.Dto.ClienteDTO;
import br.com.mecaniQA.api.service.ClienteService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/clientes")
public class ClienteController {

    private final ClienteService clienteService;

    public ClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    @PostMapping
    public ResponseEntity<ClienteDTO> criarCliente(@RequestBody ClienteDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(clienteService.criar(dto));
    }

    @GetMapping
    public ResponseEntity<List<ClienteDTO>> listarClientes() {
        return ResponseEntity.ok(clienteService.listar());
    }

    @GetMapping("/{idCliente}")
    public ResponseEntity<ClienteDTO> buscarCliente(@PathVariable Long idCliente) {
        return ResponseEntity.ok(clienteService.buscar(idCliente));
    }

    @PutMapping("/{idCliente}")
    public ResponseEntity<ClienteDTO> atualizarCliente(@PathVariable Long idCliente, @RequestBody ClienteDTO dto) {
        return ResponseEntity.ok(clienteService.atualizar(idCliente, dto));
    }

    @DeleteMapping("/{idCliente}")
    public ResponseEntity<Void> deletarCliente(@PathVariable Long idCliente) {
        clienteService.deletar(idCliente);
        return ResponseEntity.noContent().build();
    }
}
