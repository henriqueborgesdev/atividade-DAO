package model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("CAMINHONETE")
public class Caminhonete extends Veiculo {

    protected Caminhonete() {
    }

    public Caminhonete(String modelo, String placa, double valorDiaria) {
        super(modelo, placa, valorDiaria);
    }

    // Taxa fixa de R$ 80,00 de limpeza
    @Override
    public double calcularValorAluguel(int dias) {
        return calcularValorBase(dias) + 80.0;
    }
}
