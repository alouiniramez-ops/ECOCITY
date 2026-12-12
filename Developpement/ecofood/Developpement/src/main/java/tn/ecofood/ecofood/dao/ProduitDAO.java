package tn.ecofood.ecofood.dao;

import tn.ecofood.ecofood.model.enums.CategorieProduit;
import tn.ecofood.ecofood.model.offre.ProduitAlimentaire;
import tn.ecofood.ecofood.service.DataStore;

import java.math.BigDecimal;
import java.util.ArrayList;

/** Accès aux produits alimentaires (stockage en mémoire). */
public class ProduitDAO {

    /** Retourne le produit de même nom et catégorie s'il existe, sinon le crée (UC02). */
    public ProduitAlimentaire trouverOuCreer(String nom, CategorieProduit categorie, BigDecimal poidsUnitaireKg) {
        ArrayList<ProduitAlimentaire> produits = DataStore.getProduits();
        for (int i = 0; i < produits.size(); i++) {
            ProduitAlimentaire p = produits.get(i);
            if (p.getNom().equalsIgnoreCase(nom) && p.getCategorie() == categorie) {
                return p;
            }
        }
        ProduitAlimentaire nouveau = new ProduitAlimentaire(nom, categorie, poidsUnitaireKg);
        DataStore.ajouterProduit(nouveau);
        return nouveau;
    }
}
