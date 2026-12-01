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

    // LADO "MUITOS" do relacionamento bidirecional com Cliente.
    // É este lado que cria a chave estrangeira "cliente_id" na tabela aluguel.
    @ManyToOne
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;

    @ManyToOne
    @JoinColumn(name = "veiculo_id", nullable = false)
    private Veiculo veiculo;

    @ManyToOne
    @JoinColumn(name = "administrador_id", nullable = false)
    private Administrador administrador;

    // Relacionamento N:N. O @JoinTable cria a tabela intermediária "aluguel_acessorio"
    // (colunas aluguel_id e acessorio_id) sem precisarmos de uma classe para ela.
    @ManyToMany
    @JoinTable(name = "aluguel_acessorio",
               joinColumns = @JoinColumn(name = "aluguel_id"),
               inverseJoinColumns = @JoinColumn(name = "acessorio_id"))
    private List<Acessorio> acessorios = new ArrayList<>();

    @Column(name = "quantidade_dias", nullable = false)
    private int quantidadeDias;

    @Column(name = "valor_total", nullable = false)
    private double valorTotal;

    // Enum salvo como texto ("ATIVO"/"FINALIZADO") e não como número (0/1)
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusAluguel status;

    // Construtor vazio exigido pelo JPA
    protected Aluguel() {
    }

    public Aluguel(Cliente cliente, Veiculo veiculo, Administrador administrador,
                   int quantidadeDias, List<Acessorio> acessorios) {
        if (cliente == null || veiculo == null || administrador == null) {
            throw new IllegalArgumentException("Cliente, veículo e administrador são obrigatórios.");
        }

        // Calcula antes de alugar: se os dias forem inválidos, o veículo não fica preso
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
