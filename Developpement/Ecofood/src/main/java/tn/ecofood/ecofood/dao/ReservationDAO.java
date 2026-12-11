package tn.ecofood.ecofood.dao;

import tn.ecofood.ecofood.model.enums.RoleUtilisateur;
import tn.ecofood.ecofood.model.enums.StatutReservation;
import tn.ecofood.ecofood.model.reservation.Reservation;
import tn.ecofood.ecofood.service.DataStore;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.UUID;

/** Accès aux réservations (stockage en mémoire). */
public class ReservationDAO {

    /** Charge une réservation par son identifiant ; null si elle n'existe pas. */
    public Reservation charger(UUID reservationId) {
        ArrayList<Reservation> reservations = DataStore.getReservations();
        for (int i = 0; i < reservations.size(); i++) {
            if (reservations.get(i).getId().equals(reservationId)) {
                return reservations.get(i);
            }
        }
        return null;
    }

    /** Enregistre la réservation et ses lignes, et la rattache au bénéficiaire et au commerçant. */
    public void enregistrer(Reservation r) {
        DataStore.ajouterReservation(r);
        r.getBeneficiaire().ajouterReservation(r);
        r.getCommercant().ajouterReservation(r);
    }

    /** Annule un enregistrement (utilisé par le rollback d'une transaction). */
    public void supprimer(Reservation r) {
        DataStore.retirerReservation(r);
        r.getBeneficiaire().retirerReservation(r);
        r.getCommercant().retirerReservation(r);
    }

    /**
     * Change le statut seulement si le statut actuel est celui attendu
     * (protège contre une modification faite entre-temps).
     * @return 1 si la réservation a été modifiée, 0 sinon (lignes affectées).
     */
    public int mettreAJourStatut(UUID reservationId, StatutReservation cible, StatutReservation attendu) {
        Reservation r = charger(reservationId);
        if (r == null || r.getStatut() != attendu) {
            return 0;
        }
        r.changerStatut(cible);
        return 1;
    }

    /** Annulation : statut ANNULEE avec motif et auteur, seulement si le statut attendu n'a pas changé. */
    public int mettreAJourStatut(UUID reservationId, String motif, RoleUtilisateur par, StatutReservation attendu) {
        Reservation r = charger(reservationId);
        if (r == null || r.getStatut() != attendu) {
            return 0;
        }
        r.annuler(motif, par);
        return 1;
    }

    public void enregistrerDateRecuperation(UUID reservationId, LocalDateTime date) {
        Reservation r = charger(reservationId);
        if (r != null) {
            r.enregistrerDateRecuperation(date);
        }
    }
}
