package tn.ecofood.ecofood.dao;
import tn.ecofood.ecofood.model.reservation.Panier;
import tn.ecofood.ecofood.model.utilisateur.Beneficiaire;

public class PanierDAO {

    public Panier chargerPanier(Beneficiaire beneficiaire) {
        return beneficiaire.getPanier();
    }

    public void viderPanier(Beneficiaire beneficiaire) {
        beneficiaire.getPanier().vider();
    }
}
