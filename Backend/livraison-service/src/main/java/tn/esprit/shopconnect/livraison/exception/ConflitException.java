package tn.esprit.shopconnect.livraison.exception;

/** → 409 Conflict : la demande contredit l'état actuel (stock insuffisant, nom déjà pris...). */
public class ConflitException extends RuntimeException {

    public ConflitException(String message) {
        super(message);
    }
}
