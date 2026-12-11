package tn.ecofood.ecofood.model.utilisateur;

import tn.ecofood.ecofood.model.enums.TypeEtablissement;

import java.time.LocalTime;

public class Restaurant extends CommercantReservable {
    private boolean universitaire;

    public Restaurant(String email, String motDePasseHash, String telephone, Localisation localisation,
                      String nomEtablissement, LocalTime ouverture, LocalTime fermeture, boolean universitaire) {
        super(email, motDePasseHash, telephone, localisation, nomEtablissement, ouverture, fermeture);
        this.universitaire = universitaire;
    }

    public boolean estUniversitaire() { return universitaire; }

    @Override public TypeEtablissement getTypeEtablissement() { return TypeEtablissement.RESTAURANT; }
}
