package tn.ecofood.ecofood.dao;

import tn.ecofood.ecofood.model.reservation.Panier;
import tn.ecofood.ecofood.model.utilisateur.Beneficiaire;

/** Accès au panier d'un bénéficiaire (stockage en mémoire). */
public class PanierDAO {

    public Panier chargerPanier(Beneficiaire beneficiaire) {
        return beneficiaire.getPanier();
    }

    public void viderPanier(Beneficiaire beneficiaire) {
        beneficiaire.getPanier().vider();
    }
}
