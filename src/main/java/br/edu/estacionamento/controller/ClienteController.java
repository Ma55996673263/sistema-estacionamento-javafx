package br.edu.estacionamento.controller;

import br.edu.estacionamento.model.Cliente;
import br.edu.estacionamento.repository.ClienteRepository;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.beans.binding.Bindings;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.TextFormatter;

import java.util.Objects;
import java.util.Optional;

/**
 * Controller responsável pelo CRUD de clientes.
 * A persistência é realizada exclusivamente pela camada ClienteRepository.
 */
public class ClienteController {

    private final ClienteRepository clienteRepository = new ClienteRepository();
    private final ObservableList<Cliente> clientes = FXCollections.observableArrayList();
    private FilteredList<Cliente> clientesFiltrados;

    @FXML private TableView<Cliente> tabelaClientes;
    @FXML private TableColumn<Cliente, Long> colId;
    @FXML private TableColumn<Cliente, String> colNome;
    @FXML private TableColumn<Cliente, String> colCpf;
    @FXML private TableColumn<Cliente, String> colTelefone;
    @FXML private TableColumn<Cliente, String> colEmail;

    @FXML private TextField txtNome;
    @FXML private TextField txtCpf;
    @FXML private TextField txtTelefone;
    @FXML private TextField txtEmail;
    @FXML private Label lblMensagem;
    @FXML private TextField txtPesquisa;
    @FXML private Label lblContagem;

    @FXML
    private void initialize() {
        configurarTabela();
        configurarCampos();

        tabelaClientes.getSelectionModel().selectedItemProperty().addListener(
                (observable, anterior, selecionado) -> preencherFormulario(selecionado)
        );

        clientesFiltrados = new FilteredList<>(clientes, cliente -> true);
        tabelaClientes.setItems(clientesFiltrados);
        txtPesquisa.textProperty().addListener((obs, anterior, atual) -> aplicarFiltro());
        lblContagem.textProperty().bind(Bindings.size(clientesFiltrados).asString("Exibindo %d cliente(s)"));
        atualizarDados();
    }

    private void configurarTabela() {
        tabelaClientes.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colCpf.setCellValueFactory(new PropertyValueFactory<>("cpf"));
        colTelefone.setCellValueFactory(new PropertyValueFactory<>("telefone"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
    }

    private void configurarCampos() {
        limitarCaracteres(txtNome, 100);
        limitarCaracteres(txtEmail, 120);
        aplicarMascaraNumerica(txtCpf, 11);
        aplicarMascaraNumerica(txtTelefone, 11);
    }

    private void limitarCaracteres(TextField campo, int limite) {
        campo.setTextFormatter(new TextFormatter<String>(alteracao ->
                alteracao.getControlNewText().length() <= limite ? alteracao : null
        ));
    }

    private void aplicarMascaraNumerica(TextField campo, int limite) {
        campo.setTextFormatter(new TextFormatter<String>(alteracao ->
                alteracao.getControlNewText().matches("\\d{0," + limite + "}") ? alteracao : null
        ));
    }


    /** Pesquisa clientes por nome, CPF, telefone ou e-mail usando Lambda/Stream API. */
    private void aplicarFiltro() {
        String termo = txtPesquisa.getText() == null ? "" : txtPesquisa.getText().trim().toLowerCase();
        clientesFiltrados.setPredicate(cliente -> termo.isBlank()
                || java.util.stream.Stream.of(cliente.getNome(), cliente.getCpf(), cliente.getTelefone(), cliente.getEmail())
                .filter(Objects::nonNull).anyMatch(valor -> valor.toLowerCase().contains(termo)));
    }

    /** Atualiza a ObservableList a partir dos dados persistidos. */
    public void atualizarDados() {
        try {
            clientes.setAll(clienteRepository.listarTodos());
            tabelaClientes.refresh();
        } catch (RuntimeException e) {
            mostrarErro("Não foi possível carregar os clientes", e);
        }
    }

    @FXML
    private void salvarCliente() {
        String nome = txtNome.getText() == null ? "" : txtNome.getText().trim();
        String cpf = txtCpf.getText() == null ? "" : txtCpf.getText().trim();
        String telefone = txtTelefone.getText() == null ? "" : txtTelefone.getText().trim();
        String email = txtEmail.getText() == null ? "" : txtEmail.getText().trim();

        if (!validarFormulario(nome, cpf, telefone, email)) {
            return;
        }

        Cliente selecionado = tabelaClientes.getSelectionModel().getSelectedItem();
        Long idEmEdicao = selecionado == null ? null : selecionado.getId();

        try {
            Optional<Cliente> clienteComMesmoCpf = clienteRepository.buscarPorCpf(cpf);
            if (clienteComMesmoCpf.isPresent()
                    && !Objects.equals(clienteComMesmoCpf.get().getId(), idEmEdicao)) {
                mostrarAviso("Já existe um cliente cadastrado com esse CPF.");
                txtCpf.requestFocus();
                return;
            }

            Cliente cliente = new Cliente(nome, cpf, telefone, email);
            if (idEmEdicao == null) {
                clienteRepository.salvar(cliente);
                mostrarSucesso("Cliente cadastrado com sucesso.");
            } else {
                cliente.setId(idEmEdicao);
                clienteRepository.atualizar(cliente);
                mostrarSucesso("Cliente atualizado com sucesso.");
            }

            atualizarDados();
            limparFormulario();
        } catch (RuntimeException e) {
            mostrarErro("Não foi possível salvar o cliente", e);
        }
    }

    @FXML
    private void excluirCliente() {
        Cliente selecionado = tabelaClientes.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            mostrarAviso("Selecione um cliente na tabela para excluir.");
            return;
        }

        try {
            if (clienteRepository.possuiVeiculos(selecionado.getId())) {
                mostrarAviso("Este cliente possui veículos vinculados. Exclua ou transfira os veículos antes de excluir o cliente.");
                return;
            }

            Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION);
            confirmacao.setTitle("Confirmar exclusão");
            confirmacao.setHeaderText("Excluir cliente");
            confirmacao.setContentText("Deseja realmente excluir o cliente " + selecionado.getNome() + "?");
            confirmacao.getButtonTypes().setAll(ButtonType.YES, ButtonType.NO);

            Optional<ButtonType> resposta = confirmacao.showAndWait();
            if (resposta.isPresent() && resposta.get() == ButtonType.YES) {
                clienteRepository.excluirPorId(selecionado.getId());
                atualizarDados();
                limparFormulario();
                mostrarSucesso("Cliente excluído com sucesso.");
            }
        } catch (RuntimeException e) {
            mostrarErro("Não foi possível excluir o cliente", e);
        }
    }

    @FXML
    private void limparFormulario() {
        tabelaClientes.getSelectionModel().clearSelection();
        txtNome.clear();
        txtCpf.clear();
        txtTelefone.clear();
        txtEmail.clear();
        txtNome.requestFocus();
    }

    private void preencherFormulario(Cliente cliente) {
        if (cliente == null) {
            return;
        }
        txtNome.setText(cliente.getNome());
        txtCpf.setText(cliente.getCpf());
        txtTelefone.setText(cliente.getTelefone());
        txtEmail.setText(cliente.getEmail());
        lblMensagem.setText("Editando o cadastro de " + cliente.getNome() + ".");
    }

    private boolean validarFormulario(String nome, String cpf, String telefone, String email) {
        if (nome.isBlank()) {
            mostrarAviso("Informe o nome do cliente.");
            txtNome.requestFocus();
            return false;
        }
        if (!cpfValido(cpf)) {
            mostrarAviso("Informe um CPF válido com 11 números.");
            txtCpf.requestFocus();
            return false;
        }
        if (!telefone.isBlank() && telefone.length() != 10 && telefone.length() != 11) {
            mostrarAviso("O telefone deve conter 10 ou 11 números, incluindo o DDD.");
            txtTelefone.requestFocus();
            return false;
        }
        if (!email.isBlank() && !email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            mostrarAviso("Informe um endereço de e-mail válido.");
            txtEmail.requestFocus();
            return false;
        }
        return true;
    }

    private boolean cpfValido(String cpf) {
        if (cpf == null || !cpf.matches("\\d{11}") || cpf.chars().distinct().count() == 1) {
            return false;
        }

        int soma = 0;
        for (int i = 0; i < 9; i++) {
            soma += Character.getNumericValue(cpf.charAt(i)) * (10 - i);
        }
        int primeiroDigito = (soma * 10) % 11;
        if (primeiroDigito == 10) {
            primeiroDigito = 0;
        }
        if (primeiroDigito != Character.getNumericValue(cpf.charAt(9))) {
            return false;
        }

        soma = 0;
        for (int i = 0; i < 10; i++) {
            soma += Character.getNumericValue(cpf.charAt(i)) * (11 - i);
        }
        int segundoDigito = (soma * 10) % 11;
        if (segundoDigito == 10) {
            segundoDigito = 0;
        }

        return segundoDigito == Character.getNumericValue(cpf.charAt(10));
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
