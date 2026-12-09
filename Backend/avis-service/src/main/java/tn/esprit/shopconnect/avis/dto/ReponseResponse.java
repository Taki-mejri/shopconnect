package tn.esprit.shopconnect.avis.dto;

import java.time.LocalDateTime;

public record ReponseResponse(String id, String message, LocalDateTime dateReponse) {
}
