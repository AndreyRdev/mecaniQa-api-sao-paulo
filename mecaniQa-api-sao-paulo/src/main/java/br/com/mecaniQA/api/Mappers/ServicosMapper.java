package br.com.mecaniQA.api.Mappers;

import br.com.mecaniQA.api.Dto.ServicosDTO;
import br.com.mecaniQA.api.model.Servicos;
import org.springframework.stereotype.Component;

@Component
public class ServicosMapper {

    public ServicosDTO toDTO(Servicos servico) {
        if (servico == null) {
            return null;
        }

        ServicosDTO dto = new ServicosDTO();
        dto.setCodUnico(servico.getCodUnico());
        dto.setNomeServico(servico.getNomeServico());
        dto.setCustoTabelado(servico.getCustoTabelado());
        dto.setTempoEstimadoMinutos(servico.getTempoEstimadoMinutos());
        dto.setDataCadastro(servico.getDataCriacao());
        dto.setDataAtualizacao(servico.getDataAtualizacao());

        return dto;
    }

    public Servicos toEntity(ServicosDTO dto) {
        if (dto == null) {
            return null;
        }

        return new Servicos(
                dto.getNomeServico(),
                dto.getTempoEstimadoMinutos(),
                dto.getCustoTabelado()
        );
    }
}
