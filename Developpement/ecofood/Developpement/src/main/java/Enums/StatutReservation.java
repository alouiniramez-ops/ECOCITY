package Enums;

public enum StatutReservation {
    CONFIRMEE,
    EN_PREPARATION,
    PRETE,
    RECUPEREE,
    ANNULEE,
    EXPIREE;

    public boolean peutPasserA(StatutReservation cible) {
        if (estTerminal()) {
            return false;
        }
        if (cible == ANNULEE || cible == EXPIREE) {
            return true;
        }
        switch (this) {
            case CONFIRMEE:
                return cible == EN_PREPARATION;
            case EN_PREPARATION:
                return cible == PRETE;
            case PRETE:
                return cible == RECUPEREE;
            default:
                return false;
        }
    }

    public boolean estTerminal() {
        return this == RECUPEREE || this == ANNULEE || this == EXPIREE;
    }
}
