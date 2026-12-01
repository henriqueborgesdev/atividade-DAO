package model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

// Item extra que pode ser incluído no aluguel (GPS, cadeirinha de bebê...).
// Um aluguel pode ter vários acessórios e um acessório aparece em vários aluguéis (N:N).
@Entity
@Table(name = "acessorio")
public class Acessorio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String nome;

    @Column(name = "valor_diaria", nullable = false)
    private double valorDiaria;

    protected Acessorio() {
    }

    public Acessorio(String nome, double valorDiaria) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome do acessório não pode ficar vazio.");
        }
        if (!Double.isFinite(valorDiaria) || valorDiaria < 0) {
            throw new IllegalArgumentException("O valor do acessório não pode ser negativo.");
        }
        this.nome = nome.trim();
        this.valorDiaria = valorDiaria;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public double getValorDiaria() {
        return valorDiaria;
    }
}
