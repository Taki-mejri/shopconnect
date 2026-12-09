package tn.esprit.shopconnect.livraison.dto;

import java.time.LocalDateTime;

public record SuiviResponse(Long id, LocalDateTime date, String etape, String commentaire) {
}
