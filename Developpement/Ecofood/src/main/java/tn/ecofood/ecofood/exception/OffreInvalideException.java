package tn.ecofood.ecofood.exception;

/** Offre expirée, retirée, non réservable ou non destinée au profil (UC05). */
public class OffreInvalideException extends ReservationRefuseeException {
    public OffreInvalideException(String message) {
        super(message);
    }
}
