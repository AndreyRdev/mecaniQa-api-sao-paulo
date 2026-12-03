package br.com.mecaniQA.api.service;

import br.com.mecaniQA.api.Dto.ServicosDTO;
import br.com.mecaniQA.api.Mappers.ServicosMapper;
import br.com.mecaniQA.api.Repository.ServicosRepository;
import br.com.mecaniQA.api.exception.InvalidRequestException;
import br.com.mecaniQA.api.exception.ResourceNotFoundException;
import br.com.mecaniQA.api.model.Servicos;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class ServicosService {

    private final ServicosRepository servicosRepository;
    private final ServicosMapper servicosMapper;

    public ServicosService(ServicosRepository servicosRepository, ServicosMapper servicosMapper) {
        this.servicosRepository = servicosRepository;
        this.servicosMapper = servicosMapper;
    }

    @Transactional
    public ServicosDTO cadastrar(ServicosDTO dto) {
        if (dto.getNomeServico() == null || dto.getNomeServico().isBlank()) {
            throw new InvalidRequestException("Nome do serviço não pode ser vazio");
        }
        if (dto.getCustoTabelado() < 0 || dto.getTempoEstimadoMinutos() < 0) {
            throw new InvalidRequestException("Custo e tempo estimado não podem ser negativos");
        }

        Servicos servico = servicosRepository.save(servicosMapper.toEntity(dto));
        return servicosMapper.toDTO(servico);
    }

    public List<ServicosDTO> listar() {
        return servicosRepository.findAll().stream().map(servicosMapper::toDTO).toList();
    }

    public ServicosDTO buscar(Long id) {
        return servicosMapper.toDTO(obter(id));
    }

    @Transactional
    public ServicosDTO atualizar(Long id, ServicosDTO dto) {
        if (dto.getCustoTabelado() < 0 || dto.getTempoEstimadoMinutos() < 0) {
            throw new InvalidRequestException("Custo e tempo estimado não podem ser negativos");
        }

        Servicos servico = obter(id);
        if (dto.getNomeServico() != null && !dto.getNomeServico().isBlank()) {
            servico.setNomeServico(dto.getNomeServico());
        }
        servico.setCustoTabelado(dto.getCustoTabelado());
        servico.setTempoEstimadoMinutos(dto.getTempoEstimadoMinutos());
        servico.setDataAtualizacao(LocalDateTime.now());

        return servicosMapper.toDTO(servicosRepository.save(servico));
    }

    @Transactional
    public void deletar(Long id) {
        Servicos servico = obter(id);
        servicosRepository.delete(servico);
        servicosRepository.flush(); // serviço vinculado a uma OS vira 409 pelo handler global
    }

    private Servicos obter(Long id) {
        return servicosRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Serviço", id));
    }
}
