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

    // 10% de desconto para aluguéis de 7 dias ou mais
    @Override
    public double calcularValorAluguel(int dias) {
        double total = calcularValorBase(dias);
        if (dias >= 7) {
            total = total * 0.90;
        }
        return total;
    }
}
