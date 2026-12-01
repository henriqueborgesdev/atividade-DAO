package model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "administrador")
public class Administrador extends Pessoa {

    @Column(nullable = false, unique = true, length = 50)
    private String usuario;

    // Construtor vazio exigido pelo JPA
    protected Administrador() {
    }

    public Administrador(String nome, String cpf, String telefone, String email,
                         Endereco endereco, String usuario) {
        super(nome, cpf, telefone, email, endereco);

        if (usuario == null || usuario.isBlank()) {
            throw new IllegalArgumentException("O usuário não pode ficar vazio.");
        }
        this.usuario = usuario.trim();
    }

    public String getUsuario() {
        return usuario;
    }
}
