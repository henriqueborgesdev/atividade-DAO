package dao;

import jakarta.persistence.EntityManager;
import model.Administrador;

public class AdministradorDAO extends DAO<Administrador> {

    public AdministradorDAO(EntityManager em) {
        super(em, Administrador.class);
    }
}
