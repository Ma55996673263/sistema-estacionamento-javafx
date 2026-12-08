package br.edu.estacionamento.controller;

import br.edu.estacionamento.model.Cliente;
import br.edu.estacionamento.model.Veiculo;
import br.edu.estacionamento.repository.ClienteRepository;
import br.edu.estacionamento.repository.VeiculoRepository;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.beans.binding.Bindings;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.TextFormatter;
import javafx.beans.property.ReadOnlyStringWrapper;

import java.util.Objects;
import java.util.Optional;

/**
 * Controller responsável pelo CRUD de veículos.
 * Os veículos são sempre associados a um cliente cadastrado.
 */
public class VeiculoController {

    private final VeiculoRepository veiculoRepository = new VeiculoRepository();
    private final ClienteRepository clienteRepository = new ClienteRepository();
    private final ObservableList<Veiculo> veiculos = FXCollections.observableArrayList();
    private final ObservableList<Cliente> clientes = FXCollections.observableArrayList();
    private FilteredList<Veiculo> veiculosFiltrados;

    @FXML private TableView<Veiculo> tabelaVeiculos;
    @FXML private TableColumn<Veiculo, Long> colId;
    @FXML private TableColumn<Veiculo, String> colPlaca;
    @FXML private TableColumn<Veiculo, String> colModelo;
    @FXML private TableColumn<Veiculo, String> colMarca;
    @FXML private TableColumn<Veiculo, String> colCor;
    @FXML private TableColumn<Veiculo, String> colTipo;
    @FXML private TableColumn<Veiculo, String> colCliente;

    @FXML private TextField txtPlaca;
    @FXML private TextField txtModelo;
    @FXML private TextField txtMarca;
    @FXML private TextField txtCor;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private ComboBox<Cliente> cmbCliente;
    @FXML private Label lblMensagem;
    @FXML private TextField txtPesquisa;
    @FXML private Label lblContagem;

    @FXML
    private void initialize() {
        configurarTabela();
        configurarCampos();

        tabelaVeiculos.getSelectionModel().selectedItemProperty().addListener(
                (observable, anterior, selecionado) -> preencherFormulario(selecionado)
        );

        veiculosFiltrados = new FilteredList<>(veiculos, veiculo -> true);
        tabelaVeiculos.setItems(veiculosFiltrados);
        txtPesquisa.textProperty().addListener((obs, anterior, atual) -> aplicarFiltro());
        lblContagem.textProperty().bind(Bindings.size(veiculosFiltrados).asString("Exibindo %d veículo(s)"));
        cmbTipo.setItems(FXCollections.observableArrayList("CARRO", "MOTO", "UTILITARIO"));
        atualizarDados();
    }

    private void configurarTabela() {
        tabelaVeiculos.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colPlaca.setCellValueFactory(new PropertyValueFactory<>("placa"));
        colModelo.setCellValueFactory(new PropertyValueFactory<>("modelo"));
        colMarca.setCellValueFactory(new PropertyValueFactory<>("marca"));
        colCor.setCellValueFactory(new PropertyValueFactory<>("cor"));
        colTipo.setCellValueFactory(new PropertyValueFactory<>("tipo"));
        colCliente.setCellValueFactory(celula -> {
            Cliente cliente = celula.getValue().getCliente();
            return new ReadOnlyStringWrapper(cliente == null ? "" : cliente.getNome());
        });
    }

    private void configurarCampos() {
        limitarCaracteres(txtPlaca, 10);
        limitarCaracteres(txtModelo, 80);
        limitarCaracteres(txtMarca, 80);
        limitarCaracteres(txtCor, 30);
        txtPlaca.setTextFormatter(new TextFormatter<String>(alteracao -> {
            String texto = alteracao.getControlNewText();
            return texto.matches("[a-zA-Z0-9-]{0,10}") ? alteracao : null;
        }));
    }

    private void limitarCaracteres(TextField campo, int limite) {
        campo.setTextFormatter(new TextFormatter<String>(alteracao ->
                alteracao.getControlNewText().length() <= limite ? alteracao : null
        ));
    }


    /** Pesquisa por placa, modelo, marca, cor, tipo ou nome do proprietário. */
    private void aplicarFiltro() {
        String termo = txtPesquisa.getText() == null ? "" : txtPesquisa.getText().trim().toLowerCase();
        veiculosFiltrados.setPredicate(veiculo -> termo.isBlank()
                || java.util.stream.Stream.of(veiculo.getPlaca(), veiculo.getModelo(), veiculo.getMarca(),
                        veiculo.getCor(), veiculo.getTipo(),
                        veiculo.getCliente() == null ? null : veiculo.getCliente().getNome())
                .filter(Objects::nonNull).anyMatch(valor -> valor.toLowerCase().contains(termo)));
    }

    /** Recarrega clientes e veículos; usado também ao retornar à aba de veículos. */
    public void atualizarDados() {
        try {
            clientes.setAll(clienteRepository.listarTodos());
            cmbCliente.setItems(clientes);
            veiculos.setAll(veiculoRepository.listarTodos());
            tabelaVeiculos.refresh();
        } catch (RuntimeException e) {
            mostrarErro("Não foi possível carregar os veículos", e);
        }
    }

    @FXML
    private void salvarVeiculo() {
        String placa = normalizarPlaca(txtPlaca.getText());
        String modelo = texto(txtModelo.getText());
        String marca = texto(txtMarca.getText());
        String cor = texto(txtCor.getText());
        String tipo = cmbTipo.getValue();
        Cliente cliente = cmbCliente.getValue();

        if (!validarFormulario(placa, modelo, tipo, cliente)) {
            return;
        }

        Veiculo selecionado = tabelaVeiculos.getSelectionModel().getSelectedItem();
        Long idEmEdicao = selecionado == null ? null : selecionado.getId();

        try {
            Optional<Veiculo> veiculoComMesmaPlaca = veiculoRepository.buscarPorPlaca(placa);
            if (veiculoComMesmaPlaca.isPresent()
                    && !Objects.equals(veiculoComMesmaPlaca.get().getId(), idEmEdicao)) {
                mostrarAviso("Já existe um veículo cadastrado com essa placa.");
                txtPlaca.requestFocus();
                return;
            }

            Veiculo veiculo = new Veiculo(placa, modelo, vazioComoNull(marca), vazioComoNull(cor), tipo, cliente);
            if (idEmEdicao == null) {
                veiculoRepository.salvar(veiculo);
                mostrarSucesso("Veículo cadastrado com sucesso.");
            } else {
                veiculo.setId(idEmEdicao);
                veiculoRepository.atualizar(veiculo);
                mostrarSucesso("Veículo atualizado com sucesso.");
            }

            atualizarDados();
            limparFormulario();
        } catch (RuntimeException e) {
            mostrarErro("Não foi possível salvar o veículo", e);
        }
    }

    @FXML
    private void excluirVeiculo() {
        Veiculo selecionado = tabelaVeiculos.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            mostrarAviso("Selecione um veículo na tabela para excluir.");
            return;
        }

        try {
            if (veiculoRepository.possuiMovimentacoes(selecionado.getId())) {
                mostrarAviso("Este veículo possui movimentações registradas e não pode ser excluído.");
                return;
            }

            Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION);
            confirmacao.setTitle("Confirmar exclusão");
            confirmacao.setHeaderText("Excluir veículo");
            confirmacao.setContentText("Deseja realmente excluir o veículo " + selecionado.getPlaca() + "?");
            confirmacao.getButtonTypes().setAll(ButtonType.YES, ButtonType.NO);

            Optional<ButtonType> resposta = confirmacao.showAndWait();
            if (resposta.isPresent() && resposta.get() == ButtonType.YES) {
                veiculoRepository.excluirPorId(selecionado.getId());
                atualizarDados();
                limparFormulario();
                mostrarSucesso("Veículo excluído com sucesso.");
            }
        } catch (RuntimeException e) {
            mostrarErro("Não foi possível excluir o veículo", e);
        }
    }

    @FXML
    private void limparFormulario() {
        tabelaVeiculos.getSelectionModel().clearSelection();
        txtPlaca.clear();
        txtModelo.clear();
        txtMarca.clear();
        txtCor.clear();
        cmbTipo.getSelectionModel().clearSelection();
        cmbCliente.getSelectionModel().clearSelection();
        txtPlaca.requestFocus();
    }

    private void preencherFormulario(Veiculo veiculo) {
        if (veiculo == null) {
            return;
        }
        txtPlaca.setText(veiculo.getPlaca());
        txtModelo.setText(veiculo.getModelo());
        txtMarca.setText(veiculo.getMarca());
        txtCor.setText(veiculo.getCor());
        cmbTipo.setValue(veiculo.getTipo());
        if (veiculo.getCliente() != null) {
            clientes.stream()
                    .filter(cliente -> Objects.equals(cliente.getId(), veiculo.getCliente().getId()))
                    .findFirst()
                    .ifPresent(cmbCliente::setValue);
        }
        lblMensagem.setText("Editando o veículo " + veiculo.getPlaca() + ".");
    }

    private boolean validarFormulario(String placa, String modelo, String tipo, Cliente cliente) {
        if (placa.isBlank() || !placa.matches("[A-Z]{3}[0-9][A-Z0-9][0-9]{2}")) {
            mostrarAviso("Informe uma placa válida (ex.: ABC1234 ou ABC1D23).");
            txtPlaca.requestFocus();
            return false;
        }
        if (modelo.isBlank()) {
            mostrarAviso("Informe o modelo do veículo.");
            txtModelo.requestFocus();
            return false;
        }
        if (tipo == null || tipo.isBlank()) {
            mostrarAviso("Selecione o tipo do veículo.");
            cmbTipo.requestFocus();
            return false;
        }
        if (cliente == null || cliente.getId() == null) {
            mostrarAviso("Selecione o cliente responsável pelo veículo.");
            cmbCliente.requestFocus();
            return false;
        }
        return true;
    }

    private String normalizarPlaca(String valor) {
        if (valor == null) {
            return "";
        }
        return valor.replace("-", "").trim().toUpperCase();
    }

    private String texto(String valor) {
        return valor == null ? "" : valor.trim();
    }

    private String vazioComoNull(String valor) {
        return valor == null || valor.isBlank() ? null : valor;
    }

    private void mostrarSucesso(String mensagem) {
        lblMensagem.setText(mensagem);
        lblMensagem.getStyleClass().removeAll("message-error");
        if (!lblMensagem.getStyleClass().contains("message-success")) {
            lblMensagem.getStyleClass().add("message-success");
        }
    }

    private void mostrarAviso(String mensagem) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Atenção");
        alert.setHeaderText(null);
        alert.setContentText(mensagem);
        alert.showAndWait();
    }

    private void mostrarErro(String titulo, RuntimeException erro) {
        String mensagem = erro.getMessage();
        if (mensagem == null || mensagem.isBlank()) {
            mensagem = "Ocorreu um erro inesperado. Tente novamente.";
        }
        lblMensagem.setText(titulo + ".");
        lblMensagem.getStyleClass().removeAll("message-success");
        if (!lblMensagem.getStyleClass().contains("message-error")) {
            lblMensagem.getStyleClass().add("message-error");
        }

        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erro");
        alert.setHeaderText(titulo);
        alert.setContentText(mensagem);
        alert.showAndWait();
    }
}
