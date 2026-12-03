package br.com.mecaniQA.api.service;

import br.com.mecaniQA.api.Dto.ItemPedidoDTO;
import br.com.mecaniQA.api.Dto.PedidoPecasDTO;
import br.com.mecaniQA.api.Dto.StatusPedidoChangeDTO;
import br.com.mecaniQA.api.Enums.StatusPedidoPecas;
import br.com.mecaniQA.api.Mappers.ItemPedidoMapper;
import br.com.mecaniQA.api.Mappers.PedidoPecasMapper;
import br.com.mecaniQA.api.Repository.ItemPedidoRepository;
import br.com.mecaniQA.api.Repository.OrdemServicoRepository;
import br.com.mecaniQA.api.Repository.PecasRepository;
import br.com.mecaniQA.api.Repository.PedidoPecasRepository;
import br.com.mecaniQA.api.exception.BusinessRuleException;
import br.com.mecaniQA.api.exception.InvalidRequestException;
import br.com.mecaniQA.api.exception.ResourceNotFoundException;
import br.com.mecaniQA.api.model.ItemPedido;
import br.com.mecaniQA.api.model.OrdemServico;
import br.com.mecaniQA.api.model.Pecas;
import br.com.mecaniQA.api.model.PedidoPecas;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class PedidoPecasService {

    private final PedidoPecasRepository pedidoPecasRepository;
    private final ItemPedidoRepository itemPedidoRepository;
    private final OrdemServicoRepository ordemServicoRepository;
    private final PecasRepository pecasRepository;
    private final PedidoPecasMapper pedidoPecasMapper;
    private final ItemPedidoMapper itemPedidoMapper;

    public PedidoPecasService(PedidoPecasRepository pedidoPecasRepository,
                              ItemPedidoRepository itemPedidoRepository,
                              OrdemServicoRepository ordemServicoRepository,
                              PecasRepository pecasRepository,
                              PedidoPecasMapper pedidoPecasMapper,
                              ItemPedidoMapper itemPedidoMapper) {
        this.pedidoPecasRepository = pedidoPecasRepository;
        this.itemPedidoRepository = itemPedidoRepository;
        this.ordemServicoRepository = ordemServicoRepository;
        this.pecasRepository = pecasRepository;
        this.pedidoPecasMapper = pedidoPecasMapper;
        this.itemPedidoMapper = itemPedidoMapper;
    }

    @Transactional
    public PedidoPecasDTO criar(PedidoPecasDTO dto) {
        if (dto.getNumeroOrdemServico() == 0) {
            throw new InvalidRequestException("numeroOrdemServico é obrigatório");
        }
        if (dto.getStatus() == null) {
            dto.setStatus(StatusPedidoPecas.ORCANDO);
        }

        OrdemServico ordemServico = ordemServicoRepository.findById(dto.getNumeroOrdemServico())
                .orElseThrow(() -> new ResourceNotFoundException("Ordem de Serviço", dto.getNumeroOrdemServico()));

        PedidoPecas pedido = pedidoPecasMapper.toEntity(dto, ordemServico);

        return pedidoPecasMapper.toDTO(pedidoPecasRepository.save(pedido));
    }

    @Transactional
    public ItemPedidoDTO adicionarItem(Long numeroPedido, ItemPedidoDTO dto) {
        if (dto.getIdPeca() == 0 || dto.getQuantidade() <= 0 || dto.getPrecoUnitario() < 0) {
            throw new InvalidRequestException(
                    "idPeca é obrigatório, quantidade deve ser maior que zero e precoUnitario não pode ser negativo");
        }

        PedidoPecas pedido = obter(numeroPedido);
        Pecas peca = pecasRepository.findById(dto.getIdPeca())
                .orElseThrow(() -> new ResourceNotFoundException("Peça", dto.getIdPeca()));

        if (pedido.getStatus() != StatusPedidoPecas.ORCANDO
                && pedido.getStatus() != StatusPedidoPecas.PENDENTE_PAGAMENTO) {
            throw new BusinessRuleException(
                    "Não é possível adicionar itens a um pedido com status " + pedido.getStatus());
        }

        // O pedido vem da URL (numeroPedido), não do corpo da requisição
        ItemPedido item = itemPedidoMapper.toEntity(dto, pedido, peca);
        ItemPedido itemCriado = itemPedidoRepository.save(item);

        // Mantém o lado inverso em sincronia e recalcula valorTotal (persistido no commit por dirty checking)
        pedido.adicionarItem(itemCriado);

        return itemPedidoMapper.toDTO(itemCriado);
    }

    @Transactional
    public PedidoPecasDTO atualizarStatus(Long numeroPedido, StatusPedidoChangeDTO statusChangeDTO) {
        if (statusChangeDTO.getNovoStatus() == null) {
            throw new InvalidRequestException("novoStatus é obrigatório");
        }

        PedidoPecas pedido = obter(numeroPedido);
        pedido.setStatus(statusChangeDTO.getNovoStatus());
        if (statusChangeDTO.getNovoStatus() == StatusPedidoPecas.ENTREGUE) {
            pedido.marcarEntregue();
        }

        return pedidoPecasMapper.toDTO(pedidoPecasRepository.save(pedido));
    }

    public List<PedidoPecasDTO> listar() {
        return pedidoPecasRepository.findAll().stream().map(pedidoPecasMapper::toDTO).toList();
    }

    public PedidoPecasDTO buscar(Long numeroPedido) {
        return pedidoPecasMapper.toDTO(obter(numeroPedido));
    }

    @Transactional
    public void deletar(Long numeroPedido) {
        PedidoPecas pedido = obter(numeroPedido);
        pedidoPecasRepository.delete(pedido); // cascade remove nos itens
        pedidoPecasRepository.flush();
    }

    private PedidoPecas obter(Long numeroPedido) {
        return pedidoPecasRepository.findById(numeroPedido)
                .orElseThrow(() -> new ResourceNotFoundException("Pedido de peças", numeroPedido));
    }
}
