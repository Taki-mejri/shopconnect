package tn.esprit.shopconnect.produit.dto;

import jakarta.validation.constraints.NotBlank;

public record CategorieRequest(
        @NotBlank(message = "le nom est obligatoire") String nom,
        String description) {
}
