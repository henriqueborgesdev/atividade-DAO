package dao;

import java.util.List;

import jakarta.persistence.EntityManager;
import model.Aluguel;
import model.StatusAluguel;

public class AluguelDAO extends DAO<Aluguel> {

    public AluguelDAO(EntityManager em) {
        super(em, Aluguel.class);
    }

    // Consulta extra em JPQL filtrando pelo enum
    public List<Aluguel> listarPorStatus(StatusAluguel status) {
        return em.createQuery("SELECT a FROM Aluguel a WHERE a.status = :status", Aluguel.class)
                .setParameter("status", status)
                .getResultList();
    }
}
