package tn.ecofood.ecofood.model.utilisateur;

import tn.ecofood.ecofood.model.enums.RoleUtilisateur;
import tn.ecofood.ecofood.model.offre.OffreAlimentaire;

/** Administrateur : valide les commerçants, gère les comptes et modère les offres. */
public class Administrateur extends Utilisateur {

    public Administrateur(String email, String motDePasseHash, String telephone) {
        super(email, motDePasseHash, telephone, null);
    }

    /** F12 / D06 : un commerçant ne publie qu'après validation. */
    public void autoriser(Commercant c) { c.setAutorise(true); }
    public void retirerAutorisation(Commercant c) { c.setAutorise(false); }

    /** Gérer les comptes : suspendre ou réactiver un utilisateur (sauf soi-même). */
    public void suspendre(Utilisateur u) {
        if (u == this) throw new IllegalArgumentException("Un administrateur ne peut pas se suspendre lui-même");
        u.suspendre();
    }
    public void reactiver(Utilisateur u) { u.activer(); }

    /** Modérer les offres : une offre non conforme est retirée du catalogue (elle reste en base, D05). */
    public void modererOffre(OffreAlimentaire o) { o.retirer(); }

    @Override public RoleUtilisateur getRole() { return RoleUtilisateur.ADMINISTRATEUR; }
    @Override public String getNomAffiche() { return "Administrateur"; }
}
