package model;

import java.util.Locale;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;

// Herança no banco: Carro, Moto e Caminhonete ficam todos na tabela "veiculo".
// A coluna "tipo" diz qual é a classe de cada linha (CARRO, MOTO ou CAMINHONETE).
@Entity
@Table(name = "veiculo")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "tipo")
public abstract class Veiculo implements Alugavel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String modelo;

    @Column(nullable = false, unique = true, length = 10)
    private String placa;

    @Column(name = "valor_diaria", nullable = false)
    private double valorDiaria;

    @Column(nullable = false)
    private boolean disponivel;

    // Construtor vazio exigido pelo JPA
    protected Veiculo() {
    }

    public Veiculo(String modelo, String placa, double valorDiaria) {
        if (modelo == null || modelo.isBlank()) {
            throw new IllegalArgumentException("O modelo não pode ficar vazio.");
        }
        if (placa == null || placa.isBlank()) {
            throw new IllegalArgumentException("A placa não pode ficar vazia.");
        }
        if (!Double.isFinite(valorDiaria) || valorDiaria <= 0) {
            throw new IllegalArgumentException("A diária deve ser um número maior que zero.");
        }

        this.modelo = modelo.trim();
        this.placa = placa.trim().replace("-", "").toUpperCase(Locale.ROOT);
        this.valorDiaria = valorDiaria;
        this.disponivel = true;
    }

    public Long getId() {
        return id;
    }

    public String getModelo() {
        return modelo;
    }

    public String getPlaca() {
        return placa;
    }

    public double getValorDiaria() {
        return valorDiaria;
    }

    public boolean isDisponivel() {
        return disponivel;
    }

    protected double calcularValorBase(int dias) {
        if (dias <= 0) {
            throw new IllegalArgumentException("A quantidade de dias deve ser maior que zero.");
        }
        return valorDiaria * dias;
    }

    void alugar() {
        if (!disponivel) {
            throw new IllegalStateException("O veículo " + modelo + " já está alugado.");
        }
        disponivel = false;
    }

    void devolver() {
        disponivel = true;
    }

    // Cada tipo de veículo calcula o aluguel do seu jeito (polimorfismo)
    @Override
    public abstract double calcularValorAluguel(int dias);
}
