package dao;

import java.util.List;

import jakarta.persistence.EntityManager;
import model.Veiculo;

public class VeiculoDAO extends DAO<Veiculo> {

    public VeiculoDAO(EntityManager em) {
        super(em, Veiculo.class);
    }

    // Consulta extra em JPQL: só os veículos livres para alugar
    public List<Veiculo> listarDisponiveis() {
        return em.createQuery("SELECT v FROM Veiculo v WHERE v.disponivel = true", Veiculo.class)
                .getResultList();
    }
}
