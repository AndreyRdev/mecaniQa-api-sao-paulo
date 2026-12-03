package br.com.mecaniQA.api.service;

import br.com.mecaniQA.api.Dto.ClienteDTO;
import br.com.mecaniQA.api.Mappers.ClienteMapper;
import br.com.mecaniQA.api.Repository.ClienteRepository;
import br.com.mecaniQA.api.exception.BusinessRuleException;
import br.com.mecaniQA.api.exception.InvalidRequestException;
import br.com.mecaniQA.api.exception.ResourceNotFoundException;
import br.com.mecaniQA.api.model.Cliente;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final ClienteMapper clienteMapper;

    public ClienteService(ClienteRepository clienteRepository, ClienteMapper clienteMapper) {
        this.clienteRepository = clienteRepository;
        this.clienteMapper = clienteMapper;
    }

    @Transactional
    public ClienteDTO criar(ClienteDTO dto) {
        Cliente cliente = clienteMapper.toEntity(dto); // validações do domínio -> IllegalArgumentException (400)

        if (clienteRepository.existsByCpfCnpj(cliente.getCpfCnpj())) {
            throw new BusinessRuleException("Já existe um cliente cadastrado com o CPF/CNPJ informado");
        }

        return clienteMapper.toDTO(clienteRepository.save(cliente));
    }

    public List<ClienteDTO> listar() {
        return clienteRepository.findAll().stream().map(clienteMapper::toDTO).toList();
    }

    public ClienteDTO buscar(Long id) {
        return clienteMapper.toDTO(obter(id));
    }

    @Transactional
    public ClienteDTO atualizar(Long id, ClienteDTO dto) {
        if (dto.getNome() == null || dto.getNome().isBlank()) {
            throw new InvalidRequestException("Nome do cliente não pode ser vazio");
        }
        if (dto.getCpfCnpj() == null || dto.getCpfCnpj().isBlank()) {
            throw new InvalidRequestException("CPF/CNPJ não pode ser vazio");
        }

        Cliente cliente = obter(id);

        if (!dto.getCpfCnpj().equals(cliente.getCpfCnpj()) && clienteRepository.existsByCpfCnpj(dto.getCpfCnpj())) {
            throw new BusinessRuleException("Já existe um cliente cadastrado com o CPF/CNPJ informado");
        }

        cliente.setNome(dto.getNome());
        cliente.setCpfCnpj(dto.getCpfCnpj());
        cliente.setEmail(dto.getEmail());
        cliente.setTelefone(dto.getTelefone());
        cliente.setEndereco(dto.getEndereco());
        cliente.setCidade(dto.getCidade());
        cliente.setEstado(dto.getEstado());
        cliente.setCep(dto.getCep());

        return clienteMapper.toDTO(clienteRepository.save(cliente));
    }

    @Transactional
    public void deletar(Long id) {
        Cliente cliente = obter(id);
        clienteRepository.delete(cliente);
        // flush força a checagem de FK aqui (cliente com veículos/OS vira 409 pelo handler global)
        clienteRepository.flush();
    }

    private Cliente obter(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente", id));
    }
}
