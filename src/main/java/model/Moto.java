package model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("MOTO")
public class Moto extends Veiculo {
    protected Moto() {
    }

    public Moto(String modelo, String placa, double valorDiaria) {
        super(modelo, placa, valorDiaria);
    }

    @Override
    public double calcularValorAluguel(int dias) {
        double total = calcularValorBase(dias);
        if (dias >= 7) {
            total = total * 0.90;
        }
        return total;
    }
}
