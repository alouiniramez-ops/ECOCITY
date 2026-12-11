package tn.ecofood.ecofood.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/** Hachage des mots de passe en SHA-256 : ils ne sont jamais stockés en clair (NF3). */
public final class PasswordUtil {

    private PasswordUtil() {
    }

    public static String hacher(String motDePasse) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] octets = md.digest(motDePasse.getBytes(StandardCharsets.UTF_8));
            String resultat = "";
            for (int i = 0; i < octets.length; i++) {
                resultat += String.format("%02x", octets[i]);    // chaque octet en 2 caractères hexadécimaux
            }
            return resultat;
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 indisponible", e);
        }
    }
}
