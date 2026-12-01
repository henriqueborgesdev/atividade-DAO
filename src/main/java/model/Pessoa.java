package model;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;

// @MappedSuperclass: Pessoa não vira tabela; os atributos dela são herdados
// pelas tabelas das classes filhas (cliente e administrador).
@MappedSuperclass
public abstract class Pessoa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // o banco gera o ID (AUTO_INCREMENT)
    private Long id;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false, unique = true, length = 11)
    private String cpf;

    @Column(nullable = false)
    private String telefone;

    @Column(nullable = false)
    private String email;

    // @Embedded: as colunas de Endereco (rua, numero, cidade, estado) ficam na mesma tabela
    @Embedded
    private Endereco endereco;

    // Construtor vazio exigido pelo JPA
    protected Pessoa() {
    }

    public Pessoa(String nome, String cpf, String telefone, String email, Endereco endereco) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome não pode ficar vazio.");
        }
        if (cpf == null || cpf.isBlank()) {
            throw new IllegalArgumentException("O CPF não pode ficar vazio.");
        }
        if (telefone == null || telefone.isBlank()) {
            throw new IllegalArgumentException("O telefone não pode ficar vazio.");
        }
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("O e-mail não pode ficar vazio.");
        }
        if (endereco == null) {
            throw new IllegalArgumentException("Informe o endereço.");
        }

        this.nome = nome.trim();
        this.cpf = cpf.trim().replace(".", "").replace("-", "");
        this.telefone = telefone.trim();
        this.email = email.trim();
        this.endereco = endereco;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getCpf() {
        return cpf;
    }

    public String getTelefone() {
        return telefone;
    }

    public String getEmail() {
        return email;
    }

    public Endereco getEndereco() {
        return endereco;
    }

    public void setEndereco(Endereco endereco) {
        if (endereco == null) {
            throw new IllegalArgumentException("Informe o endereço.");
        }
        this.endereco = endereco;
    }
}
