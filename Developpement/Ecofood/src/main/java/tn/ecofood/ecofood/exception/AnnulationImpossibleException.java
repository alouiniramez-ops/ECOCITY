package tn.ecofood.ecofood.exception;

/** La réservation ne peut plus être annulée (UC07). */
public class AnnulationImpossibleException extends EcoFoodException {
    public AnnulationImpossibleException(String message) {
        super(message);
    }
}
