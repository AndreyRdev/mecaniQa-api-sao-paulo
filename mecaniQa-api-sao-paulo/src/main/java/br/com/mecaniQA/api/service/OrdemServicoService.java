package br.com.mecaniQA.api.service;

import br.com.mecaniQA.api.Dto.OrdemServicoDTO;
import br.com.mecaniQA.api.Dto.StatusChangeDTO;
import br.com.mecaniQA.api.Enums.StatusOrdemServico;
import br.com.mecaniQA.api.Mappers.OrdemServicoMapper;
import br.com.mecaniQA.api.Repository.ClienteRepository;
import br.com.mecaniQA.api.Repository.OrdemServicoRepository;
import br.com.mecaniQA.api.Repository.ServicosRepository;
import br.com.mecaniQA.api.Repository.VeiculoRepository;
import br.com.mecaniQA.api.exception.InvalidRequestException;
import br.com.mecaniQA.api.exception.ResourceNotFoundException;
import br.com.mecaniQA.api.model.Cliente;
import br.com.mecaniQA.api.model.OrdemServico;
import br.com.mecaniQA.api.model.Servicos;
import br.com.mecaniQA.api.model.Veiculo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class OrdemServicoService {

    private final OrdemServicoRepository ordemServicoRepository;
    private final ClienteRepository clienteRepository;
    private final VeiculoRepository veiculoRepository;
    private final ServicosRepository servicosRepository;
    private final OrdemServicoMapper ordemServicoMapper;

    public OrdemServicoService(OrdemServicoRepository ordemServicoRepository,
                               ClienteRepository clienteRepository,
                               VeiculoRepository veiculoRepository,
                               ServicosRepository servicosRepository,
                               OrdemServicoMapper ordemServicoMapper) {
        this.ordemServicoRepository = ordemServicoRepository;
        this.clienteRepository = clienteRepository;
        this.veiculoRepository = veiculoRepository;
        this.servicosRepository = servicosRepository;
        this.ordemServicoMapper = ordemServicoMapper;
    }

    @Transactional
    public OrdemServicoDTO criar(OrdemServicoDTO dto) {
        if (dto.getIdCliente() == 0 || dto.getIdVeiculo() == 0) {
            throw new InvalidRequestException("idCliente e idVeiculo são obrigatórios");
        }
        if (dto.getDescricaoProblema() == null || dto.getDescricaoProblema().trim().isEmpty()) {
            throw new InvalidRequestException("Descrição do problema não pode ser vazia");
        }
        if (dto.getStatus() == null) {
            dto.setStatus(StatusOrdemServico.ABERTO);
        }

        Cliente cliente = clienteRepository.findById(dto.getIdCliente())
                .orElseThrow(() -> new ResourceNotFoundException("Cliente", dto.getIdCliente()));
        Veiculo veiculo = veiculoRepository.findById(dto.getIdVeiculo())
                .orElseThrow(() -> new ResourceNotFoundException("Veículo", dto.getIdVeiculo()));
        List<Servicos> servicos = resolverServicos(dto.getIdsServicos());

        OrdemServico ordemServico = ordemServicoMapper.toEntity(dto, cliente, veiculo, servicos);

        return ordemServicoMapper.toDTO(ordemServicoRepository.save(ordemServico));
    }

    @Transactional
    public OrdemServicoDTO atualizarStatus(Long numeroOS, StatusChangeDTO statusChangeDTO) {
        if (statusChangeDTO.getNovoStatus() == null) {
            throw new InvalidRequestException("novoStatus é obrigatório");
        }

        OrdemServico ordemServico = obter(numeroOS);
        ordemServico.setStatus(statusChangeDTO.getNovoStatus());
        if (statusChangeDTO.getNovoStatus() == StatusOrdemServico.EXECUTADO) {
            ordemServico.finalizar();
        }

        return ordemServicoMapper.toDTO(ordemServicoRepository.save(ordemServico));
    }

    public List<OrdemServicoDTO> listar() {
        return ordemServicoRepository.findAll().stream().map(ordemServicoMapper::toDTO).toList();
    }

    public OrdemServicoDTO buscar(Long numeroOS) {
        return ordemServicoMapper.toDTO(obter(numeroOS));
    }

    public List<OrdemServicoDTO> listarPorStatus(StatusOrdemServico status) {
        return ordemServicoRepository.findByStatus(status).stream().map(ordemServicoMapper::toDTO).toList();
    }

    @Transactional
    public void deletar(Long numeroOS) {
        OrdemServico ordemServico = obter(numeroOS);
        ordemServicoRepository.delete(ordemServico); // cascade remove: pedidos de peças e seus itens
        ordemServicoRepository.flush();
    }

    private OrdemServico obter(Long numeroOS) {
        return ordemServicoRepository.findById(numeroOS)
                .orElseThrow(() -> new ResourceNotFoundException("Ordem de Serviço", numeroOS));
    }

    private List<Servicos> resolverServicos(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }

        List<Long> distintos = ids.stream().distinct().toList();
        List<Servicos> encontrados = servicosRepository.findAllById(distintos);

        if (encontrados.size() != distintos.size()) {
            Set<Long> achados = encontrados.stream().map(Servicos::getCodUnico).collect(Collectors.toSet());
            List<Long> faltando = distintos.stream().filter(id -> !achados.contains(id)).toList();
            throw new ResourceNotFoundException("Serviço(s) não encontrado(s) com id(s) " + faltando);
        }
        return encontrados;
    }
}
