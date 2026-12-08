package br.edu.estacionamento.controller;

import br.edu.estacionamento.model.Estacionamento;
import br.edu.estacionamento.repository.EstacionamentoRepository;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;

/** Tela de configuração do estacionamento e geração automática das vagas. */
public class EstacionamentoController {
    private final EstacionamentoRepository repository = new EstacionamentoRepository();

    @FXML private TextField txtNomeEstacionamento;
    @FXML private TextField txtQuantidadeCarros;
    @FXML private TextField txtQuantidadeMotos;
    @FXML private TextField txtQuantidadePcd;
    @FXML private Label lblTotalVagas;
    @FXML private Label lblResumoEstacionamento;
    @FXML private Label lblMensagem;

    @FXML
    private void initialize() {
        configurarCampoNumerico(txtQuantidadeCarros);
        configurarCampoNumerico(txtQuantidadeMotos);
        configurarCampoNumerico(txtQuantidadePcd);
        txtQuantidadeCarros.textProperty().addListener((obs, oldValue, newValue) -> atualizarTotal());
        txtQuantidadeMotos.textProperty().addListener((obs, oldValue, newValue) -> atualizarTotal());
        txtQuantidadePcd.textProperty().addListener((obs, oldValue, newValue) -> atualizarTotal());
        atualizarDados();
    }

    private void configurarCampoNumerico(TextField campo) {
        campo.setTextFormatter(new TextFormatter<String>(change ->
                change.getControlNewText().matches("\\d{0,4}") ? change : null));
    }

    public void atualizarDados() {
        try {
            Estacionamento estacionamento = repository.buscarConfiguracao().orElse(null);
            if (estacionamento == null) {
                txtNomeEstacionamento.clear();
                txtQuantidadeCarros.setText("0");
                txtQuantidadeMotos.setText("0");
                txtQuantidadePcd.setText("0");
                lblResumoEstacionamento.setText("Nenhum estacionamento cadastrado. Informe os dados para começar.");
                atualizarTotal();
            } else {
                txtNomeEstacionamento.setText(estacionamento.getNome());
                txtQuantidadeCarros.setText(String.valueOf(estacionamento.getQuantidadeCarros()));
                txtQuantidadeMotos.setText(String.valueOf(estacionamento.getQuantidadeMotos()));
                txtQuantidadePcd.setText(String.valueOf(estacionamento.getQuantidadePcd()));
                lblResumoEstacionamento.setText("Estacionamento configurado: " + estacionamento.getNome());
                atualizarTotal();
            }
        } catch (RuntimeException e) {
            mostrarErro("Não foi possível carregar a configuração", e);
        }
    }

    @FXML private void salvarEstacionamento() {
        String nome = txtNomeEstacionamento.getText() == null ? "" : txtNomeEstacionamento.getText().trim();
        if (nome.isBlank()) { aviso("Informe o nome do estacionamento."); txtNomeEstacionamento.requestFocus(); return; }
        if (nome.length() > 100) { aviso("O nome do estacionamento deve ter no máximo 100 caracteres."); txtNomeEstacionamento.requestFocus(); return; }
        Integer carros = lerQuantidade(txtQuantidadeCarros);
        Integer motos = lerQuantidade(txtQuantidadeMotos);
        Integer pcd = lerQuantidade(txtQuantidadePcd);
        if (carros == null || motos == null || pcd == null) { aviso("Informe quantidades inteiras válidas para todos os tipos de vaga."); return; }
        if (carros + motos + pcd <= 0) { aviso("O estacionamento precisa ter pelo menos uma vaga."); return; }
        if (carros + motos + pcd > 1000) { aviso("O limite é de 1.000 vagas por estacionamento."); return; }

        try {
            repository.salvarConfiguracao(new Estacionamento(nome, carros, motos, pcd));
            atualizarDados();
            lblMensagem.setText("Configuração salva. As vagas foram sincronizadas com as quantidades informadas.");
            sucesso("Estacionamento salvo e vagas atualizadas com sucesso.");
        } catch (RuntimeException e) {
            mostrarErro("Não foi possível salvar o estacionamento", e);
        }
    }

    @FXML private void limparCampos() { atualizarDados(); lblMensagem.setText("Dados restaurados conforme o cadastro salvo."); }

    private Integer lerQuantidade(TextField campo) {
        try { return Integer.parseInt(campo.getText().trim()); }
        catch (RuntimeException e) { return null; }
    }

    private void atualizarTotal() {
        int total = valor(txtQuantidadeCarros) + valor(txtQuantidadeMotos) + valor(txtQuantidadePcd);
        lblTotalVagas.setText(String.valueOf(total));
    }

    private int valor(TextField campo) {
        try { return Integer.parseInt(campo.getText()); } catch (RuntimeException e) { return 0; }
    }

    private void aviso(String mensagem) {
        Alert a = new Alert(Alert.AlertType.WARNING); a.setTitle("Atenção"); a.setHeaderText(null); a.setContentText(mensagem); a.showAndWait();
    }
    private void sucesso(String mensagem) {
        Alert a = new Alert(Alert.AlertType.INFORMATION); a.setTitle("Sucesso"); a.setHeaderText(null); a.setContentText(mensagem); a.showAndWait();
    }
    private void mostrarErro(String titulo, RuntimeException e) {
        Throwable causa = e;
        while (causa.getCause() != null) {
            causa = causa.getCause();
        }
        String detalhe = causa.getMessage();
        if (detalhe == null || detalhe.isBlank()) {
            detalhe = causa.getClass().getSimpleName();
        }
        System.err.println("[ERRO AO CADASTRAR ESTACIONAMENTO]");
        e.printStackTrace();
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setTitle("Erro");
        a.setHeaderText(titulo);
        a.setContentText("Detalhe técnico: " + detalhe + "\n\nConsulte também a janela Output do NetBeans para ver o erro completo.");
        a.getDialogPane().setPrefWidth(520);
        a.showAndWait();
    }
}
