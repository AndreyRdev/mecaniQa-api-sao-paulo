package br.com.mecaniQA.api.model;

import br.com.mecaniQA.api.Enums.StatusPedidoPecas;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "pedidos_pecas")
public class PedidoPecas {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "numero_pedido")
    private Long numeroPedido;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "numero_os", nullable = false)
    private OrdemServico ordemServico;

    // Um pedido é dono dos seus itens: apagar o pedido apaga os itens
    @OneToMany(mappedBy = "pedidoPecas", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ItemPedido> itens = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private StatusPedidoPecas status;

    @Column(name = "fornecedor", length = 150)
    private String fornecedor;

    @Column(name = "valor_total", nullable = false)
    private double valorTotal;

    @Column(name = "valor_pago", nullable = false)
    private double valorPago;

    @Column(name = "observacoes", length = 500)
    private String observacoes;

    @Column(name = "data_criacao", nullable = false, updatable = false)
    private LocalDateTime dataCriacao;

    @Column(name = "data_atualizacao")
    private LocalDateTime dataAtualizacao;

    @Column(name = "data_entrega")
    private LocalDateTime dataEntrega;

    public PedidoPecas(OrdemServico ordemServico, StatusPedidoPecas status) {
        this.ordemServico = ordemServico;
        this.status = status;
        this.itens = new ArrayList<>();
        this.valorTotal = 0;
        this.valorPago = 0;
        this.dataCriacao = LocalDateTime.now();
    }

    protected PedidoPecas() {
        this.itens = new ArrayList<>();
        this.valorTotal = 0;
        this.valorPago = 0;
        this.dataCriacao = LocalDateTime.now();
    }



    public void adicionarItem(ItemPedido item) {
        if (item != null) {
            this.itens.add(item);
            recalcularValorTotal();
            this.dataAtualizacao = LocalDateTime.now();
        }
    }


    public void removerItem(ItemPedido item) {
        if (item != null && this.itens.remove(item)) {
            recalcularValorTotal();
            this.dataAtualizacao = LocalDateTime.now();
        }
    }


    public void recalcularValorTotal() {
        this.valorTotal = 0;
        for (ItemPedido item : this.itens) {
            this.valorTotal += item.getSubtotal();
        }
    }


    public void registrarPagamento(double valor) {
        if (valor < 0) {
            throw new IllegalArgumentException("Valor de pagamento não pode ser negativo");
        }
        this.valorPago += valor;
        this.dataAtualizacao = LocalDateTime.now();

        // Atualiza status para pago se atingiu o valor total
        if (this.valorPago >= this.valorTotal) {
            this.status = StatusPedidoPecas.PAGO_FATURADO;
        }
    }


    public void marcarEntregue() {
        this.status = StatusPedidoPecas.ENTREGUE;
        this.dataEntrega = LocalDateTime.now();
        this.dataAtualizacao = LocalDateTime.now();
    }


    public boolean estaTotalmentePago() {
        return this.valorPago >= this.valorTotal;
    }


    public double getValorPendente() {
        return this.valorTotal - this.valorPago;
    }

    public int getQuantidadeItens() {
        return this.itens.size();
    }


    public Long getNumeroPedido() {
        return numeroPedido;
    }

    public OrdemServico getOrdemServico() {
        return ordemServico;
    }

    public void setOrdemServico(OrdemServico ordemServico) {
        this.ordemServico = ordemServico;
    }

    public List<ItemPedido> getItens() {
        return itens;
    }

    public void setItens(List<ItemPedido> itens) {
        // Não troca a instância da lista: com orphanRemoval o Hibernate exige a mesma coleção
        List<ItemPedido> novos = itens != null ? new ArrayList<>(itens) : new ArrayList<>();
        this.itens.clear();
        this.itens.addAll(novos);
        recalcularValorTotal();
    }

    public StatusPedidoPecas getStatus() {
        return status;
    }

    public void setStatus(StatusPedidoPecas status) {
        this.status = status;
        this.dataAtualizacao = LocalDateTime.now();
    }

    public String getFornecedor() {
        return fornecedor;
    }

    public void setFornecedor(String fornecedor) {
        this.fornecedor = fornecedor;
    }

    public double getValorTotal() {
        return valorTotal;
    }

    public void setValorTotal(double valorTotal) {
        this.valorTotal = valorTotal;
    }

    public double getValorPago() {
        return valorPago;
    }

    public void setValorPago(double valorPago) {
        this.valorPago = valorPago;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }

    public LocalDateTime getDataCriacao() {
        return dataCriacao;
    }

    public LocalDateTime getDataAtualizacao() {
        return dataAtualizacao;
    }

    public void setDataAtualizacao(LocalDateTime dataAtualizacao) {
        this.dataAtualizacao = dataAtualizacao;
    }

    public LocalDateTime getDataEntrega() {
        return dataEntrega;
    }

    public void setDataEntrega(LocalDateTime dataEntrega) {
        this.dataEntrega = dataEntrega;
    }

    @Override
    public String toString() {
        return "PedidoPecas{" +
                "numeroPedido=" + numeroPedido +
                ", status=" + status +
                ", valorTotal=" + valorTotal +
                ", valorPago=" + valorPago +
                '}';
    }
}