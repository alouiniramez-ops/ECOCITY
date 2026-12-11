package tn.ecofood.ecofood.model.reservation;

import tn.ecofood.ecofood.model.enums.RoleUtilisateur;
import tn.ecofood.ecofood.model.enums.StatutReservation;
import tn.ecofood.ecofood.model.offre.OffreReservable;
import tn.ecofood.ecofood.model.utilisateur.Beneficiaire;
import tn.ecofood.ecofood.model.utilisateur.CommercantReservable;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.UUID;

/** Réservation auprès d'un seul commerçant (RG4). */
public class Reservation {
    private UUID id;
    private LocalDateTime dateCreation;
    private StatutReservation statut;
    private LocalDateTime dateRecuperation;
    private String motifAnnulation;
    private RoleUtilisateur annuleePar;
    private Beneficiaire beneficiaire;
    private CommercantReservable commercant;
    private ArrayList<LigneReservation> lignes;          // composition 1..*

    public Reservation(Beneficiaire beneficiaire, CommercantReservable commercant) {
        this.id = UUID.randomUUID();
        this.dateCreation = LocalDateTime.now();
        this.statut = StatutReservation.CONFIRMEE;
        this.beneficiaire = beneficiaire;
        this.commercant = commercant;
        this.lignes = new ArrayList<LigneReservation>();
    }

    /** Ajoute une ligne en figeant le prix actuel de l'offre. */
    public void ajouterLigne(OffreReservable offre, int quantite) {
        if (offre.getCommercant() != commercant) {
            throw new IllegalArgumentException("L'offre n'appartient pas à ce commerçant");
        }
        lignes.add(new LigneReservation(offre, quantite));
    }

    public BigDecimal total() {
        BigDecimal total = BigDecimal.ZERO;
        for (int i = 0; i < lignes.size(); i++) {
            total = total.add(lignes.get(i).sousTotal());
        }
        return total;
    }

    public BigDecimal economieTotale() {
        BigDecimal economie = BigDecimal.ZERO;
        for (int i = 0; i < lignes.size(); i++) {
            economie = economie.add(lignes.get(i).economie());
        }
        return economie;
    }

    /** Encapsulation : seules les transitions autorisées sont acceptées (RG6). */
    public void changerStatut(StatutReservation nouveau) {
        if (!statut.peutPasserA(nouveau)) {
            throw new IllegalStateException("Transition interdite : " + statut + " -> " + nouveau);
        }
        statut = nouveau;
    }

    /** Date de remise effective des produits (statut RECUPEREE). */
    public void enregistrerDateRecuperation(LocalDateTime date) {
        if (statut != StatutReservation.RECUPEREE) {
            throw new IllegalStateException("La réservation n'est pas récupérée");
        }
        this.dateRecuperation = date;
    }

    /** Annulation : le motif est obligatoire (D07). */
    public void annuler(String motif, RoleUtilisateur par) {
        if (motif == null || motif.trim().isEmpty()) {
            throw new IllegalArgumentException("Le motif d'annulation est obligatoire");
        }
        changerStatut(StatutReservation.ANNULEE);
        this.motifAnnulation = motif;
        this.annuleePar = par;
    }

    public boolean estTerminale() { return statut.estTerminal(); }

    /** Le bénéficiaire peut annuler tant que la réservation est CONFIRMEE (D07). */
    public boolean peutEtreAnnulee() { return statut == StatutReservation.CONFIRMEE; }

    /** Le commerçant propriétaire peut refuser ou annuler jusqu'à PRETE (D07). */
    public boolean peutEtreAnnuleePar(RoleUtilisateur role) {
        if (role == RoleUtilisateur.COMMERCANT) {
            return statut == StatutReservation.CONFIRMEE || statut == StatutReservation.EN_PREPARATION
                    || statut == StatutReservation.PRETE;
        }
        return peutEtreAnnulee();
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
