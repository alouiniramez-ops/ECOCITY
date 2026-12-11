package tn.ecofood.ecofood.model.utilisateur;

import tn.ecofood.ecofood.model.offre.OffreAlimentaire;
import tn.ecofood.ecofood.model.reservation.Panier;
import tn.ecofood.ecofood.model.reservation.Reservation;

import java.util.ArrayList;

/** Acheteur : factorise le panier et les réservations de Client et AssociationCaritative. */
public abstract class Beneficiaire extends Utilisateur {
    private Panier panier;                                     // composition 1..1
    private ArrayList<Reservation> reservations;

    public Beneficiaire(String email, String motDePasseHash, String telephone, Localisation localisation) {
        super(email, motDePasseHash, telephone, localisation);
        this.panier = new Panier();
        this.reservations = new ArrayList<Reservation>();
    }

    /** Polymorphisme : un client et une association ne voient pas les mêmes offres (RG04). */
    public abstract boolean peutRecevoir(OffreAlimentaire offre);

    public Panier getPanier() {
        return panier;
    }

    /** Retourne une copie de la liste : la liste d'origine reste protégée (encapsulation). */
    public ArrayList<Reservation> getReservations() {
        return new ArrayList<Reservation>(reservations);
    }

    public void ajouterReservation(Reservation r) {
        reservations.add(r);
    }

    public void retirerReservation(Reservation r) {
        reservations.remove(r);
    }
}
