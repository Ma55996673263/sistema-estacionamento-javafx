package br.edu.estacionamento.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/** Controla a tela de boas-vindas e a entrada na área de gerenciamento. */
public class WelcomeController {

    @FXML
    private void acessarSistema(ActionEvent evento) throws IOException {
        Parent telaPrincipal = FXMLLoader.load(
                getClass().getResource("/view/MainView.fxml")
        );
        Stage janela = (Stage) ((Node) evento.getSource()).getScene().getWindow();
        janela.setTitle("Sistema de Gerenciamento de Estacionamento");
        janela.setScene(new Scene(telaPrincipal, 1180, 760));
        janela.setMinWidth(980);
        janela.setMinHeight(680);
        janela.centerOnScreen();
    }
}
