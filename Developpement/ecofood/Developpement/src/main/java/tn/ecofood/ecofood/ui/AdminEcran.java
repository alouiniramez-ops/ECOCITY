package tn.ecofood.ecofood.ui;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import tn.ecofood.ecofood.model.offre.OffreAlimentaire;
import tn.ecofood.ecofood.model.utilisateur.Administrateur;
import tn.ecofood.ecofood.model.utilisateur.Commercant;
import tn.ecofood.ecofood.model.utilisateur.Utilisateur;
import tn.ecofood.ecofood.service.DataStore;
import tn.ecofood.ecofood.service.Session;

/** Écran Administration : gérer les comptes (F12), modérer les offres, consulter les statistiques. */
public class AdminEcran {
    @FXML private Label utilisateurLabel;
    @FXML private TableView<Utilisateur> comptesTable;
    @FXML private TableColumn<Utilisateur, String> colNom;
    @FXML private TableColumn<Utilisateur, String> colRole;
    @FXML private TableColumn<Utilisateur, String> colEmail;
    @FXML private TableColumn<Utilisateur, String> colStatut;
    @FXML private TableColumn<Utilisateur, String> colAutorise;
    @FXML private TableView<OffreAlimentaire> offresTable;
    @FXML private TableColumn<OffreAlimentaire, String> colOffre;
    @FXML private TableColumn<OffreAlimentaire, String> colCommerce;
    @FXML private TableColumn<OffreAlimentaire, String> colType;
    @FXML private TableColumn<OffreAlimentaire, String> colOffreStatut;
    @FXML private Label messageLabel;
    @FXML private Label statsLabel;

    private Administrateur admin;

    @FXML
    public void initialize() {
        admin = (Administrateur) Session.get();
        utilisateurLabel.setText(admin.getNomAffiche());

        colNom.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNomAffiche()));
        colRole.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRole().name()));
        colEmail.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEmail()));
        colStatut.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatut().name()));
        colAutorise.setCellValueFactory(c -> new SimpleStringProperty(Format.autorisation(c.getValue())));

        colOffre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTitre()));
        colCommerce.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCommercant().getNomAffiche()));
        colType.setCellValueFactory(c -> new SimpleStringProperty(Format.typeOffre(c.getValue())));
        colOffreStatut.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatut().name()));
        messageLabel.setText("");
        rafraichir();
    }

    private void rafraichir() {
        comptesTable.setItems(FXCollections.observableArrayList(DataStore.getUtilisateurs()));
        comptesTable.refresh();
        offresTable.setItems(FXCollections.observableArrayList(DataStore.getOffres()));
        offresTable.refresh();
        statsLabel.setText(DataStore.getUtilisateurs().size() + " utilisateurs · "
                + DataStore.getOffres().size() + " offres · "
                + DataStore.getReservations().size() + " réservations\n"
                + DataStore.getStatistiques());
    }

    @FXML
    private void autoriser() {
        Utilisateur u = comptesTable.getSelectionModel().getSelectedItem();
        if (!(u instanceof Commercant)) {
            messageLabel.setText("Sélectionnez un commerçant.");
            return;
        }
        Commercant c = (Commercant) u;                       // transtypage explicite
        admin.autoriser(c);
        messageLabel.setText(c.getNomEtablissement() + " peut maintenant publier des offres.");
        rafraichir();
    }

    @FXML
    private void retirerAutorisation() {
        Utilisateur u = comptesTable.getSelectionModel().getSelectedItem();
        if (!(u instanceof Commercant)) {
            messageLabel.setText("Sélectionnez un commerçant.");
            return;
        }
        Commercant c = (Commercant) u;
        admin.retirerAutorisation(c);
        messageLabel.setText("Autorisation retirée pour " + c.getNomEtablissement() + ".");
        rafraichir();
    }

    @FXML
    private void suspendre() {
        Utilisateur u = comptesTable.getSelectionModel().getSelectedItem();
        if (u == null) { messageLabel.setText("Sélectionnez un compte."); return; }
        try {
            admin.suspendre(u);
            messageLabel.setText("Compte de " + u.getNomAffiche() + " suspendu.");
        } catch (IllegalArgumentException e) {
            messageLabel.setText(e.getMessage());
        }
        rafraichir();
    }

    @FXML
    private void reactiver() {
        Utilisateur u = comptesTable.getSelectionModel().getSelectedItem();
        if (u == null) { messageLabel.setText("Sélectionnez un compte."); return; }
        admin.reactiver(u);
        messageLabel.setText("Compte de " + u.getNomAffiche() + " réactivé.");
        rafraichir();
    }

    /** Modérer les offres : retire du catalogue une offre non conforme. */
    @FXML
    private void modererOffre() {
        OffreAlimentaire o = offresTable.getSelectionModel().getSelectedItem();
        if (o == null) { messageLabel.setText("Sélectionnez une offre."); return; }
        if (Alertes.confirmer("Retirer l'offre « " + o.getTitre() + " » du catalogue ?")) {
            admin.modererOffre(o);
            messageLabel.setText("Offre « " + o.getTitre() + " » retirée par modération.");
            rafraichir();
        }
    }

    @FXML private void deconnecter() { Navigation.deconnexion(); }
}
