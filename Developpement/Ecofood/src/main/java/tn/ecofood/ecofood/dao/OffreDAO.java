package tn.ecofood.ecofood.dao;

import tn.ecofood.ecofood.model.offre.OffreAlimentaire;
import tn.ecofood.ecofood.model.offre.OffreReservable;
import tn.ecofood.ecofood.service.DataStore;

import java.util.ArrayList;
import java.util.UUID;

/** Accès aux offres (stockage en mémoire, D01). */
public class OffreDAO {

    public ArrayList<OffreAlimentaire> trouverToutes() {
        return DataStore.getOffres();
    }

    /** Relit l'offre et son stock actuel ; null si elle n'existe pas. */
    public OffreAlimentaire relire(UUID offreId) {
        ArrayList<OffreAlimentaire> offres = DataStore.getOffres();
        for (int i = 0; i < offres.size(); i++) {
            if (offres.get(i).getId().equals(offreId)) {
                return offres.get(i);
            }
        }
        return null;
    }

    /** Enregistre une nouvelle offre (statut ACTIVE) et retourne son identifiant. */
    public UUID enregistrer(OffreAlimentaire offre) {
        DataStore.ajouterOffre(offre);
        return offre.getId();
    }

    /**
     * Décrémente le stock seulement si stock >= q et si l'offre est réservable.
     * @return 1 si le stock a été modifié, 0 sinon (lignes affectées).
     */
    public int decrementerStock(UUID offreId, int q) {
        OffreAlimentaire offre = relire(offreId);
        if (offre instanceof OffreReservable) {
            OffreReservable reservable = (OffreReservable) offre;        // transtypage explicite
            if (reservable.peutEtreReservee(q)) {
                reservable.reserver(q);
                return 1;
            }
        }
        return 0;
    }

    /** Remet q unités dans le stock (sans dépasser la quantité initiale). */
    public int incrementerStock(UUID offreId, int q) {
        OffreAlimentaire offre = relire(offreId);
        if (offre instanceof OffreReservable) {
            ((OffreReservable) offre).libererQuantite(q);
            return 1;
        }
        return 0;
    }
}
