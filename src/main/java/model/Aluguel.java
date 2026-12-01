package model;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "aluguel")
public class Aluguel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;

    @ManyToOne
    @JoinColumn(name = "veiculo_id", nullable = false)
    private Veiculo veiculo;

    @ManyToOne
    @JoinColumn(name = "administrador_id", nullable = false)
    private Administrador administrador;

    @ManyToMany
    @JoinTable(name = "aluguel_acessorio",
               joinColumns = @JoinColumn(name = "aluguel_id"),
               inverseJoinColumns = @JoinColumn(name = "acessorio_id"))
    private List<Acessorio> acessorios = new ArrayList<>();

    @Column(name = "quantidade_dias", nullable = false)
    private int quantidadeDias;

    @Column(name = "valor_total", nullable = false)
    private double valorTotal;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusAluguel status;

    protected Aluguel() {
    }

    public Aluguel(Cliente cliente, Veiculo veiculo, Administrador administrador,
                   int quantidadeDias, List<Acessorio> acessorios) {
        if (cliente == null || veiculo == null || administrador == null) {
            throw new IllegalArgumentException("Cliente, veículo e administrador são obrigatórios.");
        }

        double valor = veiculo.calcularValorAluguel(quantidadeDias);
        for (Acessorio acessorio : acessorios) {
            valor += acessorio.getValorDiaria() * quantidadeDias;
        }
        veiculo.alugar();

        this.cliente = cliente;
        this.veiculo = veiculo;
        this.administrador = administrador;
        this.quantidadeDias = quantidadeDias;
        this.acessorios.addAll(acessorios);
        this.valorTotal = valor;
        this.status = StatusAluguel.ATIVO;
    }

    public void finalizar() {
        if (status == StatusAluguel.FINALIZADO) {
            throw new IllegalStateException("Este aluguel já foi finalizado.");
        }
        veiculo.devolver();
        status = StatusAluguel.FINALIZADO;
    }

    public Long getId() {
        return id;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public Veiculo getVeiculo() {
        return veiculo;
    }

    public Administrador getAdministrador() {
        return administrador;
    }

    public List<Acessorio> getAcessorios() {
        return acessorios;
    }

    public int getQuantidadeDias() {
        return quantidadeDias;
    }

    public double getValorTotal() {
        return valorTotal;
    }

    public StatusAluguel getStatus() {
        return status;
    }
}
