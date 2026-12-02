package br.edu.estacionamento.repository;

import br.edu.estacionamento.model.Cliente;

import java.util.List;
import java.util.Optional;

/**
 * Repositório responsável pelas operações de persistência da entidade Cliente.
 */
public class ClienteRepository extends BaseRepository<Cliente> {

    public ClienteRepository() {
        super(Cliente.class);
    }

    @Override
    public List<Cliente> listarTodos() {
        return executarConsulta(em -> em.createQuery(
                "SELECT c FROM Cliente c ORDER BY c.nome ASC", Cliente.class
        ).getResultList(), "Erro ao listar clientes.");
    }

    public Optional<Cliente> buscarPorCpf(String cpf) {
        if (cpf == null || cpf.isBlank()) {
            return Optional.empty();
        }
        return executarConsulta(em -> {
            List<Cliente> resultados = em.createQuery(
                    "SELECT c FROM Cliente c WHERE c.cpf = :cpf", Cliente.class
            ).setParameter("cpf", cpf.trim()).getResultList();
            return resultados.stream().findFirst();
        }, "Erro ao buscar cliente por CPF.");
    }

    public List<Cliente> buscarPorNomeOuCpf(String termo) {
        if (termo == null || termo.isBlank()) {
            return listarTodos();
        }
        String filtro = "%" + termo.trim().toLowerCase() + "%";
        return executarConsulta(em -> em.createQuery(
                "SELECT c FROM Cliente c WHERE LOWER(c.nome) LIKE :termo OR LOWER(c.cpf) LIKE :termo ORDER BY c.nome ASC",
                Cliente.class
        ).setParameter("termo", filtro).getResultList(), "Erro ao pesquisar clientes.");
    }

    public boolean possuiVeiculos(Long clienteId) {
        if (clienteId == null) {
            return false;
        }
        return executarConsulta(em -> {
            Long total = em.createQuery(
                    "SELECT COUNT(v) FROM Veiculo v WHERE v.cliente.id = :clienteId", Long.class
            ).setParameter("clienteId", clienteId).getSingleResult();
            return total != null && total > 0;
        }, "Erro ao verificar veículos vinculados ao cliente.");
    }
}
