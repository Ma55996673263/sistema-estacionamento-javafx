package br.edu.estacionamento;

import br.edu.estacionamento.persistencia.JPAUtil;
import br.edu.estacionamento.repository.VagaRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

/**
 * Classe principal da aplicação JavaFX do Sistema de Estacionamento.
 */
public class App extends Application {

    @Override
    public void start(Stage primaryStage) throws IOException {
        try {
            JPAUtil.getFactory();
            new VagaRepository().inicializarVagasPadrao();
        } catch (RuntimeException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Erro de Banco de Dados");
            alert.setHeaderText("Não foi possível inicializar o banco de dados");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }

        URL fxmlLocation = getClass().getResource("/view/MainView.fxml");
        Parent root = FXMLLoader.load(fxmlLocation);

        Scene scene = new Scene(root, 1180, 760);
        primaryStage.setMinWidth(980);
        primaryStage.setMinHeight(680);
        primaryStage.setTitle("Sistema de Gerenciamento de Estacionamento");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    @Override
    public void stop() {
        JPAUtil.closeFactory();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
