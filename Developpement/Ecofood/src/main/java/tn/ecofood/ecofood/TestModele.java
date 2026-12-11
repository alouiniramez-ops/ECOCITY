package tn.ecofood.ecofood;

import tn.ecofood.ecofood.model.enums.CategorieProduit;
import tn.ecofood.ecofood.model.enums.PublicCible;
import tn.ecofood.ecofood.model.enums.StatutReservation;
import tn.ecofood.ecofood.model.offre.*;
import tn.ecofood.ecofood.model.reservation.Reservation;
import tn.ecofood.ecofood.model.utilisateur.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;

/** Test du modèle en console, sans JavaFX. Clic droit -> Run 'TestModele.main()'. */
public class TestModele {
    public static void main(String[] args) {
        Localisation loc = new Localisation("Tunis", "Tunis", "Lafayette", "12 rue de Marseille");
        Administrateur admin = new Administrateur("admin@ecofood.tn", "hash", "70000000");

        Boulangerie boulangerie = new Boulangerie("boul@ecofood.tn", "hash", "71000000", loc,
                "Boulangerie El Amen", LocalTime.of(6, 0), LocalTime.of(20, 0));
        GrandeSurface carrefour = new GrandeSurface("gs@ecofood.tn", "hash", "72000000", loc,
                "Super Marché Centre", LocalTime.of(8, 0), LocalTime.of(22, 0));
        admin.autoriser(boulangerie);
        admin.autoriser(carrefour);

        ProduitAlimentaire pain = new ProduitAlimentaire("Baguette", CategorieProduit.PAIN, new BigDecimal("0.25"));
        ProduitAlimentaire yaourt = new ProduitAlimentaire("Yaourt", CategorieProduit.PRODUITS_LAITIERS, new BigDecimal("0.125"));

        LocalDateTime maintenant = LocalDateTime.now();
        OffrePromotionReservable promoPain = new OffrePromotionReservable("Baguettes du jour", "Invendus",
                pain, boulangerie, new BigDecimal("0.400"), new BigDecimal("0.200"), 10,
                maintenant, maintenant.plusHours(5), PublicCible.TOUS);
        OffreDon donPain = new OffreDon("Don de pains", "Pour associations", pain, boulangerie,
                new BigDecimal("0.400"), 20, maintenant, maintenant.plusHours(5), PublicCible.ASSOCIATION);
        PromotionGrandeSurface promoYaourt = new PromotionGrandeSurface("Yaourts -30%", "Date courte",
                yaourt, carrefour, new BigDecimal("1.000"), new BigDecimal("30"), 50, maintenant.plusDays(2));

        boulangerie.publier(promoPain);
        boulangerie.publier(donPain);
        carrefour.publier(promoYaourt);

        // Polymorphisme : une seule liste de type parent, plusieurs comportements
        ArrayList<OffreAlimentaire> catalogue = new ArrayList<OffreAlimentaire>();
        catalogue.add(promoPain);
        catalogue.add(donPain);
        catalogue.add(promoYaourt);
        System.out.println("=== Catalogue complet ===");
        for (int i = 0; i < catalogue.size(); i++) {
            OffreAlimentaire o = catalogue.get(i);
            System.out.println(o.getClass().getSimpleName() + " : " + o.getTitre()
                    + " -> prix final " + o.getPrixFinal() + " DT");
        }

        Client client = new Client("ali@mail.tn", "hash", "20000000", loc, "Ben Salah", "Ali");
        AssociationCaritative asso = new AssociationCaritative("asso@mail.tn", "hash", "21000000", loc,
                "Croissant Solidaire", "ASSO-123", "Mme Amira");

        System.out.println("\n=== Vu par le client ===");
        for (int i = 0; i < catalogue.size(); i++) {
            if (client.peutRecevoir(catalogue.get(i))) {
                System.out.println(" - " + catalogue.get(i));
            }
        }
        System.out.println("\n=== Vu par l'association ===");
        for (int i = 0; i < catalogue.size(); i++) {
            if (asso.peutRecevoir(catalogue.get(i))) {
                System.out.println(" - " + catalogue.get(i));
            }
        }

        // Panier + réservation (le service fera ça automatiquement à l'étape suivante)
        client.getPanier().ajouter(promoPain, 3);
        System.out.println("\nTotal panier client : " + client.getPanier().total() + " DT");

        Reservation r = new Reservation(client, boulangerie);
        promoPain.reserver(3);
        r.ajouterLigne(promoPain, 3);
        System.out.println("Stock restant baguettes : " + promoPain.getQuantiteDisponible());

        r.changerStatut(StatutReservation.EN_PREPARATION);
        r.changerStatut(StatutReservation.PRETE);
        r.changerStatut(StatutReservation.RECUPEREE);
        System.out.println("Statut final : " + r.getStatut() + " | économie : " + r.economieTotale() + " DT");

        try {
            r.changerStatut(StatutReservation.CONFIRMEE);
        } catch (IllegalStateException e) {
            System.out.println("Transition refusée comme prévu : " + e.getMessage());
        }
    }
}
