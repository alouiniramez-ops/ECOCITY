package tn.ecofood.ecofood.model.reservation;

import tn.ecofood.ecofood.model.offre.OffreReservable;

import java.math.BigDecimal;

/** Ligne d'une réservation : les prix sont figés au moment de la confirmation. */
public class LigneReservation {
    private final OffreReservable offre;
    private final int quantite;
    private final BigDecimal prixInitialConfirme;
    private final BigDecimal prixUnitaireConfirme;

    LigneReservation(OffreReservable offre, int quantite) {
        this.offre = offre;
        this.quantite = quantite;
        this.prixInitialConfirme = offre.getPrixInitial();
        this.prixUnitaireConfirme = offre.getPrixFinal();   // appel polymorphe
    }

    public BigDecimal sousTotal() {
        return prixUnitaireConfirme.multiply(BigDecimal.valueOf(quantite));
    }

    public BigDecimal economie() {
        return prixInitialConfirme.subtract(prixUnitaireConfirme).multiply(BigDecimal.valueOf(quantite));
    }

    public OffreReservable getOffre() { return offre; }
    public int getQuantite() { return quantite; }
    public BigDecimal getPrixInitialConfirme() { return prixInitialConfirme; }
    public BigDecimal getPrixUnitaireConfirme() { return prixUnitaireConfirme; }
}
