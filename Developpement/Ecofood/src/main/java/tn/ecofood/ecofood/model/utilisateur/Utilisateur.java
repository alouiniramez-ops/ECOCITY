package tn.ecofood.ecofood.model.utilisateur;

import tn.ecofood.ecofood.model.enums.RoleUtilisateur;
import tn.ecofood.ecofood.model.enums.StatutCompte;

import java.time.LocalDateTime;
import java.util.UUID;

/** Classe mère de tous les utilisateurs (niveau 1 de l'héritage). */
public abstract class Utilisateur {
    private final UUID id;
    private String email;
    private String motDePasseHash;   // jamais le mot de passe en clair (NF3)
    private String telephone;
    private StatutCompte statut;
    private final LocalDateTime dateCreation;
    private Localisation localisation;

    protected Utilisateur(String email, String motDePasseHash, String telephone, Localisation localisation) {
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Email invalide");
        }
        this.id = UUID.randomUUID();
        this.email = email;
        this.motDePasseHash = motDePasseHash;
        this.telephone = telephone;
        this.localisation = localisation;
        this.statut = StatutCompte.ACTIF;
        this.dateCreation = LocalDateTime.now();
    }

    /** Polymorphisme : chaque sous-classe donne son rôle. */
    public abstract RoleUtilisateur getRole();

    /** Polymorphisme : nom affiché dans l'interface. */
    public abstract String getNomAffiche();

    public boolean estActif() { return statut == StatutCompte.ACTIF; }
    public void activer() { statut = StatutCompte.ACTIF; }
    public void desactiver() { statut = StatutCompte.INACTIF; }
    public void suspendre() { statut = StatutCompte.SUSPENDU; }

    public void modifierContact(String telephone, Localisation localisation) {
        this.telephone = telephone;
        this.localisation = localisation;
    }

    public UUID getId() { return id; }
    public String getEmail() { return email; }
    public String getMotDePasseHash() { return motDePasseHash; }
    public String getTelephone() { return telephone; }
    public StatutCompte getStatut() { return statut; }
    public LocalDateTime getDateCreation() { return dateCreation; }
    public Localisation getLocalisation() { return localisation; }

    @Override
    public String toString() { return getNomAffiche() + " (" + getRole() + ")"; }
}
