package tn.esprit.shopconnect.livraison.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import feign.FeignException;
import tn.esprit.shopconnect.livraison.exception.AccesInterditException;
import tn.esprit.shopconnect.livraison.exception.ConflitException;
import tn.esprit.shopconnect.livraison.exception.RessourceIntrouvableException;
import tn.esprit.shopconnect.livraison.exception.ServiceIndisponibleException;

/**
 * Utilisé par les fallbacks Feign (circuit breaker).
 * Si le service appelé a répondu une erreur "métier" (404, 409...), on la renvoie
 * telle quelle à l'utilisateur, avec son message. S'il ne répond pas du tout
 * (arrêté, trop lent, circuit ouvert), on répond 503.
 */
public final class FeignErreurs {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private FeignErreurs() {
    }

    public static RuntimeException traduire(Throwable cause, String service) {
        if (cause instanceof FeignException erreur && erreur.status() > 0) {
            String message = extraireMessage(erreur);
            int statut = erreur.status();
            if (statut == 404) {
                return new RessourceIntrouvableException(message != null ? message : "Introuvable dans " + service);
            }
            if (statut == 400 || statut == 409) {
                return new ConflitException(message != null ? message : service + " a refusé la demande");
            }
            if (statut == 401 || statut == 403) {
                return new AccesInterditException(message != null ? message : "Accès refusé par " + service);
            }
        }
        return new ServiceIndisponibleException(service + " ne répond pas, réessayez plus tard");
    }

    /** Lit le champ "message" de la réponse d'erreur JSON du service appelé. */
    private static String extraireMessage(FeignException erreur) {
        try {
            String corps = erreur.contentUTF8();
            if (corps == null || corps.isBlank()) {
                return null;
            }
            JsonNode json = MAPPER.readTree(corps);
            return json.hasNonNull("message") ? json.get("message").asText() : null;
        } catch (Exception e) {
            return null;
        }
    }
}
