package br.com.mecaniQA.api.service;

import br.com.mecaniQA.api.Dto.VeiculoDTO;
import br.com.mecaniQA.api.Mappers.VeiculoMapper;
import br.com.mecaniQA.api.Repository.ClienteRepository;
import br.com.mecaniQA.api.Repository.VeiculoRepository;
import br.com.mecaniQA.api.exception.BusinessRuleException;
import br.com.mecaniQA.api.exception.InvalidRequestException;
import br.com.mecaniQA.api.exception.ResourceNotFoundException;
import br.com.mecaniQA.api.model.Cliente;
import br.com.mecaniQA.api.model.Veiculo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class VeiculoService {

    private final VeiculoRepository veiculoRepository;
    private final ClienteRepository clienteRepository;
    private final VeiculoMapper veiculoMapper;

    public VeiculoService(VeiculoRepository veiculoRepository,
                          ClienteRepository clienteRepository,
                          VeiculoMapper veiculoMapper) {
        this.veiculoRepository = veiculoRepository;
        this.clienteRepository = clienteRepository;
        this.veiculoMapper = veiculoMapper;
    }

    @Transactional
    public VeiculoDTO criar(VeiculoDTO dto) {
        if (dto.getIdCliente() == 0) {
            throw new InvalidRequestException("idCliente é obrigatório");
        }

        Cliente cliente = clienteRepository.findById(dto.getIdCliente())
                .orElseThrow(() -> new ResourceNotFoundException("Cliente", dto.getIdCliente()));

        Veiculo veiculo = veiculoMapper.toEntity(dto, cliente); // validações do domínio -> 400

        if (veiculoRepository.existsByPlaca(veiculo.getPlaca())) {
            throw new BusinessRuleException("Já existe um veículo cadastrado com a placa informada");
        }

        return veiculoMapper.toDTO(veiculoRepository.save(veiculo));
    }

    public List<VeiculoDTO> listar() {
        return veiculoRepository.findAll().stream().map(veiculoMapper::toDTO).toList();
    }

    public List<VeiculoDTO> listarPorCliente(Long idCliente) {
        if (!clienteRepository.existsById(idCliente)) {
            throw new ResourceNotFoundException("Cliente", idCliente);
        }
        return veiculoRepository.findByCliente_IdCliente(idCliente).stream().map(veiculoMapper::toDTO).toList();
    }

    public VeiculoDTO buscar(Long id) {
        return veiculoMapper.toDTO(obter(id));
    }

    @Transactional
    public VeiculoDTO atualizar(Long id, VeiculoDTO dto) {
        if (dto.getPlaca() == null || dto.getPlaca().isBlank()) {
            throw new InvalidRequestException("Placa não pode ser vazia");
        }
        if (dto.getMarcaModelo() == null || dto.getMarcaModelo().isBlank()) {
            throw new InvalidRequestException("Marca/Modelo não pode ser vazio");
        }

        Veiculo veiculo = obter(id);

        if (!dto.getPlaca().equals(veiculo.getPlaca()) && veiculoRepository.existsByPlaca(dto.getPlaca())) {
            throw new BusinessRuleException("Já existe um veículo cadastrado com a placa informada");
        }

        veiculo.setPlaca(dto.getPlaca());
        veiculo.setMarcaModelo(dto.getMarcaModelo());
        veiculo.setAno(dto.getAno());
        veiculo.setCor(dto.getCor());
        veiculo.setNumeroMotor(dto.getNumeroMotor());
        veiculo.setNumeroChassi(dto.getNumeroChassi());
        veiculo.setQuilometragem(dto.getQuilometragem());
        veiculo.setObservacoes(dto.getObservacoes());

        return veiculoMapper.toDTO(veiculoRepository.save(veiculo));
    }

    @Transactional
    public void deletar(Long id) {
        Veiculo veiculo = obter(id);
        veiculoRepository.delete(veiculo);
        veiculoRepository.flush();
    }

    private Veiculo obter(Long id) {
        return veiculoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Veículo", id));
    }
}
