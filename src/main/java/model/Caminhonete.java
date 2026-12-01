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

    @Override
    public double calcularValorAluguel(int dias) {
        return calcularValorBase(dias) + 80.0;
    }
}
