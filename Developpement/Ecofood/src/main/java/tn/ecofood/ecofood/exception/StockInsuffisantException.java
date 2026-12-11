package tn.ecofood.ecofood.exception;

/** Le stock d'une offre ne suffit plus au moment de la confirmation (UC05). */
public class StockInsuffisantException extends ReservationRefuseeException {
    public StockInsuffisantException(String message) {
        super(message);
    }
}
