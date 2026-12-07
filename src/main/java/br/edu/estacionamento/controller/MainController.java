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
    public void initialize() {
        if (lblStatusSistema != null) {
            lblStatusSistema.setText("Cadastre clientes e veículos para utilizar o estacionamento.");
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
}
