package model;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "cliente")
public class Cliente extends Pessoa {
    @Column(nullable = false, unique = true, length = 20)
    private String cnh;

    @OneToMany(mappedBy = "cliente", cascade = CascadeType.ALL)
    private List<Aluguel> alugueis = new ArrayList<>();

    protected Cliente() {
    }

    public Cliente(String nome, String cpf, String telefone, String email, Endereco endereco, String cnh) {
        super(nome, cpf, telefone, email, endereco);

        if (cnh == null || cnh.isBlank()) {
            throw new IllegalArgumentException("A CNH não pode ficar vazia.");
        }
        this.cnh = cnh.trim();
    }

    public void adicionarAluguel(Aluguel aluguel) {
        if (aluguel.getCliente() != this) {
            throw new IllegalArgumentException("Este aluguel pertence a outro cliente.");
        }
        alugueis.add(aluguel);
    }

    public String getCnh() {
        return cnh;
    }

    public List<Aluguel> getAlugueis() {
        return alugueis;
    }
}
