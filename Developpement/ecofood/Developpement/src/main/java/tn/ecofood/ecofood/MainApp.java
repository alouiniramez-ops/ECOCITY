package tn.ecofood.ecofood;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import tn.ecofood.ecofood.service.DataStore;

import java.io.IOException;


public class MainApp extends Application {
    private static Stage stage;
    private static MainApp instance;

    @Override
    public void start(Stage primaryStage) {
        stage = primaryStage;
        instance = this;
        DataStore.chargerDonneesTest();
        stage.setTitle("EcoFood — anti-gaspillage et solidarité");
        stage.setMinWidth(1000);
        stage.setMinHeight(700);
        changerEcran("connexion.fxml");
        stage.show();
    }


    public static void changerEcran(String fxml) {
        try {
            FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("fxml/" + fxml));
            Parent root = loader.load();
            Scene scene = new Scene(root, 1100, 760);
            scene.getStylesheets().add(MainApp.class.getResource("css/style.css").toExternalForm());
            stage.setScene(scene);
        } catch (IOException e) {
            throw new RuntimeException("Impossible de charger l'écran " + fxml, e);
        }
    }


    public static void ouvrirLien(String url) {
        instance.getHostServices().showDocument(url);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
