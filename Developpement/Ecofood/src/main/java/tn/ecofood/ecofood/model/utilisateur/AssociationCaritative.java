package tn.ecofood.ecofood.model.utilisateur;

import tn.ecofood.ecofood.model.enums.RoleUtilisateur;
import tn.ecofood.ecofood.model.offre.OffreAlimentaire;
import tn.ecofood.ecofood.model.offre.OffreReservable;

public class AssociationCaritative extends Beneficiaire {
    private String nom;
    private String identifiantAssociatif;
    private String responsable;

    public AssociationCaritative(String email, String motDePasseHash, String telephone, Localisation localisation,
                                 String nom, String identifiantAssociatif, String responsable) {
        super(email, motDePasseHash, telephone, localisation);
        this.nom = nom;
        this.identifiantAssociatif = identifiantAssociatif;
        this.responsable = responsable;
    }

    /** L'association voit seulement les offres réservables destinées aux ASSOCIATION ou à TOUS. */
    @Override
    public boolean peutRecevoir(OffreAlimentaire offre) {
        return offre instanceof OffreReservable
                && offre.getPublicCible().accepte(RoleUtilisateur.ASSOCIATION);
    }

    @Override
    public RoleUtilisateur getRole() {
        return RoleUtilisateur.ASSOCIATION;
    }

    @Override
    public String getNomAffiche() {
        return nom;
    }

    public String getNom() { return nom; }
    public String getIdentifiantAssociatif() { return identifiantAssociatif; }
    public String getResponsable() { return responsable; }
}
