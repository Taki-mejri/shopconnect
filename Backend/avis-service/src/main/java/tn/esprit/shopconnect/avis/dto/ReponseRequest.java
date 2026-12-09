package tn.esprit.shopconnect.avis.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ReponseRequest(
        @NotBlank(message = "le message est obligatoire")
        @Size(max = 1000, message = "1000 caractères maximum") String message) {
}
