package tn.ecofood.ecofood.service;

import tn.ecofood.ecofood.model.enums.CategorieProduit;
import tn.ecofood.ecofood.model.enums.PublicCible;
import tn.ecofood.ecofood.model.enums.TypeOffre;

import java.math.BigDecimal;

/**
 * Données saisies dans le formulaire de publication (UC02).
 * prixReduitOuTaux = prix réduit (DT) pour une offre anti-gaspillage,
 * taux de réduction (%) pour une promotion de grande surface.
 */
public class DonneesOffre {
    private TypeOffre type;
    private String titre;
    private String description;
    private String nomProduit;
    private CategorieProduit categorie;
    private BigDecimal poidsUnitaireKg;
    private BigDecimal prixInitial;
    private BigDecimal prixReduitOuTaux;
    private int quantite;
    private long dureeHeures;
    private PublicCible publicCible;

    public DonneesOffre(TypeOffre type, String titre, String description, String nomProduit,
                        CategorieProduit categorie, BigDecimal poidsUnitaireKg, BigDecimal prixInitial,
                        BigDecimal prixReduitOuTaux, int quantite, long dureeHeures, PublicCible publicCible) {
        this.type = type;
        this.titre = titre;
        this.description = description;
        this.nomProduit = nomProduit;
        this.categorie = categorie;
        this.poidsUnitaireKg = poidsUnitaireKg;
        this.prixInitial = prixInitial;
        this.prixReduitOuTaux = prixReduitOuTaux;
        this.quantite = quantite;
        this.dureeHeures = dureeHeures;
        this.publicCible = publicCible;
    }

    public TypeOffre getType() { return type; }
    public String getTitre() { return titre; }
    public String getDescription() { return description; }
    public String getNomProduit() { return nomProduit; }
    public CategorieProduit getCategorie() { return categorie; }
    public BigDecimal getPoidsUnitaireKg() { return poidsUnitaireKg; }
    public BigDecimal getPrixInitial() { return prixInitial; }
    public BigDecimal getPrixReduitOuTaux() { return prixReduitOuTaux; }
    public int getQuantite() { return quantite; }
    public long getDureeHeures() { return dureeHeures; }
    public PublicCible getPublicCible() { return publicCible; }
}
