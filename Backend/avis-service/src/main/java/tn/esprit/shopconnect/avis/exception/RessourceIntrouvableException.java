package tn.esprit.shopconnect.avis.exception;

/** → 404 Not Found */
public class RessourceIntrouvableException extends RuntimeException {

    public RessourceIntrouvableException(String message) {
        super(message);
    }
}
