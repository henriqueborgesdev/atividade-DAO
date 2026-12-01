package dao;

import java.util.List;

import jakarta.persistence.EntityManager;

// DAO genérico: o CRUD é igual para todas as entidades, então escrevemos uma vez só.
// Cada DAO específico (ClienteDAO, VeiculoDAO...) herda daqui e só diz qual é a classe.
public class DAO<T> {
    protected final EntityManager em;
    private final Class<T> classe;

    public DAO(EntityManager em, Class<T> classe) {
        this.em = em;
        this.classe = classe;
    }

    // CREATE: INSERT no banco
    public void salvar(T objeto) {
        executarEmTransacao(() -> em.persist(objeto));
    }

    // READ: SELECT ... WHERE id = ?
    public T buscarPorId(Long id) {
        return em.find(classe, id);
    }

    // READ: SELECT de todos os registros (consulta em JPQL, que usa o nome da classe e não da tabela)
    public List<T> listarTodos() {
        return em.createQuery("SELECT o FROM " + classe.getSimpleName() + " o", classe).getResultList();
    }

    // UPDATE: grava no banco as alterações feitas no objeto
    public void atualizar(T objeto) {
        executarEmTransacao(() -> em.merge(objeto));
    }

    // DELETE
    public void remover(T objeto) {
        executarEmTransacao(() -> em.remove(objeto));
    }

    // Toda alteração no banco precisa estar dentro de uma transação:
    // se der erro no meio, o rollback desfaz tudo.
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
