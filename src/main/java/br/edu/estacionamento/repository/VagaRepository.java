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

    /**
     * Cadastra um conjunto inicial de vagas caso a tabela ainda esteja vazia,
     * persistindo todas em uma única transação JPA.
     */
    public void inicializarVagasPadrao() {
        executarTransacaoSemRetorno(em -> {
            Long total = em.createQuery("SELECT COUNT(v) FROM Vaga v", Long.class).getSingleResult();
            if (total != null && total > 0) {
                return;
            }

            List<Vaga> vagasIniciais = List.of(
                    new Vaga("A01", "CARRO", STATUS_LIVRE),
                    new Vaga("A02", "CARRO", STATUS_LIVRE),
                    new Vaga("A03", "CARRO", STATUS_LIVRE),
                    new Vaga("A04", "CARRO", STATUS_LIVRE),
                    new Vaga("A05", "CARRO", STATUS_LIVRE),
                    new Vaga("A06", "CARRO", STATUS_LIVRE),
                    new Vaga("M01", "MOTO", STATUS_LIVRE),
                    new Vaga("M02", "MOTO", STATUS_LIVRE),
                    new Vaga("M03", "MOTO", STATUS_LIVRE),
                    new Vaga("P01", "PCD", STATUS_LIVRE),
                    new Vaga("P02", "PCD", STATUS_LIVRE)
            );

            vagasIniciais.forEach(em::persist);
        }, "Erro ao inicializar vagas padrão do estacionamento.");
    }
}
