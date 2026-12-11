package tn.ecofood.ecofood.exception;

/** L'utilisateur n'est pas propriétaire de la réservation (RG16). */
public class AccesRefuseException extends EcoFoodException {
    public AccesRefuseException(String message) {
        super(message);
    }
}
