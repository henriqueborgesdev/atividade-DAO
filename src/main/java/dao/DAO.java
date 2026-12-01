package dao;

import java.util.List;

import jakarta.persistence.EntityManager;

public class DAO<T> {
    protected final EntityManager em;
    private final Class<T> classe;

    public DAO(EntityManager em, Class<T> classe) {
        this.em = em;
        this.classe = classe;
    }

    public void salvar(T objeto) {
        executarEmTransacao(() -> em.persist(objeto));
    }

    public T buscarPorId(Long id) {
        return em.find(classe, id);
    }

    public List<T> listarTodos() {
        return em.createQuery("SELECT o FROM " + classe.getSimpleName() + " o", classe).getResultList();
    }

    public void atualizar(T objeto) {
        executarEmTransacao(() -> em.merge(objeto));
    }

    public void remover(T objeto) {
        executarEmTransacao(() -> em.remove(objeto));
    }

    protected void executarEmTransacao(Runnable operacao) {
        try {
            em.getTransaction().begin();
            operacao.run();
            em.getTransaction().commit();
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        }
    }
}
