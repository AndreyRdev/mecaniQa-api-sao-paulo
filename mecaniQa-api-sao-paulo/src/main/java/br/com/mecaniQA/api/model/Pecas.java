package br.com.mecaniQA.api.model;

import br.com.mecaniQA.api.Enums.CategoriaPeca;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "pecas")
public class Pecas{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "codigo_unico")
    private Long codigoUnico;

    @Column(name = "nome", nullable = false, length = 150)
    private String nome;

    @Column(name = "fornecedor_marca", length = 150)
    private String fornecedorMarca;

    @Column(name = "quantidade_estoque")
    private Integer quantidadeEstoque;

    @Column(name = "codigo_de_barras", length = 50)
    private String codigoDeBarras;

    @Column(name = "preco_custo", nullable = false)
    private double precoCusto;

    @Column(name = "preco_venda", nullable = false)
    private double precoVenda;

    @Column(name = "tamanho")
    private Double tamanho;

    @Column(name = "cor", length = 50)
    private String cor;

    @Column(name = "data_cadastro", nullable = false, updatable = false)
    private LocalDateTime dataCadastro;

    @Column(name = "data_atualizacao")
    private LocalDateTime dataAtualizacao;

    @Enumerated(EnumType.STRING)
    @Column(name = "categoria_peca", length = 30)
    private CategoriaPeca categoriaPeca;

    protected Pecas() {
    }

    public Pecas(String nome,String fornecedorMarca,Integer quantidadeEstoque,String codigoDeBarras,double precoCusto,double precoVenda,CategoriaPeca categoriaPeca ) {
        this.nome=nome;
        this.fornecedorMarca=fornecedorMarca;
        this.quantidadeEstoque=quantidadeEstoque;
        this.codigoDeBarras=codigoDeBarras;
        this.precoCusto=precoCusto;
        this.precoVenda=precoVenda;
        this.dataCadastro=LocalDateTime.now();
        this.categoriaPeca=categoriaPeca;
        this.cor=null;
        this.tamanho=null;
    }

    public Long getCodigoUnico() {
        return codigoUnico;
    }

    public LocalDateTime getDataCadastro() {
        return dataCadastro;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getFornecedorMarca() {
        return fornecedorMarca;
    }

    public void setFornecedorMarca(String fornecedorMarca) {
        this.fornecedorMarca = fornecedorMarca;
    }

    public Integer getQuantidadeEstoque() {
        return quantidadeEstoque;
    }

    public void setQuantidadeEstoque(Integer quantidadeEstoque) {
        this.quantidadeEstoque = quantidadeEstoque;
    }

    public String getCodigoDeBarras() {
        return codigoDeBarras;
    }

    public void setCodigoDeBarras(String codigoDeBarras) {
        this.codigoDeBarras = codigoDeBarras;
    }

    public double getPrecoCusto() {
        return precoCusto;
    }

    public void setPrecoCusto(double precoCusto) {
        this.precoCusto = precoCusto;
    }

    public double getPrecoVenda() {
        return precoVenda;
    }

    public void setPrecoVenda(double precoVenda) {
        this.precoVenda = precoVenda;
    }

    public Double getTamanho() {
        return tamanho;
    }

    public void setTamanho(Double tamanho) {
        this.tamanho = tamanho;
    }

    public String getCor() {
        return cor;
    }

    public void setCor(String cor) {
        this.cor = cor;
    }

    public LocalDateTime getDataAtualizacao() {
        return dataAtualizacao;
    }

    public void setDataAtualizacao(LocalDateTime dataAtualizacao) {
        this.dataAtualizacao = dataAtualizacao;
    }

    public CategoriaPeca getCategoriaPeca() {
        return categoriaPeca;
    }

    public void setCategoriaPeca(CategoriaPeca categoriaPeca) {
        this.categoriaPeca = categoriaPeca;
    }
}