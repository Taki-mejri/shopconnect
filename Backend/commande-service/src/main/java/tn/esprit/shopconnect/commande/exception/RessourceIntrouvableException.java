package tn.esprit.shopconnect.commande.exception;

/** → 404 Not Found */
public class RessourceIntrouvableException extends RuntimeException {

    public RessourceIntrouvableException(String message) {
        super(message);
    }
}
