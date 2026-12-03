package br.com.mecaniQA.api.service;

import br.com.mecaniQA.api.Dto.PecasDTO;
import br.com.mecaniQA.api.Mappers.PecasMapper;
import br.com.mecaniQA.api.Repository.PecasRepository;
import br.com.mecaniQA.api.exception.InvalidRequestException;
import br.com.mecaniQA.api.exception.ResourceNotFoundException;
import br.com.mecaniQA.api.model.Pecas;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class PecasService {

    private final PecasRepository pecasRepository;
    private final PecasMapper pecasMapper;

    public PecasService(PecasRepository pecasRepository, PecasMapper pecasMapper) {
        this.pecasRepository = pecasRepository;
        this.pecasMapper = pecasMapper;
    }

    @Transactional
    public PecasDTO cadastrar(PecasDTO dto) {
        if (dto.getNome() == null || dto.getNome().isBlank()) {
            throw new InvalidRequestException("Nome da peça não pode ser vazio");
        }
        if (dto.getPrecoCusto() < 0 || dto.getPrecoVenda() < 0) {
            throw new InvalidRequestException("Preços não podem ser negativos");
        }

        Pecas peca = pecasRepository.save(pecasMapper.toEntity(dto));
        return pecasMapper.toDTO(peca);
    }

    public List<PecasDTO> listar() {
        return pecasRepository.findAll().stream().map(pecasMapper::toDTO).toList();
    }

    public PecasDTO buscar(Long id) {
        return pecasMapper.toDTO(obter(id));
    }

    /** Mantém a regra da OAT 2: só preços e estoque são alteráveis. */
    @Transactional
    public PecasDTO atualizar(Long id, PecasDTO dto) {
        if (dto.getPrecoCusto() < 0 || dto.getPrecoVenda() < 0) {
            throw new InvalidRequestException("Preços não podem ser negativos");
        }

        Pecas peca = obter(id);
        peca.setDataAtualizacao(LocalDateTime.now());
        peca.setPrecoCusto(dto.getPrecoCusto());
        peca.setPrecoVenda(dto.getPrecoVenda());
        peca.setQuantidadeEstoque(dto.getQuantidadeEstoque());

        return pecasMapper.toDTO(pecasRepository.save(peca));
    }

    @Transactional
    public void deletar(Long id) {
        Pecas peca = obter(id);
        pecasRepository.delete(peca);
        pecasRepository.flush(); // peça já usada em item de pedido vira 409 pelo handler global
    }

    private Pecas obter(Long id) {
        return pecasRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Peça", id));
    }
}
