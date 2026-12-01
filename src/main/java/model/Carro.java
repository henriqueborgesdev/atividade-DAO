package model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("CARRO")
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
