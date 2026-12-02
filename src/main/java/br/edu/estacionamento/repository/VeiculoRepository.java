package br.edu.estacionamento.repository;

import br.edu.estacionamento.model.Cliente;
import br.edu.estacionamento.model.Veiculo;
import br.edu.estacionamento.persistencia.PersistenciaException;

import java.util.List;
import java.util.Optional;

/**
 * Repositório responsável pelas operações de persistência da entidade Veiculo.
 * Utiliza JOIN FETCH nas consultas para carregar o Cliente associado e evitar LazyInitializationException.
 */
public class VeiculoRepository extends BaseRepository<Veiculo> {

    public VeiculoRepository() {
        super(Veiculo.class);
    }

    @Override
    public Veiculo salvar(Veiculo veiculo) {
        if (veiculo == null || veiculo.getCliente() == null || veiculo.getCliente().getId() == null) {
            throw new PersistenciaException("O veículo deve estar vinculado a um cliente válido.");
        }
        return executarTransacao(em -> {
            Cliente clienteGerenciado = em.find(Cliente.class, veiculo.getCliente().getId());
            if (clienteGerenciado == null) {
                throw new PersistenciaException("Cliente informado não encontrado no banco de dados.");
            }
            veiculo.setCliente(clienteGerenciado);
            em.persist(veiculo);
            return veiculo;
        }, "Erro ao salvar veículo no banco de dados.");
    }

    @Override
    public Veiculo atualizar(Veiculo veiculo) {
        if (veiculo == null || veiculo.getCliente() == null || veiculo.getCliente().getId() == null) {
            throw new PersistenciaException("O veículo deve estar vinculado a um cliente válido.");
        }
        return executarTransacao(em -> {
            Cliente clienteGerenciado = em.find(Cliente.class, veiculo.getCliente().getId());
            if (clienteGerenciado == null) {
                throw new PersistenciaException("Cliente informado não encontrado no banco de dados.");
            }
            veiculo.setCliente(clienteGerenciado);
            return em.merge(veiculo);
        }, "Erro ao atualizar veículo no banco de dados.");
    }

    @Override
    public List<Veiculo> listarTodos() {
        return executarConsulta(em -> em.createQuery(
                "SELECT v FROM Veiculo v JOIN FETCH v.cliente ORDER BY v.placa ASC", Veiculo.class
        ).getResultList(), "Erro ao listar veículos.");
    }

    public Optional<Veiculo> buscarPorIdComCliente(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return executarConsulta(em -> {
            List<Veiculo> resultados = em.createQuery(
                    "SELECT v FROM Veiculo v JOIN FETCH v.cliente WHERE v.id = :id", Veiculo.class
            ).setParameter("id", id).getResultList();
            return resultados.stream().findFirst();
        }, "Erro ao buscar veículo por ID.");
    }

    public Optional<Veiculo> buscarPorPlaca(String placa) {
        if (placa == null || placa.isBlank()) {
            return Optional.empty();
        }
        return executarConsulta(em -> {
            List<Veiculo> resultados = em.createQuery(
                    "SELECT v FROM Veiculo v JOIN FETCH v.cliente WHERE UPPER(v.placa) = :placa", Veiculo.class
            ).setParameter("placa", placa.trim().toUpperCase()).getResultList();
            return resultados.stream().findFirst();
        }, "Erro ao buscar veículo por placa.");
    }

    public List<Veiculo> listarPorCliente(Long clienteId) {
        if (clienteId == null) {
            return List.of();
        }
        return executarConsulta(em -> em.createQuery(
                "SELECT v FROM Veiculo v JOIN FETCH v.cliente WHERE v.cliente.id = :clienteId ORDER BY v.placa ASC",
                Veiculo.class
        ).setParameter("clienteId", clienteId).getResultList(), "Erro ao listar veículos do cliente.");
    }

    public boolean possuiMovimentacoes(Long veiculoId) {
        if (veiculoId == null) {
            return false;
        }
        return executarConsulta(em -> {
            Long total = em.createQuery(
                    "SELECT COUNT(m) FROM Movimentacao m WHERE m.veiculo.id = :veiculoId", Long.class
            ).setParameter("veiculoId", veiculoId).getSingleResult();
            return total != null && total > 0;
        }, "Erro ao verificar movimentações vinculadas ao veículo.");
    }
}
