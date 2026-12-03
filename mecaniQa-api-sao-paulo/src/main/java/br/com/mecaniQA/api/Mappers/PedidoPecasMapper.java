package br.com.mecaniQA.api.Mappers;

import br.com.mecaniQA.api.Dto.PedidoPecasDTO;
import br.com.mecaniQA.api.model.ItemPedido;
import br.com.mecaniQA.api.model.OrdemServico;
import br.com.mecaniQA.api.model.PedidoPecas;
import org.springframework.stereotype.Component;

@Component
public class PedidoPecasMapper {

    public PedidoPecasDTO toDTO(PedidoPecas pedidoPecas) {
        if (pedidoPecas == null) {
            return null;
        }

        PedidoPecasDTO dto = new PedidoPecasDTO();
        dto.setNumeroPedido(pedidoPecas.getNumeroPedido());
        dto.setNumeroOrdemServico(pedidoPecas.getOrdemServico() != null ? pedidoPecas.getOrdemServico().getNumeroOS() : 0);
        // Coleção LAZY: este método deve ser chamado dentro de uma transação (camada Service)
        dto.setIdsItens(pedidoPecas.getItens().stream().map(ItemPedido::getIdItem).toList());
        dto.setStatus(pedidoPecas.getStatus());
        dto.setFornecedor(pedidoPecas.getFornecedor());
        dto.setValorTotal(pedidoPecas.getValorTotal());
        dto.setValorPago(pedidoPecas.getValorPago());
        dto.setObservacoes(pedidoPecas.getObservacoes());
        dto.setDataCriacao(pedidoPecas.getDataCriacao());
        dto.setDataAtualizacao(pedidoPecas.getDataAtualizacao());
        dto.setDataEntrega(pedidoPecas.getDataEntrega());

        return dto;
    }

    /** A Ordem de Serviço já vem resolvida pelo Service (o Mapper não acessa repositórios). */
    public PedidoPecas toEntity(PedidoPecasDTO dto, OrdemServico ordemServico) {
        if (dto == null) {
            return null;
        }

        PedidoPecas pedidoPecas = new PedidoPecas(ordemServico, dto.getStatus());
        pedidoPecas.setFornecedor(dto.getFornecedor());
        pedidoPecas.setObservacoes(dto.getObservacoes());

        return pedidoPecas;
    }
}
