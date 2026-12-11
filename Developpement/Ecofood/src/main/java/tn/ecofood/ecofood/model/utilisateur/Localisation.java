package tn.ecofood.ecofood.model.utilisateur;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/** Adresse d'un utilisateur (composition avec Utilisateur). */
public class Localisation {
    private String gouvernorat;
    private String ville;
    private String zone;
    private String adresse;

    public Localisation(String gouvernorat, String ville, String zone, String adresse) {
        this.gouvernorat = gouvernorat;
        this.ville = ville;
        this.zone = zone;
        this.adresse = adresse;
    }

    public String adresseComplete() {
        return adresse + ", " + zone + ", " + ville + ", " + gouvernorat;
    }

    public String urlGoogleMaps() {
        return "https://www.google.com/maps/search/?api=1&query="
                + URLEncoder.encode(adresseComplete(), StandardCharsets.UTF_8);
    }

    public String getGouvernorat() { return gouvernorat; }
    public String getVille() { return ville; }
    public String getZone() { return zone; }
    public String getAdresse() { return adresse; }

    @Override
    public String toString() { return adresseComplete(); }
}
