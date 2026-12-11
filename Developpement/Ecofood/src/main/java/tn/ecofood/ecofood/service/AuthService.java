package tn.ecofood.ecofood.service;

import tn.ecofood.ecofood.model.enums.TypeEtablissement;
import tn.ecofood.ecofood.model.utilisateur.AssociationCaritative;
import tn.ecofood.ecofood.model.utilisateur.Boulangerie;
import tn.ecofood.ecofood.model.utilisateur.Client;
import tn.ecofood.ecofood.model.utilisateur.Commercant;
import tn.ecofood.ecofood.model.utilisateur.GrandeSurface;
import tn.ecofood.ecofood.model.utilisateur.Localisation;
import tn.ecofood.ecofood.model.utilisateur.Patisserie;
import tn.ecofood.ecofood.model.utilisateur.Restaurant;
import tn.ecofood.ecofood.model.utilisateur.Utilisateur;
import tn.ecofood.ecofood.util.PasswordUtil;

import java.time.LocalTime;

/** Inscription et connexion selon le rôle (F1). */
public class AuthService {

    /** Retourne l'utilisateur si l'email et le mot de passe sont corrects, sinon null. */
    public Utilisateur connecter(String email, String motDePasse) {
        Utilisateur u = DataStore.trouverParEmail(email);
        if (u != null && u.getMotDePasseHash().equals(PasswordUtil.hacher(motDePasse))) {
            return u;
        }
        return null;
    }

    public Client inscrireClient(String email, String motDePasse, String telephone, Localisation loc,
                                 String nom, String prenom) {
        verifierEmailLibre(email, motDePasse);
        Client c = new Client(email, PasswordUtil.hacher(motDePasse), telephone, loc, nom, prenom);
        DataStore.ajouterUtilisateur(c);
        return c;
    }

    public AssociationCaritative inscrireAssociation(String email, String motDePasse, String telephone,
                                                     Localisation loc, String nom, String identifiant,
                                                     String responsable) {
        verifierEmailLibre(email, motDePasse);
        AssociationCaritative a = new AssociationCaritative(email, PasswordUtil.hacher(motDePasse), telephone,
                loc, nom, identifiant, responsable);
        DataStore.ajouterUtilisateur(a);
        return a;
    }

    /** Le commerçant inscrit n'est pas encore autorisé : l'administrateur doit le valider (D06). */
    public Commercant inscrireCommercant(TypeEtablissement type, String email, String motDePasse,
                                         String telephone, Localisation loc, String nomEtablissement,
                                         LocalTime ouverture, LocalTime fermeture) {
        verifierEmailLibre(email, motDePasse);
        String h = PasswordUtil.hacher(motDePasse);
        Commercant c;
        if (type == TypeEtablissement.BOULANGERIE) {
            c = new Boulangerie(email, h, telephone, loc, nomEtablissement, ouverture, fermeture);
        } else if (type == TypeEtablissement.PATISSERIE) {
            c = new Patisserie(email, h, telephone, loc, nomEtablissement, ouverture, fermeture);
        } else if (type == TypeEtablissement.RESTAURANT) {
            c = new Restaurant(email, h, telephone, loc, nomEtablissement, ouverture, fermeture, false);
        } else {
            c = new GrandeSurface(email, h, telephone, loc, nomEtablissement, ouverture, fermeture);
        }
        DataStore.ajouterUtilisateur(c);
        return c;
    }

    /** RG02 : un email = un seul compte ; mot de passe d'au moins 4 caractères. */
    private void verifierEmailLibre(String email, String motDePasse) {
        if (motDePasse == null || motDePasse.length() < 4) {
            throw new IllegalArgumentException("Le mot de passe doit contenir au moins 4 caractères");
        }
        if (DataStore.trouverParEmail(email) != null) {
            throw new IllegalArgumentException("Cet email est déjà utilisé");
        }
    }
}
