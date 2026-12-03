package br.com.mecaniQA.api.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;


@Entity
@Table(name = "itens_pedido")
public class ItemPedido {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_item")
    private Long idItem;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "numero_pedido", nullable = false)
    private PedidoPecas pedidoPecas;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "codigo_peca", nullable = false)
    private Pecas peca;

    @Column(name = "quantidade", nullable = false)
    private int quantidade;

    @Column(name = "preco_unitario", nullable = false)
    private double precoUnitario;

    @Column(name = "subtotal", nullable = false)
    private double subtotal;

    @Column(name = "observacoes", length = 500)
    private String observacoes;

    @Column(name = "data_criacao", nullable = false, updatable = false)
    private LocalDateTime dataCriacao;


    public ItemPedido(PedidoPecas pedidoPecas, Pecas peca, int quantidade, double precoUnitario) {
        if (pedidoPecas == null) {
            throw new IllegalArgumentException("Pedido de peças não pode ser nulo");
        }
        if (peca == null) {
            throw new IllegalArgumentException("Peça não pode ser nula");
        }
        if (quantidade <= 0) {
            throw new IllegalArgumentException("Quantidade deve ser maior que zero");
        }
        if (precoUnitario < 0) {
            throw new IllegalArgumentException("Preço unitário não pode ser negativo");
        }

        this.pedidoPecas = pedidoPecas;
        this.peca = peca;
        this.quantidade = quantidade;
        this.precoUnitario = precoUnitario;
        this.subtotal = calcularSubtotal();
        this.dataCriacao = LocalDateTime.now();
    }


    protected ItemPedido() {
        this.dataCriacao = LocalDateTime.now();
    }



    private double calcularSubtotal() {
        return this.quantidade * this.precoUnitario;
    }


    public void atualizarQuantidade(int novaQuantidade) {
        if (novaQuantidade <= 0) {
            throw new IllegalArgumentException("Quantidade deve ser maior que zero");
        }
        this.quantidade = novaQuantidade;
        this.subtotal = calcularSubtotal();
    }

    public void atualizarPrecoUnitario(double novoPreco) {
        if (novoPreco < 0) {
            throw new IllegalArgumentException("Preço não pode ser negativo");
        }
        this.precoUnitario = novoPreco;
        this.subtotal = calcularSubtotal();
    }


    public void atualizar(int novaQuantidade, double novoPreco) {
        atualizarQuantidade(novaQuantidade);
        atualizarPrecoUnitario(novoPreco);
    }


    public Long getIdItem() {
        return idItem;
    }

    public PedidoPecas getPedidoPecas() {
        return pedidoPecas;
    }

    public void setPedidoPecas(PedidoPecas pedidoPecas) {
        this.pedidoPecas = pedidoPecas;
    }

    public Pecas getPeca() {
        return peca;
    }

    public void setPeca(Pecas peca) {
        this.peca = peca;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(int quantidade) {
        if (quantidade <= 0) {
            throw new IllegalArgumentException("Quantidade deve ser maior que zero");
        }
        this.quantidade = quantidade;
        this.subtotal = calcularSubtotal();
    }

    public double getPrecoUnitario() {
        return precoUnitario;
    }

    public void setPrecoUnitario(double precoUnitario) {
        if (precoUnitario < 0) {
            throw new IllegalArgumentException("Preço não pode ser negativo");
        }
        this.precoUnitario = precoUnitario;
        this.subtotal = calcularSubtotal();
    }

    public double getSubtotal() {
        return subtotal;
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

    @Override
    public String toString() {
        return "ItemPedido{" +
                "idItem=" + idItem +
                ", quantidade=" + quantidade +
                ", precoUnitario=" + precoUnitario +
                ", subtotal=" + subtotal +
                '}';
    }
}