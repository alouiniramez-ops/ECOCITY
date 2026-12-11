package tn.ecofood.ecofood.model.utilisateur;

import tn.ecofood.ecofood.model.enums.RoleUtilisateur;
import tn.ecofood.ecofood.model.offre.OffreAlimentaire;

public class Client extends Beneficiaire {
    private String nom;
    private String prenom;

    public Client(String email, String motDePasseHash, String telephone, Localisation localisation,
                  String nom, String prenom) {
        super(email, motDePasseHash, telephone, localisation);
        this.nom = nom;
        this.prenom = prenom;
    }

    /** Le client voit les offres CLIENT et TOUS, y compris les promotions de grande surface. */
    @Override
    public boolean peutRecevoir(OffreAlimentaire offre) {
        return offre.getPublicCible().accepte(RoleUtilisateur.CLIENT);
    }

    @Override public RoleUtilisateur getRole() { return RoleUtilisateur.CLIENT; }
    @Override public String getNomAffiche() { return prenom + " " + nom; }

    public String getNom() { return nom; }
    public String getPrenom() { return prenom; }
}
