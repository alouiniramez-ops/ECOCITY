package tn.ecofood.ecofood.model.utilisateur;

import tn.ecofood.ecofood.model.offre.OffreAlimentaire;
import tn.ecofood.ecofood.model.offre.OffreReservable;
import tn.ecofood.ecofood.model.reservation.Reservation;

import java.time.LocalTime;
import java.util.ArrayList;

/** Commerce dont les offres se réservent (niveau 3 de l'héritage). */
public abstract class CommercantReservable extends Commercant {
    private ArrayList<Reservation> reservationsRecues;

    public CommercantReservable(String email, String motDePasseHash, String telephone, Localisation localisation,
                                String nomEtablissement, LocalTime ouverture, LocalTime fermeture) {
        super(email, motDePasseHash, telephone, localisation, nomEtablissement, ouverture, fermeture);
        this.reservationsRecues = new ArrayList<Reservation>();
    }

    /** RG10 : un commerce réservable publie des offres réservables (dons, offres anti-gaspillage). */
    @Override
    public boolean peutPublier(OffreAlimentaire offre) {
        return offre instanceof OffreReservable;
    }

    public void ajouterReservation(Reservation r) {
        reservationsRecues.add(r);
    }

    public void retirerReservation(Reservation r) {
        reservationsRecues.remove(r);
    }

    public ArrayList<Reservation> getReservationsRecues() {
        return new ArrayList<Reservation>(reservationsRecues);
    }
}
