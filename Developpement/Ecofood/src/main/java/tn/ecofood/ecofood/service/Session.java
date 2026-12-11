package tn.ecofood.ecofood.service;

import tn.ecofood.ecofood.model.utilisateur.Utilisateur;

/** Garde l'utilisateur connecté, accessible depuis tous les écrans. */
public final class Session {
    private static Utilisateur utilisateurConnecte;

    private Session() {}

    public static Utilisateur get() { return utilisateurConnecte; }
    public static void set(Utilisateur u) { utilisateurConnecte = u; }
    public static void deconnecter() { utilisateurConnecte = null; }
}
