package Offres;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import Enums.CategorieProduit;

public class ProduitsAlimentaires {
	
	private final UUID id;
    private final String nom;
    private final CategorieProduit categorie;
    private final BigDecimal poidsUnitaireKg;

    public ProduitsAlimentaires(String nom, CategorieProduit categorie, BigDecimal poidsUnitaireKg) {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom du produit est obligatoire");
        }
        if (poidsUnitaireKg != null && poidsUnitaireKg.signum() < 0) {
            throw new IllegalArgumentException("Le poids ne peut pas être négatif");
        }

        this.id = UUID.randomUUID();
        this.nom = nom.trim();
        this.categorie = Objects.requireNonNull(categorie, "categorie");
        this.poidsUnitaireKg = poidsUnitaireKg;
    }
    /** Renvoie le poids total, ou une valeur vide si le poids unitaire est inconnu. */
    public Optional<BigDecimal> poidsPour(int quantite) {
        if (quantite < 0) {
            throw new IllegalArgumentException("La quantité ne peut pas être négative");
        }
        if (poidsUnitaireKg == null) {
            return Optional.empty();
        }
        return Optional.of(poidsUnitaireKg.multiply(BigDecimal.valueOf(quantite)));
    }

    public UUID getId() { return id; }
    public String getNom() { return nom; }
    public CategorieProduit getCategorie() { return categorie; }
    public BigDecimal getPoidsUnitaireKg() { return poidsUnitaireKg; }

}
