package br.com.mecaniQA.api.Mappers;

import br.com.mecaniQA.api.Dto.ItemPedidoDTO;
import br.com.mecaniQA.api.model.ItemPedido;
import br.com.mecaniQA.api.model.Pecas;
import br.com.mecaniQA.api.model.PedidoPecas;
import org.springframework.stereotype.Component;

@Component
public class ItemPedidoMapper {

    public ItemPedidoDTO toDTO(ItemPedido itemPedido) {
        if (itemPedido == null) {
            return null;
        }

        ItemPedidoDTO dto = new ItemPedidoDTO();
        dto.setIdItem(itemPedido.getIdItem());
        dto.setNumeroPedido(itemPedido.getPedidoPecas() != null ? itemPedido.getPedidoPecas().getNumeroPedido() : 0);
        dto.setIdPeca(itemPedido.getPeca() != null ? itemPedido.getPeca().getCodigoUnico() : 0);
        dto.setQuantidade(itemPedido.getQuantidade());
        dto.setPrecoUnitario(itemPedido.getPrecoUnitario());
        dto.setSubtotal(itemPedido.getSubtotal());
        dto.setObservacoes(itemPedido.getObservacoes());
        dto.setDataCriacao(itemPedido.getDataCriacao());

        return dto;
    }

    /** Pedido e Peça já vêm resolvidos pelo Service (o Mapper não acessa repositórios). */
    public ItemPedido toEntity(ItemPedidoDTO dto, PedidoPecas pedidoPecas, Pecas peca) {
        if (dto == null) {
            return null;
        }

        ItemPedido itemPedido = new ItemPedido(pedidoPecas, peca, dto.getQuantidade(), dto.getPrecoUnitario());
        itemPedido.setObservacoes(dto.getObservacoes());

        return itemPedido;
    }
}
