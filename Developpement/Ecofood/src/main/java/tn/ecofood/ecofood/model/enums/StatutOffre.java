package tn.ecofood.ecofood.model.enums;

/** Cycle de vie d'une OffreAlimentaire. */
public enum StatutOffre {
    ACTIVE,    // visible et réservable
    EPUISEE,   // quantité disponible = 0
    EXPIREE,   // date limite dépassée
    RETIREE    // retirée par le commerçant
}
