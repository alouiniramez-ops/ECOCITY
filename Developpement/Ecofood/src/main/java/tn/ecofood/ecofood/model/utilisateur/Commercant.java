package tn.ecofood.ecofood.model.utilisateur;

import tn.ecofood.ecofood.model.enums.RoleUtilisateur;
import tn.ecofood.ecofood.model.enums.TypeEtablissement;
import tn.ecofood.ecofood.model.offre.OffreAlimentaire;

import java.time.LocalTime;
import java.util.ArrayList;

/** Commerçant : publie des offres (niveau 2 de l'héritage). */
public abstract class Commercant extends Utilisateur {
    private String nomEtablissement;
    private LocalTime heureOuverture;
    private LocalTime heureFermeture;
    private boolean autorise;                       // validé par l'administrateur (D06)
    private ArrayList<OffreAlimentaire> offres;

    public Commercant(String email, String motDePasseHash, String telephone, Localisation localisation,
                      String nomEtablissement, LocalTime heureOuverture, LocalTime heureFermeture) {
        super(email, motDePasseHash, telephone, localisation);
        this.nomEtablissement = nomEtablissement;
        this.heureOuverture = heureOuverture;
        this.heureFermeture = heureFermeture;
        this.autorise = false;
        this.offres = new ArrayList<OffreAlimentaire>();
    }

    /** Polymorphisme : chaque type de commerce publie certains types d'offres (RG03). */
    public abstract boolean peutPublier(OffreAlimentaire offre);

    public abstract TypeEtablissement getTypeEtablissement();

    /** Ajoute une offre à la liste du commerçant après vérification. */
    public void publier(OffreAlimentaire offre) {
        if (!autorise) {
            throw new IllegalStateException("Commerçant non autorisé par l'administrateur");
        }
        if (!peutPublier(offre)) {
            throw new IllegalArgumentException("Type d'offre non permis pour ce commerce");
        }
        offres.add(offre);
    }

    /** Vrai si le commerce est ouvert à l'heure donnée (API Date-Time). */
    public boolean estOuvertA(LocalTime heure) {
        return !heure.isBefore(heureOuverture) && heure.isBefore(heureFermeture);
    }

    @Override
    public RoleUtilisateur getRole() {
        return RoleUtilisateur.COMMERCANT;
    }

    @Override
    public String getNomAffiche() {
        return nomEtablissement;
    }

    /** Seul l'Administrateur (même package) peut changer l'autorisation. */
    void setAutorise(boolean autorise) {
        this.autorise = autorise;
    }

    public boolean estAutorise() { return autorise; }
    public ArrayList<OffreAlimentaire> getOffres() { return new ArrayList<OffreAlimentaire>(offres); }
    public String getNomEtablissement() { return nomEtablissement; }
    public LocalTime getHeureOuverture() { return heureOuverture; }
    public LocalTime getHeureFermeture() { return heureFermeture; }
}
