package tn.ecofood.ecofood.exception;

/** Changement de statut interdit ou réservation modifiée entre-temps (UC06). */
public class TransitionInvalideException extends EcoFoodException {
    public TransitionInvalideException(String message) {
        super(message);
    }
}
