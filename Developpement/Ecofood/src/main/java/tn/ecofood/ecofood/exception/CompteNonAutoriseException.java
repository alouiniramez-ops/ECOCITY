package tn.ecofood.ecofood.exception;

/** Compte commerçant non validé par l'administrateur ou désactivé (UC02, D06). */
public class CompteNonAutoriseException extends EcoFoodException {
    public CompteNonAutoriseException(String message) {
        super(message);
    }
}
