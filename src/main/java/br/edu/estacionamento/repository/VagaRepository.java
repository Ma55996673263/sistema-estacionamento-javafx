package br.edu.estacionamento.repository;

import br.edu.estacionamento.model.Vaga;

import java.util.List;
import java.util.Optional;

/**
 * Repositório responsável pelas operações de persistência da entidade Vaga.
 */
public class VagaRepository extends BaseRepository<Vaga> {

    public static final String STATUS_LIVRE = "LIVRE";
    public static final String STATUS_OCUPADA = "OCUPADA";

    public VagaRepository() {
        super(Vaga.class);
    }

    @Override
    public List<Vaga> listarTodos() {
        return executarConsulta(em -> em.createQuery(
                "SELECT v FROM Vaga v ORDER BY v.codigo ASC", Vaga.class
        ).getResultList(), "Erro ao listar vagas.");
    }

    public Optional<Vaga> buscarPorCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            return Optional.empty();
        }
        return executarConsulta(em -> {
            List<Vaga> resultados = em.createQuery(
                    "SELECT v FROM Vaga v WHERE UPPER(v.codigo) = :codigo", Vaga.class
            ).setParameter("codigo", codigo.trim().toUpperCase()).getResultList();
            return resultados.stream().findFirst();
        }, "Erro ao buscar vaga por código.");
    }

    public List<Vaga> listarPorStatus(String status) {
        if (status == null || status.isBlank()) {
            return listarTodos();
        }
        return executarConsulta(em -> em.createQuery(
                "SELECT v FROM Vaga v WHERE UPPER(v.status) = :status ORDER BY v.codigo ASC", Vaga.class
        ).setParameter("status", status.trim().toUpperCase()).getResultList(), "Erro ao filtrar vagas por status.");
    }

    public List<Vaga> listarLivres() {
        return listarPorStatus(STATUS_LIVRE);
    }

    public boolean possuiMovimentacoes(Long vagaId) {
        if (vagaId == null) {
            return false;
        }
        return executarConsulta(em -> {
            Long total = em.createQuery(
                    "SELECT COUNT(m) FROM Movimentacao m WHERE m.vaga.id = :vagaId", Long.class
            ).setParameter("vagaId", vagaId).getSingleResult();
            return total != null && total > 0;
        }, "Erro ao verificar movimentações vinculadas à vaga.");
    }

}
