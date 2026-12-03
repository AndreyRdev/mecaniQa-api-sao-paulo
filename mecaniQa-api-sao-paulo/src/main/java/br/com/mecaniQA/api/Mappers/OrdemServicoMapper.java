package br.com.mecaniQA.api.Mappers;

import br.com.mecaniQA.api.Dto.OrdemServicoDTO;
import br.com.mecaniQA.api.model.Cliente;
import br.com.mecaniQA.api.model.OrdemServico;
import br.com.mecaniQA.api.model.PedidoPecas;
import br.com.mecaniQA.api.model.Servicos;
import br.com.mecaniQA.api.model.Veiculo;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class OrdemServicoMapper {

    public OrdemServicoDTO toDTO(OrdemServico ordemServico) {
        if (ordemServico == null) {
            return null;
        }

        OrdemServicoDTO dto = new OrdemServicoDTO();
        dto.setNumeroOS(ordemServico.getNumeroOS());
        dto.setIdCliente(ordemServico.getCliente() != null ? ordemServico.getCliente().getIdCliente() : 0);
        dto.setIdVeiculo(ordemServico.getVeiculo() != null ? ordemServico.getVeiculo().getIdVeiculo() : 0);
        // Coleções LAZY: este método deve ser chamado dentro de uma transação (camada Service)
        dto.setIdsServicos(ordemServico.getServicos().stream().map(Servicos::getCodUnico).toList());
        dto.setIdsPedidosPecas(ordemServico.getPedidosPecas().stream().map(PedidoPecas::getNumeroPedido).toList());
        dto.setStatus(ordemServico.getStatus());
        dto.setDescricaoProblema(ordemServico.getDescricaoProblema());
        dto.setObservacoes(ordemServico.getObservacoes());
        dto.setValorTotal(ordemServico.getValorTotal());
        dto.setDataCriacao(ordemServico.getDataCriacao());
        dto.setDataAtualizacao(ordemServico.getDataAtualizacao());
        dto.setDataFinalizacao(ordemServico.getDataFinalizacao());

        return dto;
    }

    /** Cliente, Veículo e Serviços já vêm resolvidos pelo Service (o Mapper não acessa repositórios). */
    public OrdemServico toEntity(OrdemServicoDTO dto, Cliente cliente, Veiculo veiculo, List<Servicos> servicos) {
        if (dto == null) {
            return null;
        }

        return OrdemServico.builder()
                .comCliente(cliente)
                .comVeiculo(veiculo)
                .comDescricaoProblema(dto.getDescricaoProblema())
                .comStatus(dto.getStatus())
                .comObservacoes(dto.getObservacoes())
                .comValorTotal(dto.getValorTotal())
                .adicionarServicos(servicos)
                .build();
    }
}
