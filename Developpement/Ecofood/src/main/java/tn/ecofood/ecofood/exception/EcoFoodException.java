package tn.ecofood.ecofood.exception;

/** Exception métier de base : son message est affiché tel quel à l'utilisateur. */
public class EcoFoodException extends Exception {
    public EcoFoodException(String message) {
        super(message);
    }
}
