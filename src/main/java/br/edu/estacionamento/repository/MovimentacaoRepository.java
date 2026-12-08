package br.edu.estacionamento.repository;

import br.edu.estacionamento.model.Movimentacao;
import br.edu.estacionamento.model.Vaga;
import br.edu.estacionamento.model.Veiculo;
import br.edu.estacionamento.persistencia.PersistenciaException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repositório responsável pelas operações de persistência da entidade Movimentacao.
 * Garante que o registro de entrada e saída atualize a Movimentacao e a Vaga na mesma transação JPA.
 */
public class MovimentacaoRepository extends BaseRepository<Movimentacao> {

    public MovimentacaoRepository() {
        super(Movimentacao.class);
    }

    @Override
    public List<Movimentacao> listarTodos() {
        return executarConsulta(em -> em.createQuery(
                "SELECT m FROM Movimentacao m " +
                        "JOIN FETCH m.veiculo v " +
                        "JOIN FETCH v.cliente " +
                        "JOIN FETCH m.vaga " +
                        "ORDER BY m.dataHoraEntrada DESC",
                Movimentacao.class
        ).getResultList(), "Erro ao listar movimentações.");
    }

    public List<Movimentacao> listarEmAberto() {
        return executarConsulta(em -> em.createQuery(
                "SELECT m FROM Movimentacao m " +
                        "JOIN FETCH m.veiculo v " +
                        "JOIN FETCH v.cliente " +
                        "JOIN FETCH m.vaga " +
                        "WHERE m.dataHoraSaida IS NULL " +
                        "ORDER BY m.dataHoraEntrada DESC",
                Movimentacao.class
        ).getResultList(), "Erro ao listar movimentações em aberto.");
    }

    public List<Movimentacao> listarFinalizadas() {
        return executarConsulta(em -> em.createQuery(
                "SELECT m FROM Movimentacao m " +
                        "JOIN FETCH m.veiculo v " +
                        "JOIN FETCH v.cliente " +
                        "JOIN FETCH m.vaga " +
                        "WHERE m.dataHoraSaida IS NOT NULL " +
                        "ORDER BY m.dataHoraSaida DESC",
                Movimentacao.class
        ).getResultList(), "Erro ao listar movimentações finalizadas.");
    }

    public Optional<Movimentacao> buscarEmAbertoPorVeiculo(Long veiculoId) {
        if (veiculoId == null) {
            return Optional.empty();
        }
        return executarConsulta(em -> {
            List<Movimentacao> resultados = em.createQuery(
                    "SELECT m FROM Movimentacao m " +
                            "JOIN FETCH m.veiculo v " +
                            "JOIN FETCH v.cliente " +
                            "JOIN FETCH m.vaga " +
                            "WHERE v.id = :veiculoId AND m.dataHoraSaida IS NULL",
                    Movimentacao.class
            ).setParameter("veiculoId", veiculoId).getResultList();
            return resultados.stream().findFirst();
        }, "Erro ao verificar se o veículo já possui movimentação em aberto.");
    }

    /**
     * Registra a entrada de um veículo e marca a vaga como OCUPADA na mesma transação.
     */
    public Movimentacao registrarEntrada(Movimentacao movimentacao) {
        if (movimentacao == null || movimentacao.getVeiculo() == null || movimentacao.getVaga() == null) {
            throw new PersistenciaException("Veículo e vaga são obrigatórios para registrar a entrada.");
        }
        if (movimentacao.getVeiculo().getId() == null || movimentacao.getVaga().getId() == null) {
            throw new PersistenciaException("Veículo e vaga devem estar cadastrados antes do registro de entrada.");
        }

        return executarTransacao(em -> {
            Veiculo veiculoGerenciado = em.find(Veiculo.class, movimentacao.getVeiculo().getId());
            if (veiculoGerenciado == null) {
                throw new PersistenciaException("Veículo não encontrado no banco de dados.");
            }

            Vaga vagaGerenciada = em.find(Vaga.class, movimentacao.getVaga().getId());
            if (vagaGerenciada == null) {
                throw new PersistenciaException("Vaga não encontrada no banco de dados.");
            }

            if (!VagaRepository.STATUS_LIVRE.equalsIgnoreCase(vagaGerenciada.getStatus())) {
                throw new PersistenciaException("A vaga " + vagaGerenciada.getCodigo() + " já está ocupada.");
            }
            if (!tiposCompativeis(veiculoGerenciado.getTipo(), vagaGerenciada.getTipo())) {
                throw new PersistenciaException("O veículo do tipo " + veiculoGerenciado.getTipo()
                        + " não pode ocupar uma vaga do tipo " + vagaGerenciada.getTipo() + ".");
            }

            Long movimentacoesAbertas = em.createQuery(
                    "SELECT COUNT(m) FROM Movimentacao m WHERE m.veiculo.id = :veiculoId AND m.dataHoraSaida IS NULL",
                    Long.class
            ).setParameter("veiculoId", veiculoGerenciado.getId()).getSingleResult();

            if (movimentacoesAbertas != null && movimentacoesAbertas > 0) {
                throw new PersistenciaException("O veículo " + veiculoGerenciado.getPlaca() + " já está estacionado.");
            }

            // Garante que o cliente do veículo esteja inicializado para retorno à camada de apresentação
            if (veiculoGerenciado.getCliente() != null) {
                veiculoGerenciado.getCliente().getNome();
            }

            if (movimentacao.getDataHoraEntrada() == null) {
                movimentacao.setDataHoraEntrada(LocalDateTime.now());
            }

            vagaGerenciada.setStatus(VagaRepository.STATUS_OCUPADA);
            movimentacao.setVeiculo(veiculoGerenciado);
            movimentacao.setVaga(vagaGerenciada);

            em.merge(vagaGerenciada);
            em.persist(movimentacao);
            return movimentacao;
        }, "Erro ao registrar entrada do veículo.");
    }

    private boolean tiposCompativeis(String tipoVeiculo, String tipoVaga) {
        if (tipoVeiculo == null || tipoVaga == null) return false;
        String veiculo = tipoVeiculo.trim().toUpperCase();
        String vaga = tipoVaga.trim().toUpperCase();
        if ("MOTO".equals(veiculo)) return "MOTO".equals(vaga);
        if ("CARRO".equals(veiculo) || "UTILITARIO".equals(veiculo)) {
            return "CARRO".equals(vaga) || "PCD".equals(vaga);
        }
        return false;
    }

    /**
     * Registra a saída do veículo, grava o valor total e libera a vaga na mesma transação.
     */
    public Movimentacao registrarSaida(Long movimentacaoId, LocalDateTime dataHoraSaida, BigDecimal valorTotal) {
        if (movimentacaoId == null) {
            throw new PersistenciaException("ID da movimentação inválido para registro de saída.");
        }
        if (dataHoraSaida == null) {
            throw new PersistenciaException("A data e hora de saída são obrigatórias.");
        }
        if (valorTotal == null || valorTotal.compareTo(BigDecimal.ZERO) < 0) {
            throw new PersistenciaException("O valor total da estadia deve ser maior ou igual a zero.");
        }

        return executarTransacao(em -> {
            List<Movimentacao> resultados = em.createQuery(
                    "SELECT m FROM Movimentacao m " +
                            "JOIN FETCH m.veiculo v " +
                            "JOIN FETCH v.cliente " +
                            "JOIN FETCH m.vaga " +
                            "WHERE m.id = :id",
                    Movimentacao.class
            ).setParameter("id", movimentacaoId).getResultList();

            Movimentacao movimentacao = resultados.stream().findFirst()
                    .orElseThrow(() -> new PersistenciaException("Movimentação não encontrada."));

            if (movimentacao.getDataHoraSaida() != null) {
                throw new PersistenciaException("Esta movimentação já foi finalizada anteriormente.");
            }

            if (dataHoraSaida.isBefore(movimentacao.getDataHoraEntrada())) {
                throw new PersistenciaException("A data/hora de saída não pode ser anterior à data/hora de entrada.");
            }

            movimentacao.setDataHoraSaida(dataHoraSaida);
            movimentacao.setValorTotal(valorTotal);

            Vaga vaga = movimentacao.getVaga();
            vaga.setStatus(VagaRepository.STATUS_LIVRE);

            em.merge(vaga);
            return em.merge(movimentacao);
        }, "Erro ao registrar saída do veículo.");
    }
}
