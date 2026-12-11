package tn.ecofood.ecofood.exception;

/** Refus de la confirmation d'un panier (F6). Classe mère des refus de confirmation. */
public class ReservationRefuseeException extends EcoFoodException {
    public ReservationRefuseeException(String motif) {
        super(motif);
    }
}
