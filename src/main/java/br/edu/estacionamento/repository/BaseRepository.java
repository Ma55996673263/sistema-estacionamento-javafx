package br.edu.estacionamento.repository;

import br.edu.estacionamento.persistencia.JPAUtil;
import br.edu.estacionamento.persistencia.PersistenciaException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Repositório base genérico que centraliza o gerenciamento do EntityManager,
 * transações JPA e rollback automático em caso de erro.
 *
 * @param <T> Tipo da entidade JPA gerenciada pelo repositório.
 */
public abstract class BaseRepository<T> {

    protected final Class<T> entityClass;

    protected BaseRepository(Class<T> entityClass) {
        this.entityClass = entityClass;
    }

    public T salvar(T entidade) {
        if (entidade == null) {
            throw new PersistenciaException("Não é possível salvar um registro nulo.");
        }
        return executarTransacao(em -> {
            em.persist(entidade);
            return entidade;
        }, "Erro ao salvar " + entityClass.getSimpleName() + " no banco de dados.");
    }

    public T atualizar(T entidade) {
        if (entidade == null) {
            throw new PersistenciaException("Não é possível atualizar um registro nulo.");
        }
        return executarTransacao(em -> em.merge(entidade),
                "Erro ao atualizar " + entityClass.getSimpleName() + " no banco de dados.");
    }

    public void excluirPorId(Long id) {
        if (id == null) {
            throw new PersistenciaException("ID inválido para exclusão.");
        }
        executarTransacaoSemRetorno(em -> {
            T entidade = em.find(entityClass, id);
            if (entidade == null) {
                throw new PersistenciaException(entityClass.getSimpleName() + " não encontrado para exclusão.");
            }
            em.remove(entidade);
        }, "Erro ao excluir " + entityClass.getSimpleName() + " do banco de dados.");
    }

    public Optional<T> buscarPorId(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return executarConsulta(em -> Optional.ofNullable(em.find(entityClass, id)),
                "Erro ao buscar " + entityClass.getSimpleName() + " por ID.");
    }

    public List<T> listarTodos() {
        return executarConsulta(em -> {
            String jpql = "SELECT e FROM " + entityClass.getSimpleName() + " e";
            return em.createQuery(jpql, entityClass).getResultList();
        }, "Erro ao listar registros de " + entityClass.getSimpleName() + ".");
    }

    protected <R> R executarTransacao(Function<EntityManager, R> operacao, String mensagemErro) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            R resultado = operacao.apply(em);
            tx.commit();
            return resultado;
        } catch (PersistenciaException e) {
            realizarRollback(tx);
            throw e;
        } catch (RuntimeException e) {
            realizarRollback(tx);
            System.err.println("[ERRO DE PERSISTÊNCIA] " + mensagemErro);
            e.printStackTrace();
            throw new PersistenciaException(mensagemErro, e);
        } finally {
            if (em.isOpen()) {
                em.close();
            }
        }
    }

    protected void executarTransacaoSemRetorno(Consumer<EntityManager> operacao, String mensagemErro) {
        executarTransacao(em -> {
            operacao.accept(em);
            return null;
        }, mensagemErro);
    }

    protected <R> R executarConsulta(Function<EntityManager, R> consulta, String mensagemErro) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return consulta.apply(em);
        } catch (PersistenciaException e) {
            throw e;
        } catch (RuntimeException e) {
            throw new PersistenciaException(mensagemErro, e);
        } finally {
            if (em.isOpen()) {
                em.close();
            }
        }
    }

    private void realizarRollback(EntityTransaction tx) {
        if (tx != null && tx.isActive()) {
            try {
                tx.rollback();
            } catch (RuntimeException rollbackEx) {
                System.err.println("Falha ao realizar rollback da transação: " + rollbackEx.getMessage());
            }
        }
    }
}
