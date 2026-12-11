package tn.ecofood.ecofood.exception;

/** Le panier à confirmer est vide (UC05). */
public class PanierVideException extends ReservationRefuseeException {
    public PanierVideException(String message) {
        super(message);
    }
}
