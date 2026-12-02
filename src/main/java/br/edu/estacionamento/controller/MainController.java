package br.edu.estacionamento.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

/**
 * Controller principal da tela inicial do Sistema de Estacionamento.
 */
public class MainController {

    @FXML
    private Label lblStatusSistema;

    @FXML
    public void initialize() {
        if (lblStatusSistema != null) {
            lblStatusSistema.setText("Sistema inicializado e pronto para uso.");
        }
    }
}
