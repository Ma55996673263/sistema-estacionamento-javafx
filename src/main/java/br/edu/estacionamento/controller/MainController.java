package br.edu.estacionamento.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.event.Event;
import javafx.scene.control.Tab;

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
    public void initialize() {
        if (lblStatusSistema != null) {
            lblStatusSistema.setText("Sistema pronto. Gerencie clientes, veículos e movimentações de entrada e saída.");
        }
    }

    /** Atualiza a lista e o ComboBox de clientes ao abrir a aba de veículos. */
    @FXML
    private void aoSelecionarAbaVeiculos(Event evento) {
        if (evento.getSource() instanceof Tab aba && aba.isSelected()
                && veiculosViewController != null) {
            veiculosViewController.atualizarDados();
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
