package dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

// Cria a "fábrica" de conexões a partir da persistence-unit "locadora" (persistence.xml).
// A fábrica é pesada, então criamos só UMA para o programa inteiro.
public class JPAUtil {
    private static final EntityManagerFactory FABRICA = Persistence.createEntityManagerFactory("locadora");

    public static EntityManager getEntityManager() {
        return FABRICA.createEntityManager();
    }

    public static void fechar() {
        FABRICA.close();
    }
}
