package model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("CARRO") // valor gravado na coluna "tipo" da tabela veiculo
public class Carro extends Veiculo {

    protected Carro() {
    }

    public Carro(String modelo, String placa, double valorDiaria) {
        super(modelo, placa, valorDiaria);
    }

    @Override
    public double calcularValorAluguel(int dias) {
        return calcularValorBase(dias);
    }
}
