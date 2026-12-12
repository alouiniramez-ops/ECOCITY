package tn.ecofood.ecofood.model.reservation;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import tn.ecofood.ecofood.model.enums.RoleUtilisateur;
import tn.ecofood.ecofood.model.enums.StatutReservation;
import tn.ecofood.ecofood.exception.AnnulationImpossibleException;
import tn.ecofood.ecofood.exception.TransitionInvalideException;
import tn.ecofood.ecofood.model.utilisateur.Beneficiaire;
import tn.ecofood.ecofood.model.utilisateur.CommercantReservable;

public class Reservation {
    private final UUID id;
    private final LocalDateTime dateCreation;
    private StatutReservation statut;
    private LocalDateTime dateRecuperation;
    private String motifAnnulation;
    private RoleUtilisateur annuleePar;
    private final Beneficiaire beneficiaire;
    private final CommercantReservable commercant;
    private final ArrayList<LigneReservation> lignes = new ArrayList<LigneReservation>();

    public Reservation(Beneficiaire beneficiaire, CommercantReservable commercant, List<LignePanier> lignesPanier) {
        if (beneficiaire == null || commercant == null) {
            throw new IllegalArgumentException("Bénéficiaire et commerçant obligatoires");
        }
        if (lignesPanier == null || lignesPanier.isEmpty()) {
            throw new IllegalArgumentException("Une réservation contient au moins une ligne");
        }
        this.id = UUID.randomUUID();
        this.dateCreation = LocalDateTime.now();
        this.statut = StatutReservation.CONFIRMEE;
        this.beneficiaire = beneficiaire;
        this.commercant = commercant;
        for (LignePanier lp : lignesPanier) {
            if (lp.getOffre().getCommercant() != commercant) {
                throw new IllegalArgumentException("Toutes les lignes doivent concerner le même commerçant");
            }
            lignes.add(new LigneReservation(lp.getOffre(), lp.getQuantite()));
        }
    }

    public void changerStatut(StatutReservation cible) throws TransitionInvalideException {
        if (cible == null) {
            throw new TransitionInvalideException("Statut cible manquant");
        }
        if (!statut.peutPasserA(cible)) {
            throw new TransitionInvalideException(
                    "Transition interdite : " + libelle(statut) + " → " + libelle(cible));
        }
        this.statut = cible;
        if (cible == StatutReservation.RECUPEREE) {
            this.dateRecuperation = LocalDateTime.now();
        }
    }

    public void annuler(String motif, RoleUtilisateur par) throws AnnulationImpossibleException {
        if (!peutEtreAnnulee()) {
            throw new AnnulationImpossibleException(
                    "Impossible d'annuler une réservation au statut " + libelle(statut));
        }
        if (motif == null || motif.isBlank()) {
            throw new AnnulationImpossibleException("Veuillez indiquer un motif d'annulation");
        }
        try {
            changerStatut(StatutReservation.ANNULEE);
        } catch (TransitionInvalideException e) {
            throw new AnnulationImpossibleException(e.getMessage());
        }
        this.motifAnnulation = motif.trim();
        this.annuleePar = par;
    }

    public boolean peutEtreAnnulee() {
        return statut.peutPasserA(StatutReservation.ANNULEE);
    }

    public boolean estTerminale() {
        return statut.estTerminal();
    }

    public BigDecimal total() {
        BigDecimal total = BigDecimal.ZERO;
        for (LigneReservation l : lignes) {
            total = total.add(l.sousTotal());
        }
        return total;
    }

    public BigDecimal economieTotale() {
        BigDecimal total = BigDecimal.ZERO;
        for (LigneReservation l : lignes) {
            total = total.add(l.economie());
        }
        return total;
    }

    public static String libelle(StatutReservation s) {
        switch (s) {
            case CONFIRMEE:      return "Confirmée";
            case EN_PREPARATION: return "En préparation";
            case PRETE:          return "Prête à récupérer";
            case RECUPEREE:      return "Récupérée";
            case ANNULEE:        return "Annulée";
            case EXPIREE:        return "Expirée";
            default:             return s.name();
        }
    }

    public UUID getId() { return id; }
    public LocalDateTime getDateCreation() { return dateCreation; }
    public StatutReservation getStatut() { return statut; }
    public LocalDateTime getDateRecuperation() { return dateRecuperation; }
    public String getMotifAnnulation() { return motifAnnulation; }
    public RoleUtilisateur getAnnuleePar() { return annuleePar; }
    public Beneficiaire getBeneficiaire() { return beneficiaire; }
    public CommercantReservable getCommercant() { return commercant; }
    public ArrayList<LigneReservation> getLignes() { return new ArrayList<LigneReservation>(lignes); }
}
