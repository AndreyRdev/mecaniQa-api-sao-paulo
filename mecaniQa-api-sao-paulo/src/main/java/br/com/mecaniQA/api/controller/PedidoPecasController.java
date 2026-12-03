package br.com.mecaniQA.api.controller;

import br.com.mecaniQA.api.Dto.ItemPedidoDTO;
import br.com.mecaniQA.api.Dto.PedidoPecasDTO;
import br.com.mecaniQA.api.Dto.StatusPedidoChangeDTO;
import br.com.mecaniQA.api.service.PedidoPecasService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pedidoPecas")
public class PedidoPecasController {

    private final PedidoPecasService pedidoPecasService;

    public PedidoPecasController(PedidoPecasService pedidoPecasService) {
        this.pedidoPecasService = pedidoPecasService;
    }

    @PostMapping
    public ResponseEntity<PedidoPecasDTO> criarPedidoPecas(@RequestBody PedidoPecasDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pedidoPecasService.criar(dto));
    }

    @PostMapping("/{numeroPedido}/itens")
    public ResponseEntity<ItemPedidoDTO> adicionarPecasAoPedido(
            @PathVariable Long numeroPedido,
            @RequestBody ItemPedidoDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pedidoPecasService.adicionarItem(numeroPedido, dto));
    }

    @PutMapping("/{numeroPedido}/status")
    public ResponseEntity<PedidoPecasDTO> atualizarStatusPedido(
            @PathVariable Long numeroPedido,
            @RequestBody StatusPedidoChangeDTO statusChangeDTO) {
        return ResponseEntity.ok(pedidoPecasService.atualizarStatus(numeroPedido, statusChangeDTO));
    }

    @GetMapping
    public ResponseEntity<List<PedidoPecasDTO>> listarPedidos() {
        return ResponseEntity.ok(pedidoPecasService.listar());
    }

    @GetMapping("/{numeroPedido}")
    public ResponseEntity<PedidoPecasDTO> buscarPedido(@PathVariable Long numeroPedido) {
        return ResponseEntity.ok(pedidoPecasService.buscar(numeroPedido));
    }

    @DeleteMapping("/{numeroPedido}")
    public ResponseEntity<Void> deletarPedido(@PathVariable Long numeroPedido) {
        pedidoPecasService.deletar(numeroPedido);
        return ResponseEntity.noContent().build();
    }
}
