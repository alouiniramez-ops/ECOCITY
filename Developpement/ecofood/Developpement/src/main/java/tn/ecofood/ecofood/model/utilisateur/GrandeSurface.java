package tn.ecofood.ecofood.model.utilisateur;

import java.time.LocalTime;

import Enums.TypeEtablissement;
import Offres.OffreAlimentation;
import Offres.PromotionGrandeSurface;

/** Supermarché : publie uniquement des promotions consultables, sans réservation (RG11). */
public class GrandeSurface extends Commercant {

    public GrandeSurface(String email, String motDePasse, String telephone, Localisation localisation,
                         String nomEtablissement, LocalTime heureOuverture, LocalTime heureFermeture) {
        super(email, motDePasse, telephone, localisation, nomEtablissement, heureOuverture, heureFermeture);
    }

    @Override
    public boolean peutPublier(OffreAlimentation offre) {
        return offre instanceof PromotionGrandeSurface;
    }

    @Override
    public TypeEtablissement getTypeEtablissement() {
        return TypeEtablissement.GRANDE_SURFACE;
    }
}
