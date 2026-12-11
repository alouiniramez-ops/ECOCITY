package tn.ecofood.ecofood.exception;

/** Type d'offre non permis pour ce type de commerçant (RG03, RG10, RG11). */
public class TypeOffreIncompatibleException extends EcoFoodException {
    public TypeOffreIncompatibleException(String message) {
        super(message);
    }
}
