package tn.ecofood.ecofood.model.utilisateur;

import tn.ecofood.ecofood.model.enums.TypeEtablissement;
import tn.ecofood.ecofood.model.offre.OffreAlimentaire;
import tn.ecofood.ecofood.model.offre.PromotionGrandeSurface;

import java.time.LocalTime;

/** Grande surface : publie uniquement des promotions (consultation, sans réservation). */
public class GrandeSurface extends Commercant {

    public GrandeSurface(String email, String motDePasseHash, String telephone, Localisation localisation,
                         String nomEtablissement, LocalTime ouverture, LocalTime fermeture) {
        super(email, motDePasseHash, telephone, localisation, nomEtablissement, ouverture, fermeture);
    }

    @Override
    public boolean peutPublier(OffreAlimentaire offre) {
        return offre instanceof PromotionGrandeSurface;
    }

    @Override public TypeEtablissement getTypeEtablissement() { return TypeEtablissement.GRANDE_SURFACE; }
}
