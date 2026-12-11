package tn.ecofood.ecofood.exception;

/** Prix, quantité ou dates invalides à la publication (RG06 à RG09). */
public class ValidationException extends EcoFoodException {
    public ValidationException(String message) {
        super(message);
    }
}
