package tn.ecofood.ecofood.model.utilisateur;

import tn.ecofood.ecofood.model.enums.TypeEtablissement;

import java.time.LocalTime;

public class Boulangerie extends CommercantReservable {

    public Boulangerie(String email, String motDePasseHash, String telephone, Localisation localisation,
                       String nomEtablissement, LocalTime ouverture, LocalTime fermeture) {
        super(email, motDePasseHash, telephone, localisation, nomEtablissement, ouverture, fermeture);
    }

    @Override public TypeEtablissement getTypeEtablissement() { return TypeEtablissement.BOULANGERIE; }
}
