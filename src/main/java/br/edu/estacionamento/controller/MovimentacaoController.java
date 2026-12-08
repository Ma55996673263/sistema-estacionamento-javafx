package br.edu.estacionamento.controller;

import br.edu.estacionamento.model.Movimentacao;
import br.edu.estacionamento.model.Vaga;
import br.edu.estacionamento.model.Veiculo;
import br.edu.estacionamento.service.EstacionamentoService;
import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.scene.control.TextField;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Optional;

/**
 * Controller responsável pelo fluxo principal de entrada e saída de veículos,
 * controle de vagas e atualização reativa via ObservableList e Bindings.
 */
public class MovimentacaoController {

    private static final DateTimeFormatter FORMATADOR_DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final NumberFormat FORMATADOR_MOEDA = NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));

    private final EstacionamentoService estacionamentoService = new EstacionamentoService();

    private final ObservableList<Veiculo> veiculosCadastrados = FXCollections.observableArrayList();
    private final ObservableList<Vaga> vagasLivres = FXCollections.observableArrayList();
    private final ObservableList<Vaga> vagasCompativeis = FXCollections.observableArrayList();
    private final ObservableList<Vaga> todasVagas = FXCollections.observableArrayList();
    private final ObservableList<Movimentacao> movimentacoesEmAberto = FXCollections.observableArrayList();
    private final ObservableList<Movimentacao> movimentacoesFinalizadas = FXCollections.observableArrayList();
    private FilteredList<Movimentacao> abertasFiltradas;
    private FilteredList<Movimentacao> finalizadasFiltradas;

    @FXML private Label lblVagasLivres;
    @FXML private Label lblEstacionadosAgora;
    @FXML private Label lblTotalFinalizadas;
    @FXML private Label lblFaturamento;
    @FXML private TextField txtPesquisaAbertas;
    @FXML private TextField txtPesquisaFinalizadas;
    @FXML private Label lblContagemAbertas;
    @FXML private Label lblContagemFinalizadas;

    @FXML private ComboBox<Veiculo> cmbVeiculo;
    @FXML private ComboBox<Vaga> cmbVaga;
    @FXML private Button btnRegistrarEntrada;

    @FXML private Label lblResumoSaida;
    @FXML private Label lblValorPrevisto;
    @FXML private Button btnRegistrarSaida;
    @FXML private Label lblMensagem;

    @FXML private ListView<Vaga> listVagas;

    @FXML private TableView<Movimentacao> tabelaEmAberto;
    @FXML private TableColumn<Movimentacao, Long> colAbertoId;
    @FXML private TableColumn<Movimentacao, String> colAbertoPlaca;
    @FXML private TableColumn<Movimentacao, String> colAbertoVeiculo;
    @FXML private TableColumn<Movimentacao, String> colAbertoCliente;
    @FXML private TableColumn<Movimentacao, String> colAbertoVaga;
    @FXML private TableColumn<Movimentacao, String> colAbertoEntrada;

    @FXML private TableView<Movimentacao> tabelaFinalizadas;
    @FXML private TableColumn<Movimentacao, Long> colFinId;
    @FXML private TableColumn<Movimentacao, String> colFinPlaca;
    @FXML private TableColumn<Movimentacao, String> colFinVaga;
    @FXML private TableColumn<Movimentacao, String> colFinEntrada;
    @FXML private TableColumn<Movimentacao, String> colFinSaida;
    @FXML private TableColumn<Movimentacao, String> colFinValor;

    @FXML
    private void initialize() {
        configurarTabelas();
        configurarColecoesEBindings();
        configurarListeners();
        atualizarDados();
    }

    private void configurarTabelas() {
        tabelaEmAberto.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        colAbertoId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colAbertoPlaca.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getVeiculo().getPlaca()));
        colAbertoVeiculo.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getVeiculo().getModelo()));
        colAbertoCliente.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getVeiculo().getCliente().getNome()));
        colAbertoVaga.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getVaga().getCodigo()));
        colAbertoEntrada.setCellValueFactory(cell ->
                new SimpleStringProperty(formatarDataHora(cell.getValue().getDataHoraEntrada())));

        tabelaFinalizadas.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        colFinId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colFinPlaca.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getVeiculo().getPlaca()));
        colFinVaga.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getVaga().getCodigo()));
        colFinEntrada.setCellValueFactory(cell ->
                new SimpleStringProperty(formatarDataHora(cell.getValue().getDataHoraEntrada())));
        colFinSaida.setCellValueFactory(cell ->
                new SimpleStringProperty(formatarDataHora(cell.getValue().getDataHoraSaida())));
        colFinValor.setCellValueFactory(cell ->
                new SimpleStringProperty(formatarMoeda(cell.getValue().getValorTotal())));
    }

    private void configurarColecoesEBindings() {
        cmbVeiculo.setItems(veiculosCadastrados);
        cmbVaga.setItems(vagasCompativeis);
        listVagas.setItems(todasVagas);
        abertasFiltradas = new FilteredList<>(movimentacoesEmAberto, item -> true);
        finalizadasFiltradas = new FilteredList<>(movimentacoesFinalizadas, item -> true);
        tabelaEmAberto.setItems(abertasFiltradas);
        tabelaFinalizadas.setItems(finalizadasFiltradas);
        txtPesquisaAbertas.textProperty().addListener((obs, anterior, atual) -> aplicarFiltroAbertas());
        txtPesquisaFinalizadas.textProperty().addListener((obs, anterior, atual) -> aplicarFiltroFinalizadas());
        lblContagemAbertas.textProperty().bind(Bindings.size(abertasFiltradas).asString("Exibindo %d registro(s)"));
        lblContagemFinalizadas.textProperty().bind(Bindings.size(finalizadasFiltradas).asString("Exibindo %d registro(s)"));

        // Bindings para atualizar contadores em tempo real
        lblVagasLivres.textProperty().bind(Bindings.size(vagasLivres).asString());
        lblEstacionadosAgora.textProperty().bind(Bindings.size(movimentacoesEmAberto).asString());
        lblTotalFinalizadas.textProperty().bind(Bindings.size(movimentacoesFinalizadas).asString());

        // Bindings para habilitar/desabilitar botões conforme seleção válida
        btnRegistrarEntrada.disableProperty().bind(
                cmbVeiculo.valueProperty().isNull().or(cmbVaga.valueProperty().isNull())
        );
        btnRegistrarSaida.disableProperty().bind(
                tabelaEmAberto.getSelectionModel().selectedItemProperty().isNull()
        );
    }

    private void configurarListeners() {
        tabelaEmAberto.getSelectionModel().selectedItemProperty().addListener(
                (obs, anterior, selecionada) -> atualizarResumoSaida(selecionada)
        );
        cmbVeiculo.valueProperty().addListener((obs, anterior, selecionado) -> atualizarVagasCompativeis());
    }

    /** Exibe somente vagas livres compatíveis com o tipo do veículo selecionado. */
    private void atualizarVagasCompativeis() {
        Veiculo veiculo = cmbVeiculo.getValue();
        cmbVaga.setValue(null);
        if (veiculo == null) {
            vagasCompativeis.clear();
            return;
        }
        vagasCompativeis.setAll(vagasLivres.stream()
                .filter(vaga -> estacionamentoService.vagaCompativel(veiculo, vaga))
                .toList());
    }

    @FXML
    public void atualizarDados() {
        try {
            veiculosCadastrados.setAll(estacionamentoService.listarVeiculosCadastrados());
            vagasLivres.setAll(estacionamentoService.listarVagasLivres());
            atualizarVagasCompativeis();
            todasVagas.setAll(estacionamentoService.listarTodasVagas());
            movimentacoesEmAberto.setAll(estacionamentoService.listarMovimentacoesEmAberto());
            movimentacoesFinalizadas.setAll(estacionamentoService.listarMovimentacoesFinalizadas());

            tabelaEmAberto.refresh();
            tabelaFinalizadas.refresh();
            atualizarFaturamento();
            aplicarFiltroAbertas();
            aplicarFiltroFinalizadas();
            atualizarResumoSaida(tabelaEmAberto.getSelectionModel().getSelectedItem());
        } catch (RuntimeException e) {
            mostrarErro("Não foi possível carregar os dados do estacionamento", e);
        }
    }


    /** Filtra tickets em aberto por placa, modelo, cliente ou vaga. */
    private void aplicarFiltroAbertas() {
        String termo = textoPesquisa(txtPesquisaAbertas);
        abertasFiltradas.setPredicate(m -> termo.isBlank()
                || java.util.stream.Stream.of(m.getVeiculo().getPlaca(), m.getVeiculo().getModelo(),
                        m.getVeiculo().getCliente().getNome(), m.getVaga().getCodigo())
                .filter(java.util.Objects::nonNull).anyMatch(v -> v.toLowerCase().contains(termo)));
    }

    /** Filtra o histórico por placa, vaga, ticket ou valor pago. */
    private void aplicarFiltroFinalizadas() {
        String termo = textoPesquisa(txtPesquisaFinalizadas);
        finalizadasFiltradas.setPredicate(m -> termo.isBlank()
                || java.util.stream.Stream.of(String.valueOf(m.getId()), m.getVeiculo().getPlaca(),
                        m.getVaga().getCodigo(), formatarMoeda(m.getValorTotal()),
                        formatarDataHora(m.getDataHoraSaida()))
                .filter(java.util.Objects::nonNull).anyMatch(v -> v.toLowerCase().contains(termo)));
    }

    private String textoPesquisa(TextField campo) {
        return campo.getText() == null ? "" : campo.getText().trim().toLowerCase();
    }

    /** Soma os valores pagos das movimentações finalizadas com Stream API. */
    private void atualizarFaturamento() {
        BigDecimal total = movimentacoesFinalizadas.stream()
                .map(Movimentacao::getValorTotal)
                .filter(java.util.Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        lblFaturamento.setText(formatarMoeda(total));
    }

    @FXML
    private void registrarEntrada() {
        Veiculo veiculo = cmbVeiculo.getValue();
        Vaga vaga = cmbVaga.getValue();

        try {
            Movimentacao movimentacao = estacionamentoService.registrarEntrada(veiculo, vaga);
            cmbVeiculo.setValue(null);
            cmbVaga.setValue(null);
            atualizarDados();
            mostrarSucesso("Entrada registrada! Ticket #" + movimentacao.getId()
                    + " na vaga " + movimentacao.getVaga().getCodigo() + ".");
        } catch (IllegalArgumentException e) {
            mostrarAviso(e.getMessage());
        } catch (RuntimeException e) {
            mostrarErro("Erro ao registrar entrada", e);
        }
    }

    @FXML
    private void registrarSaida() {
        Movimentacao selecionada = tabelaEmAberto.getSelectionModel().getSelectedItem();
        if (selecionada == null) {
            mostrarAviso("Selecione um veículo no pátio para registrar a saída.");
            return;
        }

        LocalDateTime agora = LocalDateTime.now();
        BigDecimal valorPrevisto = estacionamentoService.calcularValorEstadia(
                selecionada.getDataHoraEntrada(),
                agora,
                selecionada.getVeiculo(),
                selecionada.getVaga()
        );
        String duracao = estacionamentoService.formatarDuracao(selecionada.getDataHoraEntrada(), agora);

        Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacao.setTitle("Confirmar Saída");
        confirmacao.setHeaderText("Finalizar estadia do veículo " + selecionada.getVeiculo().getPlaca() + "?");
        confirmacao.setContentText(String.format(
                "Vaga: %s\nPermanência: %s\nValor a cobrar: %s",
                selecionada.getVaga().getCodigo(),
                duracao,
                formatarMoeda(valorPrevisto)
        ));

        Optional<ButtonType> resposta = confirmacao.showAndWait();
        if (resposta.isEmpty() || resposta.get() != ButtonType.OK) {
            return;
        }

        try {
            Movimentacao finalizada = estacionamentoService.registrarSaida(selecionada);
            atualizarDados();
            mostrarSucesso("Saída registrada! Vaga " + finalizada.getVaga().getCodigo()
                    + " liberada. Total: " + formatarMoeda(finalizada.getValorTotal()) + ".");
        } catch (IllegalArgumentException e) {
            mostrarAviso(e.getMessage());
        } catch (RuntimeException e) {
            mostrarErro("Erro ao registrar saída", e);
        }
    }

    private void atualizarResumoSaida(Movimentacao movimentacao) {
        if (movimentacao == null) {
            lblResumoSaida.setText("Selecione um veículo na tabela de pátio para visualizar o tempo e o valor.");
            lblValorPrevisto.setText("Valor previsto: R$ 0,00");
            return;
        }

        LocalDateTime agora = LocalDateTime.now();
        String duracao = estacionamentoService.formatarDuracao(movimentacao.getDataHoraEntrada(), agora);
        BigDecimal valorPrevisto = estacionamentoService.calcularValorEstadia(
                movimentacao.getDataHoraEntrada(),
                agora,
                movimentacao.getVeiculo(),
                movimentacao.getVaga()
        );

        lblResumoSaida.setText(String.format(
                "Veículo: %s | Vaga: %s | Tempo: %s",
                movimentacao.getVeiculo().getPlaca(),
                movimentacao.getVaga().getCodigo(),
                duracao
        ));
        lblValorPrevisto.setText("Valor previsto: " + formatarMoeda(valorPrevisto));
    }

    private String formatarDataHora(LocalDateTime dataHora) {
        return dataHora == null ? "-" : dataHora.format(FORMATADOR_DATA_HORA);
    }

    private String formatarMoeda(BigDecimal valor) {
        return valor == null ? "R$ 0,00" : FORMATADOR_MOEDA.format(valor);
    }

    private void mostrarSucesso(String mensagem) {
        lblMensagem.getStyleClass().remove("message-error");
        if (!lblMensagem.getStyleClass().contains("message-success")) {
            lblMensagem.getStyleClass().add("message-success");
        }
        lblMensagem.setText(mensagem);
    }

    private void mostrarAviso(String mensagem) {
        lblMensagem.getStyleClass().remove("message-success");
        if (!lblMensagem.getStyleClass().contains("message-error")) {
            lblMensagem.getStyleClass().add("message-error");
        }
        lblMensagem.setText(mensagem);

        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Atenção");
        alert.setHeaderText(null);
        alert.setContentText(mensagem);
        alert.showAndWait();
    }

    private void mostrarErro(String titulo, Exception erro) {
        lblMensagem.getStyleClass().remove("message-success");
        if (!lblMensagem.getStyleClass().contains("message-error")) {
            lblMensagem.getStyleClass().add("message-error");
        }
        lblMensagem.setText(titulo + ": " + erro.getMessage());

        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erro");
        alert.setHeaderText(titulo);
        alert.setContentText(erro.getMessage());
        alert.showAndWait();
    }
}
