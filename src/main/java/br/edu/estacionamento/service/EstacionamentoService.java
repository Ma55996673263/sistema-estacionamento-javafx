package br.edu.estacionamento.service;

import br.edu.estacionamento.model.Movimentacao;
import br.edu.estacionamento.model.Vaga;
import br.edu.estacionamento.model.Veiculo;
import br.edu.estacionamento.repository.MovimentacaoRepository;
import br.edu.estacionamento.repository.VagaRepository;
import br.edu.estacionamento.repository.VeiculoRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Camada de serviço responsável pelas regras de negócio do fluxo principal
 * de entrada, permanência e saída de veículos no estacionamento.
 */
public class EstacionamentoService {

    private static final BigDecimal TARIFA_HORA_CARRO = new BigDecimal("8.00");
    private static final BigDecimal TARIFA_HORA_MOTO = new BigDecimal("5.00");
    private static final BigDecimal TARIFA_HORA_UTILITARIO = new BigDecimal("10.00");
    private static final BigDecimal TARIFA_HORA_PCD = new BigDecimal("6.00");

    private final MovimentacaoRepository movimentacaoRepository;
    private final VeiculoRepository veiculoRepository;
    private final VagaRepository vagaRepository;

    public EstacionamentoService() {
        this.movimentacaoRepository = new MovimentacaoRepository();
        this.veiculoRepository = new VeiculoRepository();
        this.vagaRepository = new VagaRepository();
    }

    public List<Veiculo> listarVeiculosCadastrados() {
        return veiculoRepository.listarTodos();
    }

    public List<Vaga> listarTodasVagas() {
        return vagaRepository.listarTodos();
    }

    public List<Vaga> listarVagasLivres() {
        return vagaRepository.listarLivres();
    }

    public List<Movimentacao> listarMovimentacoesEmAberto() {
        return movimentacaoRepository.listarEmAberto();
    }

    public List<Movimentacao> listarMovimentacoesFinalizadas() {
        return movimentacaoRepository.listarFinalizadas();
    }

    /**
     * Valida e registra a entrada de um veículo em uma vaga disponível.
     */
    public Movimentacao registrarEntrada(Veiculo veiculo, Vaga vaga) {
        if (veiculo == null || veiculo.getId() == null) {
            throw new IllegalArgumentException("Selecione um veículo cadastrado.");
        }
        if (vaga == null || vaga.getId() == null) {
            throw new IllegalArgumentException("Selecione uma vaga disponível.");
        }
        if (!VagaRepository.STATUS_LIVRE.equalsIgnoreCase(vaga.getStatus())) {
            throw new IllegalArgumentException("A vaga selecionada já está ocupada.");
        }
        if (!vagaCompativel(veiculo, vaga)) {
            throw new IllegalArgumentException(mensagemIncompatibilidade(veiculo, vaga));
        }

        if (movimentacaoRepository.buscarEmAbertoPorVeiculo(veiculo.getId()).isPresent()) {
            throw new IllegalArgumentException("O veículo " + veiculo.getPlaca() + " já está estacionado.");
        }

        Movimentacao novaMovimentacao = new Movimentacao(LocalDateTime.now(), veiculo, vaga);
        return movimentacaoRepository.registrarEntrada(novaMovimentacao);
    }

    /**
     * Verifica se o tipo de veículo pode ocupar o tipo de vaga informado.
     * Vagas PCD são tratadas como vagas destinadas a carros, nunca a motos.
     */
    public boolean vagaCompativel(Veiculo veiculo, Vaga vaga) {
        if (veiculo == null || vaga == null || veiculo.getTipo() == null || vaga.getTipo() == null) {
            return false;
        }
        String tipoVeiculo = veiculo.getTipo().trim().toUpperCase();
        String tipoVaga = vaga.getTipo().trim().toUpperCase();
        if ("MOTO".equals(tipoVeiculo)) {
            return "MOTO".equals(tipoVaga);
        }
        if ("CARRO".equals(tipoVeiculo) || "UTILITARIO".equals(tipoVeiculo)) {
            return "CARRO".equals(tipoVaga) || "PCD".equals(tipoVaga);
        }
        return false;
    }

    private String mensagemIncompatibilidade(Veiculo veiculo, Vaga vaga) {
        return "O veículo do tipo " + veiculo.getTipo().toUpperCase()
                + " não pode ocupar uma vaga do tipo " + vaga.getTipo().toUpperCase() + ".";
    }

    /**
     * Calcula o valor e finaliza a saída do veículo, liberando a vaga na mesma transação.
     */
    public Movimentacao registrarSaida(Movimentacao movimentacao) {
        if (movimentacao == null || movimentacao.getId() == null) {
            throw new IllegalArgumentException("Selecione uma movimentação em aberto para registrar a saída.");
        }
        if (movimentacao.getDataHoraSaida() != null) {
            throw new IllegalArgumentException("Esta movimentação já foi finalizada.");
        }

        LocalDateTime agora = LocalDateTime.now();
        BigDecimal valorTotal = calcularValorEstadia(
                movimentacao.getDataHoraEntrada(),
                agora,
                movimentacao.getVeiculo(),
                movimentacao.getVaga()
        );

        return movimentacaoRepository.registrarSaida(movimentacao.getId(), agora, valorTotal);
    }

    /**
     * Calcula o valor da estadia considerando fração mínima de 1 hora e horas cheias subsequentes.
     */
    public BigDecimal calcularValorEstadia(LocalDateTime entrada, LocalDateTime saida, Veiculo veiculo, Vaga vaga) {
        if (entrada == null || saida == null || saida.isBefore(entrada)) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }

        Duration duracao = Duration.between(entrada, saida);
        long segundos = duracao.getSeconds();
        long horasCompletas = segundos / 3600;
        boolean possuiFracaoDeHora = (segundos % 3600) > 0 || duracao.getNano() > 0;
        long horasCobradas = Math.max(1L, horasCompletas + (possuiFracaoDeHora ? 1L : 0L));
        BigDecimal tarifaHora = obterTarifaHora(veiculo, vaga);

        return tarifaHora.multiply(BigDecimal.valueOf(horasCobradas)).setScale(2, RoundingMode.HALF_UP);
    }

    public String formatarDuracao(LocalDateTime entrada, LocalDateTime saida) {
        if (entrada == null || saida == null || saida.isBefore(entrada)) {
            return "0 min";
        }
        Duration duracao = Duration.between(entrada, saida);
        long segundos = duracao.getSeconds();
        long minutosTotais = segundos / 60;
        if ((segundos % 60) > 0 || duracao.getNano() > 0) {
            minutosTotais++;
        }
        long horas = minutosTotais / 60;
        long minutos = minutosTotais % 60;
        if (horas > 0) {
            return String.format("%dh %02dmin", horas, minutos);
        }
        return minutos + " min";
    }

    private BigDecimal obterTarifaHora(Veiculo veiculo, Vaga vaga) {
        if (vaga != null && "PCD".equalsIgnoreCase(vaga.getTipo())) {
            return TARIFA_HORA_PCD;
        }
        if (veiculo != null && veiculo.getTipo() != null) {
            return switch (veiculo.getTipo().trim().toUpperCase()) {
                case "MOTO" -> TARIFA_HORA_MOTO;
                case "UTILITARIO" -> TARIFA_HORA_UTILITARIO;
                default -> TARIFA_HORA_CARRO;
            };
        }
        return TARIFA_HORA_CARRO;
    }
}
