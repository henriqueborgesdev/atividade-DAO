package dao;

import jakarta.persistence.EntityManager;
import model.Cliente;

public class ClienteDAO extends DAO<Cliente> {

    public ClienteDAO(EntityManager em) {
        super(em, Cliente.class);
    }
}
