package tn.esprit.shopconnect.avis.dto;

/** Résultat de l'agrégation MongoDB : note moyenne et nombre d'avis d'un produit. */
public record MoyenneResponse(Long produitId, double moyenne, long nombreAvis) {
}
