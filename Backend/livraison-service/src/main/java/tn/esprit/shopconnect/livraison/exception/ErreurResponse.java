package tn.esprit.shopconnect.livraison.exception;

import java.time.LocalDateTime;

/** Format unique des erreurs renvoyées par l'API. */
public record ErreurResponse(
        LocalDateTime date,
        int statut,
        String erreur,
        String message,
        String chemin) {
}
