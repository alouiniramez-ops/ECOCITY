package Offres;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import Enums.PublicCible;

public class OffreDon extends OffreReservable {

	    public OffreDon(String titre, String description, ProduitsAlimentaires produit, CommercantReservable commercant,
	                    BigDecimal valeurInitiale, int quantite, LocalDateTime debutRetrait, LocalDateTime finRetrait,
	                    PublicCible publicCible) {
	        super(titre, description, produit, commercant, valeurInitiale, BigDecimal.ZERO,
	              quantite, debutRetrait, finRetrait, publicCible);
	    }

	    /** Un don est toujours gratuit. */
	    @Override
	    public BigDecimal getPrixFinal() { return BigDecimal.ZERO; }
}
