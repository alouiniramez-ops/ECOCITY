package tn.ecofood.ecofood.service;

import tn.ecofood.ecofood.dao.OffreDAO;
import tn.ecofood.ecofood.dao.PanierDAO;
import tn.ecofood.ecofood.dao.ReservationDAO;
import tn.ecofood.ecofood.exception.AccesRefuseException;
import tn.ecofood.ecofood.exception.AnnulationImpossibleException;
import tn.ecofood.ecofood.exception.OffreInvalideException;
import tn.ecofood.ecofood.exception.PanierVideException;
import tn.ecofood.ecofood.exception.ReservationRefuseeException;
import tn.ecofood.ecofood.exception.StockInsuffisantException;
import tn.ecofood.ecofood.exception.TransitionInvalideException;
import tn.ecofood.ecofood.model.enums.StatutOffre;
import tn.ecofood.ecofood.model.enums.StatutReservation;
import tn.ecofood.ecofood.model.offre.OffreAlimentaire;
import tn.ecofood.ecofood.model.offre.OffreReservable;
import tn.ecofood.ecofood.model.reservation.LignePanier;
import tn.ecofood.ecofood.model.reservation.LigneReservation;
import tn.ecofood.ecofood.model.reservation.Panier;
import tn.ecofood.ecofood.model.reservation.Reservation;
import tn.ecofood.ecofood.model.utilisateur.Beneficiaire;
import tn.ecofood.ecofood.model.utilisateur.CommercantReservable;
import tn.ecofood.ecofood.model.utilisateur.Utilisateur;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.UUID;

/**
 * Service transactionnel : tout le cycle de vie d'une réservation.
 * Les méthodes suivent les diagrammes de séquence UC05 (confirmation),
 * UC06 (traitement par le commerçant) et UC07 (annulation).
 */
public class ReservationService {
    private PanierDAO panierDAO = new PanierDAO();
    private OffreDAO offreDAO = new OffreDAO();
    private ReservationDAO reservationDAO = new ReservationDAO();
    private NotificationService notifications = DataStore.getNotifications();

    // Ce qu'il faut défaire en cas de rollback
    private ArrayList<Reservation> reservationsEnregistrees = new ArrayList<Reservation>();
    private ArrayList<LignePanier> stocksDeduits = new ArrayList<LignePanier>();

    // ===================== UC05 : confirmation d'un panier =====================

    /**
     * Confirme le panier : une réservation par commerçant (RG14), stock déduit, prix figés (RG24).
     * Chaque refus annule toute la transaction : aucune réservation partielle (RG18).
     */
    public ArrayList<Reservation> confirmer(Beneficiaire b) throws ReservationRefuseeException {
        verifierRole(b);
        ouvrirTransaction();
        Panier panier = panierDAO.chargerPanier(b);
        if (panier.estVide()) {
            rollback();
            throw new PanierVideException("Votre panier est vide.");
        }
        ArrayList<LignePanier> lignes = panier.getLignes();

        // 1. Relire chaque offre : expirée, retirée ou non destinée au profil -> refus
        for (int i = 0; i < lignes.size(); i++) {
            OffreAlimentaire o = offreDAO.relire(lignes.get(i).getOffre().getId());
            if (o == null || !(o instanceof OffreReservable) || o.getStatut() == StatutOffre.RETIREE
                    || o.estExpiree() || !b.peutRecevoir(o)) {
                rollback();
                throw new OffreInvalideException("« " + lignes.get(i).getOffre().getTitre()
                        + " » n'est plus réservable (expirée, retirée ou non destinée à votre profil).");
            }
        }

        // 2. Une réservation par commerçant, puis déduction du stock
        ArrayList<CommercantReservable> commercants = regrouperParCommercant(lignes);
        ArrayList<Reservation> creees = new ArrayList<Reservation>();
        for (int c = 0; c < commercants.size(); c++) {
            CommercantReservable commercant = commercants.get(c);
            ArrayList<LignePanier> lignesDuCommercant = lignesDe(lignes, commercant);

            Reservation r = creerReservation(b, commercant, lignesDuCommercant);
            reservationDAO.enregistrer(r);
            reservationsEnregistrees.add(r);

            for (int i = 0; i < lignesDuCommercant.size(); i++) {
                LignePanier l = lignesDuCommercant.get(i);
                int lignesAffectees = offreDAO.decrementerStock(l.getOffre().getId(), l.getQuantite());
                if (lignesAffectees == 0) {
                    rollback();
                    throw new StockInsuffisantException("Stock insuffisant pour « " + l.getOffre().getTitre()
                            + " » : " + l.getOffre().getQuantiteDisponible() + " disponible(s).");
                }
                stocksDeduits.add(l);
            }
            creees.add(r);
        }

        panierDAO.viderPanier(b);
        commit();

        for (int i = 0; i < creees.size(); i++) {
            Reservation r = creees.get(i);
            notifications.notifier(b, "Réservation confirmée chez " + r.getCommercant().getNomAffiche()
                    + " (" + r.total() + " DT).");
            notifications.notifier(r.getCommercant(), "Nouvelle réservation de " + b.getNomAffiche() + ".");
        }
        return creees;
    }

    private void verifierRole(Beneficiaire b) throws ReservationRefuseeException {
        if (!b.estActif()) {
            throw new ReservationRefuseeException("Votre compte est inactif ou suspendu.");
        }
    }

    /** Liste des commerçants différents présents dans le panier (D02). */
    private ArrayList<CommercantReservable> regrouperParCommercant(ArrayList<LignePanier> lignes) {
        ArrayList<CommercantReservable> commercants = new ArrayList<CommercantReservable>();
        for (int i = 0; i < lignes.size(); i++) {
            CommercantReservable c = lignes.get(i).getOffre().getCommercant();
            if (!commercants.contains(c)) {
                commercants.add(c);
            }
        }
        return commercants;
    }

    /** Lignes du panier qui concernent un commerçant donné. */
    private ArrayList<LignePanier> lignesDe(ArrayList<LignePanier> lignes, CommercantReservable c) {
        ArrayList<LignePanier> resultat = new ArrayList<LignePanier>();
        for (int i = 0; i < lignes.size(); i++) {
            if (lignes.get(i).getOffre().getCommercant() == c) {
                resultat.add(lignes.get(i));
            }
        }
        return resultat;
    }

    /** Réservation CONFIRMEE, prix figés au moment de la confirmation (RG24). */
    private Reservation creerReservation(Beneficiaire b, CommercantReservable c, ArrayList<LignePanier> lignes) {
        Reservation r = new Reservation(b, c);
        for (int i = 0; i < lignes.size(); i++) {
            r.ajouterLigne(lignes.get(i).getOffre(), lignes.get(i).getQuantite());
        }
        return r;
    }

    // ===================== UC06 : traitement par le commerçant =====================

    /** Change le statut d'une réservation : suit le diagramme de séquence UC06. */
    public Reservation changerEtat(UUID reservationId, StatutReservation cible, CommercantReservable c)
            throws AccesRefuseException, TransitionInvalideException {
        Reservation r = reservationDAO.charger(reservationId);
        if (r == null) {
            throw new TransitionInvalideException("Réservation introuvable.");
        }
        verifierProprietaire(r, c);                                     // RG16

        StatutReservation actuel = r.getStatut();
        if (horsDelai(r) && !actuel.estTerminal()) {
            expirer(r);
            throw new TransitionInvalideException("La réservation a expiré : la fin de retrait est dépassée.");
        }
        if (!actuel.peutPasserA(cible)) {
            throw new TransitionInvalideException("Transition interdite : " + actuel + " -> " + cible + ".");
        }
        int lignesAffectees = reservationDAO.mettreAJourStatut(reservationId, cible, actuel);
        if (lignesAffectees == 0) {
            throw new TransitionInvalideException("La réservation a été modifiée entre-temps.");
        }
        if (cible == StatutReservation.RECUPEREE) {
            reservationDAO.enregistrerDateRecuperation(reservationId, LocalDateTime.now());
            mettreAJourStatistiques(r);                                 // RG20
        }
        notifierChangement(r);                                          // RG19
        return r;
    }

    public void demarrerPreparation(Reservation r, CommercantReservable c)
            throws AccesRefuseException, TransitionInvalideException {
        changerEtat(r.getId(), StatutReservation.EN_PREPARATION, c);
    }

    public void marquerPrete(Reservation r, CommercantReservable c)
            throws AccesRefuseException, TransitionInvalideException {
        changerEtat(r.getId(), StatutReservation.PRETE, c);
    }

    public void marquerRecuperee(Reservation r, CommercantReservable c)
            throws AccesRefuseException, TransitionInvalideException {
        changerEtat(r.getId(), StatutReservation.RECUPEREE, c);
    }

    // ===================== UC07 : annulation =====================

    public void annuler(Reservation r, Utilisateur par, String motif)
            throws AccesRefuseException, AnnulationImpossibleException {
        annuler(r.getId(), par, motif);
    }

    /** Annulation : suit le diagramme de séquence UC07 ; le stock n'est restitué que si l'offre est encore valide (D04). */
    public void annuler(UUID reservationId, Utilisateur par, String motif)
            throws AccesRefuseException, AnnulationImpossibleException {
        Reservation r = reservationDAO.charger(reservationId);
        if (r == null) {
            throw new AnnulationImpossibleException("Réservation introuvable.");
        }
        verifierProprietaire(r, par);
        if (!r.peutEtreAnnuleePar(par.getRole())) {                     // D07
            throw new AnnulationImpossibleException("Annulation impossible : la réservation est « "
                    + r.getStatut() + " ».");
        }
        if (motif == null || motif.trim().isEmpty()) {
            throw new AnnulationImpossibleException("Le motif d'annulation est obligatoire.");
        }

        ouvrirTransaction();
        int lignesAffectees = reservationDAO.mettreAJourStatut(reservationId, motif, par.getRole(), r.getStatut());
        if (lignesAffectees == 0) {
            rollback();
            throw new AnnulationImpossibleException("La réservation a déjà été modifiée.");
        }
        ArrayList<LigneReservation> lignes = r.getLignes();
        for (int i = 0; i < lignes.size(); i++) {
            OffreAlimentaire o = offreDAO.relire(lignes.get(i).getOffre().getId());
            if (o != null && encoreValide(o)) {
                offreDAO.incrementerStock(o.getId(), lignes.get(i).getQuantite());
            }
            // sinon : offre expirée ou retirée, le stock n'est pas restitué (D04)
        }
        commit();
        notifications.notifier(r.getBeneficiaire(), "Réservation chez " + r.getCommercant().getNomAffiche()
                + " annulée : " + motif);
        notifications.notifier(r.getCommercant(), "Réservation de " + r.getBeneficiaire().getNomAffiche()
                + " annulée : " + motif);
    }

    // ===================== Expiration =====================

    /** Passe en EXPIREE les réservations non terminales dont la fin de retrait est dépassée (RG21). */
    public void expirerReservations() {
        ArrayList<Reservation> reservations = DataStore.getReservations();
        for (int i = 0; i < reservations.size(); i++) {
            Reservation r = reservations.get(i);
            if (!r.estTerminale() && horsDelai(r)) {
                expirer(r);
            }
        }
    }

    private void expirer(Reservation r) {
        if (reservationDAO.mettreAJourStatut(r.getId(), StatutReservation.EXPIREE, r.getStatut()) == 1) {
            ArrayList<LigneReservation> lignes = r.getLignes();
            for (int i = 0; i < lignes.size(); i++) {
                if (encoreValide(lignes.get(i).getOffre())) {
                    offreDAO.incrementerStock(lignes.get(i).getOffre().getId(), lignes.get(i).getQuantite());
                }
            }
            notifications.notifier(r.getBeneficiaire(), "Votre réservation chez "
                    + r.getCommercant().getNomAffiche() + " a expiré.");
        }
    }

    // ===================== Outils =====================

    /** RG16 : seul le bénéficiaire ou le commerçant de la réservation peut agir dessus. */
    private void verifierProprietaire(Reservation r, Utilisateur u) throws AccesRefuseException {
        if (u != r.getBeneficiaire() && u != r.getCommercant()) {
            throw new AccesRefuseException("Accès refusé : cette réservation ne vous concerne pas.");
        }
    }

    /** Vrai si la fin de retrait de toutes les offres de la réservation est dépassée. */
    private boolean horsDelai(Reservation r) {
        LocalDateTime maintenant = LocalDateTime.now();
        ArrayList<LigneReservation> lignes = r.getLignes();
        for (int i = 0; i < lignes.size(); i++) {
            if (!maintenant.isAfter(lignes.get(i).getOffre().getFinRetrait())) {
                return false;
            }
        }
        return true;
    }

    /** Offre encore valide : ACTIVE ou EPUISEE, non expirée (D04). */
    private boolean encoreValide(OffreAlimentaire o) {
        return (o.getStatut() == StatutOffre.ACTIVE || o.getStatut() == StatutOffre.EPUISEE) && !o.estExpiree();
    }

    private void mettreAJourStatistiques(Reservation r) {
        int articles = 0;
        BigDecimal poids = BigDecimal.ZERO;
        ArrayList<LigneReservation> lignes = r.getLignes();
        for (int i = 0; i < lignes.size(); i++) {
            LigneReservation l = lignes.get(i);
            articles += l.getQuantite();
            if (l.getOffre().getProduit().poidsPour(l.getQuantite()).isPresent()) {
                poids = poids.add(l.getOffre().getProduit().poidsPour(l.getQuantite()).get());
            }
        }
        DataStore.getStatistiques().enregistrer(articles, poids, r.economieTotale());
    }

    private void notifierChangement(Reservation r) {
        String commerce = r.getCommercant().getNomAffiche();
        String message;
        switch (r.getStatut()) {
            case EN_PREPARATION:
                message = "Votre réservation chez " + commerce + " est en préparation.";
                break;
            case PRETE:
                message = "Votre réservation chez " + commerce + " est prête à récupérer.";
                break;
            case RECUPEREE:
                message = "Récupération confirmée chez " + commerce + ". Merci pour votre geste anti-gaspillage !";
                break;
            default:
                message = "Votre réservation est passée au statut " + r.getStatut() + ".";
        }
        notifications.notifier(r.getBeneficiaire(), message);
    }

    // ===================== Transaction =====================

    private void ouvrirTransaction() {
        reservationsEnregistrees.clear();
        stocksDeduits.clear();
    }

    private void commit() {
        reservationsEnregistrees.clear();
        stocksDeduits.clear();
    }

    /** Défait tout ce qui a été fait depuis ouvrirTransaction() : stock remis, réservations supprimées. */
    private void rollback() {
        for (int i = 0; i < stocksDeduits.size(); i++) {
            LignePanier l = stocksDeduits.get(i);
            offreDAO.incrementerStock(l.getOffre().getId(), l.getQuantite());
        }
        for (int i = 0; i < reservationsEnregistrees.size(); i++) {
            reservationDAO.supprimer(reservationsEnregistrees.get(i));
        }
        reservationsEnregistrees.clear();
        stocksDeduits.clear();
    }
}
