package tn.esprit.shopconnect.avis.document;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Collection 2 (sous-document imbriqué dans Avis) : la réponse du vendeur.
 * Pas de @Document : elle n'existe pas sans son avis.
 */
public class ReponseAvis {

    private String id = UUID.randomUUID().toString();

    private Long boutiqueId;

    private String message;

    private LocalDateTime dateReponse = LocalDateTime.now();

    public ReponseAvis() {
    }

    public ReponseAvis(Long boutiqueId, String message) {
        this.boutiqueId = boutiqueId;
        this.message = message;
    }

    public String getId() {
        return id;
    }

    public Long getBoutiqueId() {
        return boutiqueId;
    }

    public String getMessage() {
        return message;
    }

    public LocalDateTime getDateReponse() {
        return dateReponse;
    }
}
