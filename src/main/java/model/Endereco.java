package model;

import jakarta.persistence.Embeddable;

// OBJETO DE VALOR (@Embeddable): não tem ID nem tabela própria.
// Os campos dele são gravados como colunas na tabela de quem o usa (cliente e administrador).
@Embeddable
public class Endereco {
    private String rua;
    private String numero;
    private String cidade;
    private String estado;

    // Construtor vazio exigido pelo JPA
    protected Endereco() {
    }

    public Endereco(String rua, String numero, String cidade, String estado) {
        if (rua == null || rua.isBlank() || cidade == null || cidade.isBlank()
                || estado == null || estado.isBlank()) {
            throw new IllegalArgumentException("Rua, cidade e estado são obrigatórios.");
        }
        this.rua = rua.trim();
        this.numero = numero == null ? "S/N" : numero.trim();
        this.cidade = cidade.trim();
        this.estado = estado.trim().toUpperCase();
    }

    public String getRua() {
        return rua;
    }

    public String getNumero() {
        return numero;
    }

    public String getCidade() {
        return cidade;
    }

    public String getEstado() {
        return estado;
    }

    @Override
    public String toString() {
        return rua + ", " + numero + " - " + cidade + "/" + estado;
    }
}
