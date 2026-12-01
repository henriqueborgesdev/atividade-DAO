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

    // LADO "UM" do relacionamento bidirecional (1 cliente -> N aluguéis).
    // mappedBy = "cliente": quem guarda a chave estrangeira é o atributo "cliente" da classe Aluguel.
    // cascade = ALL: ao salvar (ou remover) o cliente, os aluguéis da lista são salvos (ou removidos) junto.
    @OneToMany(mappedBy = "cliente", cascade = CascadeType.ALL)
    private List<Aluguel> alugueis = new ArrayList<>();

    // Construtor vazio exigido pelo JPA
    protected Cliente() {
    }

    public Cliente(String nome, String cpf, String telefone, String email, Endereco endereco, String cnh) {
        super(nome, cpf, telefone, email, endereco);

        if (cnh == null || cnh.isBlank()) {
            throw new IllegalArgumentException("A CNH não pode ficar vazia.");
        }
        this.cnh = cnh.trim();
    }

    // Mantém os dois lados da relação sincronizados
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
