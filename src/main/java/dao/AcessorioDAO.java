package dao;

import jakarta.persistence.EntityManager;
import model.Acessorio;

public class AcessorioDAO extends DAO<Acessorio> {

    public AcessorioDAO(EntityManager em) {
        super(em, Acessorio.class);
    }
}
