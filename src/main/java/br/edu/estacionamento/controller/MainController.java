package br.edu.estacionamento.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.event.Event;
import javafx.scene.control.Tab;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;

/** Controller principal responsável pela navegação entre os módulos do sistema. */
public class MainController {

    @FXML
    private Label lblStatusSistema;

    // Controllers criados pelos fx:include da tela principal.
    @FXML
    private VeiculoController veiculosViewController;

    @FXML
    private MovimentacaoController movimentacoesViewController;

    @FXML
    private EstacionamentoController estacionamentoViewController;

    @FXML
    public void initialize() {
        if (lblStatusSistema != null) {
            lblStatusSistema.setText("Sistema pronto. Gerencie clientes, veículos e movimentações de entrada e saída.");
        }
    }

    /** Retorna à tela de boas-vindas sem alterar os dados cadastrados. */
    @FXML
    private void voltarTelaInicial(Event evento) throws IOException {
        Parent telaInicial = FXMLLoader.load(
                getClass().getResource("/view/WelcomeView.fxml")
        );
        Stage janela = (Stage) ((Node) evento.getSource()).getScene().getWindow();
        janela.setTitle("Sistema de Gerenciamento de Estacionamento");
        janela.setScene(new Scene(telaInicial, 1100, 700));
        janela.setMinWidth(900);
        janela.setMinHeight(600);
        janela.centerOnScreen();
    }

    /** Atualiza a lista e o ComboBox de clientes ao abrir a aba de veículos. */
    @FXML
    private void aoSelecionarAbaVeiculos(Event evento) {
        if (evento.getSource() instanceof Tab aba && aba.isSelected()
                && veiculosViewController != null) {
            veiculosViewController.atualizarDados();
        }
    }

    /** Atualiza o cadastro do estacionamento ao abrir sua aba. */
    @FXML
    private void aoSelecionarAbaEstacionamento(Event evento) {
        if (evento.getSource() instanceof Tab aba && aba.isSelected()
                && estacionamentoViewController != null) {
            estacionamentoViewController.atualizarDados();
        }
    }

    /** Atualiza veículos, vagas disponíveis e movimentações ao abrir a aba de movimentações. */
    @FXML
    private void aoSelecionarAbaMovimentacoes(Event evento) {
        if (evento.getSource() instanceof Tab aba && aba.isSelected()
                && movimentacoesViewController != null) {
            movimentacoesViewController.atualizarDados();
        }
    }
}
