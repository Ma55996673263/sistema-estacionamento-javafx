package br.edu.estacionamento.repository;

import br.edu.estacionamento.model.Estacionamento;
import br.edu.estacionamento.model.Vaga;
import br.edu.estacionamento.persistencia.PersistenciaException;
import java.util.List;
import java.util.Optional;

/** Persistência e geração das vagas do estacionamento configurado. */
public class EstacionamentoRepository extends BaseRepository<Estacionamento> {
    public EstacionamentoRepository() { super(Estacionamento.class); }

    public Optional<Estacionamento> buscarConfiguracao() {
        return executarConsulta(em -> em.createQuery("SELECT e FROM Estacionamento e ORDER BY e.id", Estacionamento.class)
                .setMaxResults(1).getResultList().stream().findFirst(), "Erro ao consultar o estacionamento.");
    }

    public Estacionamento salvarConfiguracao(Estacionamento dados) {
        return executarTransacao(em -> {
            Estacionamento atual;
            List<Estacionamento> existentes = em.createQuery("SELECT e FROM Estacionamento e ORDER BY e.id", Estacionamento.class)
                    .setMaxResults(1).getResultList();
            if (existentes.isEmpty()) {
                // Preenche os campos obrigatórios antes do persist. Com IDENTITY,
                // o Hibernate pode executar o INSERT imediatamente ao persistir.
                atual = new Estacionamento(
                        dados.getNome().trim(),
                        dados.getQuantidadeCarros(),
                        dados.getQuantidadeMotos(),
                        dados.getQuantidadePcd()
                );
                em.persist(atual);
            } else {
                atual = em.find(Estacionamento.class, existentes.get(0).getId());
                atual.setNome(dados.getNome().trim());
                atual.setQuantidadeCarros(dados.getQuantidadeCarros());
                atual.setQuantidadeMotos(dados.getQuantidadeMotos());
                atual.setQuantidadePcd(dados.getQuantidadePcd());
            }
            sincronizarTipo(em, atual, "CARRO", "A", dados.getQuantidadeCarros());
            sincronizarTipo(em, atual, "MOTO", "M", dados.getQuantidadeMotos());
            sincronizarTipo(em, atual, "PCD", "P", dados.getQuantidadePcd());
            List<Vaga> semVinculo = em.createQuery("SELECT v FROM Vaga v WHERE v.estacionamento IS NULL", Vaga.class).getResultList();
            semVinculo.forEach(v -> v.setEstacionamento(atual));
            return atual;
        }, "Não foi possível salvar o cadastro do estacionamento.");
    }

    private void sincronizarTipo(jakarta.persistence.EntityManager em, Estacionamento estacionamento,
                                 String tipo, String prefixo, int quantidadeDesejada) {
        List<Vaga> vagas = em.createQuery("SELECT v FROM Vaga v WHERE v.estacionamento = :est AND UPPER(v.tipo) = :tipo ORDER BY v.codigo", Vaga.class)
                .setParameter("est", estacionamento).setParameter("tipo", tipo).getResultList();
        if (quantidadeDesejada < vagas.size()) {
            int quantidadeRemover = vagas.size() - quantidadeDesejada;
            List<Vaga> removiveis = new java.util.ArrayList<>();
            for (Vaga vaga : vagas.stream().sorted((a, b) -> b.getCodigo().compareTo(a.getCodigo())).toList()) {
                if ("OCUPADA".equalsIgnoreCase(vaga.getStatus())) continue;
                Long historico = em.createQuery("SELECT COUNT(m) FROM Movimentacao m WHERE m.vaga = :vaga", Long.class)
                        .setParameter("vaga", vaga).getSingleResult();
                if (historico == 0) removiveis.add(vaga);
                if (removiveis.size() == quantidadeRemover) break;
            }
            if (removiveis.size() < quantidadeRemover) {
                throw new PersistenciaException("Não é possível reduzir a quantidade: existem vagas ocupadas ou com histórico de movimentações que precisam ser preservadas.");
            }
            removiveis.forEach(em::remove);
        } else if (quantidadeDesejada > vagas.size()) {
            int maior = vagas.stream().map(Vaga::getCodigo).mapToInt(c -> {
                try { return Integer.parseInt(c.substring(1)); } catch (RuntimeException ex) { return 0; }
            }).max().orElse(0);
            for (int i = maior + 1; i <= maior + (quantidadeDesejada - vagas.size()); i++) {
                Vaga nova = new Vaga(prefixo + String.format("%02d", i), tipo, VagaRepository.STATUS_LIVRE);
                nova.setEstacionamento(estacionamento);
                em.persist(nova);
            }
        }
    }
}
