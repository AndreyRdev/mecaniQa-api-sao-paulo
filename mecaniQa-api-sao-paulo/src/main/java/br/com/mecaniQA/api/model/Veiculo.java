package br.com.mecaniQA.api.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
@Table(name = "veiculos")
public class Veiculo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_veiculo")
    private Long idVeiculo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_cliente", nullable = false)
    private Cliente cliente;

    @Column(name = "placa", nullable = false, unique = true, length = 10)
    private String placa;

    @Column(name = "marca_modelo", nullable = false, length = 150)
    private String marcaModelo;

    @Column(name = "ano", nullable = false)
    private int ano;

    @Column(name = "cor", length = 50)
    private String cor;

    @Column(name = "numero_motor", length = 50)
    private String numeroMotor;

    @Column(name = "numero_chassi", length = 50)
    private String numeroChassi;

    @Column(name = "quilometragem", nullable = false)
    private double quilometragem;

    @Column(name = "observacoes", length = 500)
    private String observacoes;

    @OneToMany(mappedBy = "veiculo")
    private List<OrdemServico> ordensServico = new ArrayList<>();

    @Column(name = "data_cadastro", nullable = false, updatable = false)
    private LocalDateTime dataCadastro;

    @Column(name = "data_atualizacao")
    private LocalDateTime dataAtualizacao;


    public Veiculo(Cliente cliente, String placa, String marcaModelo, int ano) {
        if (cliente == null) {
            throw new IllegalArgumentException("Cliente não pode ser nulo");
        }
        if (placa == null || placa.trim().isEmpty()) {
            throw new IllegalArgumentException("Placa não pode ser vazia");
        }
        if (marcaModelo == null || marcaModelo.trim().isEmpty()) {
            throw new IllegalArgumentException("Marca/Modelo não pode ser vazio");
        }
        if (ano <= 0) {
            throw new IllegalArgumentException("Ano deve ser um valor válido");
        }

        this.cliente = cliente;
        this.placa = placa;
        this.marcaModelo = marcaModelo;
        this.ano = ano;
        this.ordensServico = new ArrayList<>();
        this.dataCadastro = LocalDateTime.now();
    }


    protected Veiculo() {
        this.ordensServico = new ArrayList<>();
        this.dataCadastro = LocalDateTime.now();
    }




    public void adicionarOrdenServico(OrdemServico ordemServico) {
        if (ordemServico != null) {
            this.ordensServico.add(ordemServico);
            this.dataAtualizacao = LocalDateTime.now();
        }
    }


    public void removerOrdenServico(OrdemServico ordemServico) {
        if (ordemServico != null && this.ordensServico.remove(ordemServico)) {
            this.dataAtualizacao = LocalDateTime.now();
        }
    }


    public int getQuantidadeOrdensServico() {
        return this.ordensServico.size();
    }


    public void atualizarQuilometragem(double novaQuilometragem) {
        if (novaQuilometragem < 0) {
            throw new IllegalArgumentException("Quilometragem não pode ser negativa");
        }
        if (novaQuilometragem < this.quilometragem) {
            throw new IllegalArgumentException("A quilometragem não pode diminuir");
        }
        this.quilometragem = novaQuilometragem;
        this.dataAtualizacao = LocalDateTime.now();
    }


    public Long getIdVeiculo() {
        return idVeiculo;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
        this.dataAtualizacao = LocalDateTime.now();
    }

    public String getPlaca() {
        return placa;
    }

    public void setPlaca(String placa) {
        this.placa = placa;
        this.dataAtualizacao = LocalDateTime.now();
    }

    public String getMarcaModelo() {
        return marcaModelo;
    }

    public void setMarcaModelo(String marcaModelo) {
        this.marcaModelo = marcaModelo;
        this.dataAtualizacao = LocalDateTime.now();
    }

    public int getAno() {
        return ano;
    }

    public void setAno(int ano) {
        this.ano = ano;
        this.dataAtualizacao = LocalDateTime.now();
    }

    public String getCor() {
        return cor;
    }

    public void setCor(String cor) {
        this.cor = cor;
        this.dataAtualizacao = LocalDateTime.now();
    }

    public String getNumeroMotor() {
        return numeroMotor;
    }

    public void setNumeroMotor(String numeroMotor) {
        this.numeroMotor = numeroMotor;
        this.dataAtualizacao = LocalDateTime.now();
    }

    public String getNumeroChassi() {
        return numeroChassi;
    }

    public void setNumeroChassi(String numeroChassi) {
        this.numeroChassi = numeroChassi;
        this.dataAtualizacao = LocalDateTime.now();
    }

    public double getQuilometragem() {
        return quilometragem;
    }

    public void setQuilometragem(double quilometragem) {
        if (quilometragem < 0) {
            throw new IllegalArgumentException("Quilometragem não pode ser negativa");
        }
        this.quilometragem = quilometragem;
        this.dataAtualizacao = LocalDateTime.now();
    }

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
        this.dataAtualizacao = LocalDateTime.now();
    }

    public List<OrdemServico> getOrdensServico() {
        return ordensServico;
    }

    public void setOrdensServico(List<OrdemServico> ordensServico) {
        this.ordensServico = ordensServico != null ? ordensServico : new ArrayList<>();
    }

    public LocalDateTime getDataCadastro() {
        return dataCadastro;
    }

    public LocalDateTime getDataAtualizacao() {
        return dataAtualizacao;
    }

    public void setDataAtualizacao(LocalDateTime dataAtualizacao) {
        this.dataAtualizacao = dataAtualizacao;
    }

    @Override
    public String toString() {
        return "Veiculo{" +
                "idVeiculo=" + idVeiculo +
                ", placa='" + placa + '\'' +
                ", marcaModelo='" + marcaModelo + '\'' +
                ", ano=" + ano +
                ", quilometragem=" + quilometragem +
                '}';
    }
}