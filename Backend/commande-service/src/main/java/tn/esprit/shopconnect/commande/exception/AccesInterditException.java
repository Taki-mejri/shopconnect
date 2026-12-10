package tn.esprit.shopconnect.commande.exception;

/** → 403 Forbidden : connecté, mais pas propriétaire de la ressource. */
public class AccesInterditException extends RuntimeException {

    public AccesInterditException(String message) {
        super(message);
    }
}
