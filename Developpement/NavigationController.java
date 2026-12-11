package com.example.ecofoodfrontend;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.event.ActionEvent;
import javafx.scene.Node;
import java.io.IOException;

public class NavigationController {

    // Sign In vers Sign Up

    @FXML
    private void ouvrirInscription(ActionEvent event)
            throws IOException {

        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("signup.fxml")
        );

        Node source = (Node) event.getSource();

        source.getScene().setRoot(loader.load());
    }

    // Sign Up vers Sign In

    @FXML
    private void ouvrirConnexion(ActionEvent event)
            throws IOException {

        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("signin.fxml")
        );

        Node source = (Node) event.getSource();

        source.getScene().setRoot(loader.load());
    }
}
