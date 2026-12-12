package tn.ecofood.ecofood.model.offre;

import tn.ecofood.ecofood.model.enums.CategorieProduit;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

public class ProduitAlimentaire {
    private final UUID id;
    private String nom;
    private CategorieProduit categorie;
    private BigDecimal poidsUnitaireKg;   // peut être null

    public ProduitAlimentaire(String nom, CategorieProduit categorie, BigDecimal poidsUnitaireKg) {
        this.id = UUID.randomUUID();
        this.nom = nom;
        this.categorie = categorie;
        this.poidsUnitaireKg = poidsUnitaireKg;
    }

    /** Poids total pour une quantité ; vide si le poids unitaire n'est pas renseigné [0..1]. */
    public Optional<BigDecimal> poidsPour(int quantite) {
        if (poidsUnitaireKg == null) return Optional.empty();
        return Optional.of(poidsUnitaireKg.multiply(BigDecimal.valueOf(quantite)));
    }

    public UUID getId() { return id; }
    public String getNom() { return nom; }
    public CategorieProduit getCategorie() { return categorie; }
    public BigDecimal getPoidsUnitaireKg() { return poidsUnitaireKg; }
}
