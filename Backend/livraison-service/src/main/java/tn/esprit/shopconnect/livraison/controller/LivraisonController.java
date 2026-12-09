package tn.esprit.shopconnect.livraison.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import tn.esprit.shopconnect.livraison.config.UtilisateurConnecte;
import tn.esprit.shopconnect.livraison.dto.LivraisonResponse;
import tn.esprit.shopconnect.livraison.dto.StatutRequest;
import tn.esprit.shopconnect.livraison.dto.SuiviRequest;
import tn.esprit.shopconnect.livraison.dto.SuiviResponse;
import tn.esprit.shopconnect.livraison.service.LivraisonService;
import tn.esprit.shopconnect.livraison.service.LivraisonService.Utilisateur;

/** La livraison est créée automatiquement quand le paiement est validé ("paiement.valide"). */
@RestController
@RequestMapping("/api/livraisons")
@Tag(name = "Livraisons", description = "Expédition et suivi des colis")
@PreAuthorize("hasAnyRole('CLIENT', 'VENDEUR', 'ADMIN')")
public class LivraisonController {

    private final LivraisonService livraisonService;

    public LivraisonController(LivraisonService livraisonService) {
        this.livraisonService = livraisonService;
    }

    @Operation(summary = "Lister : client = les siennes ; vendeur = ?boutiqueId= ; ou ?commandeId=")
    @GetMapping
    public List<LivraisonResponse> lister(@RequestParam(required = false) Long commandeId,
                                          @RequestParam(required = false) Long boutiqueId,
                                          Authentication authentication) {
        return livraisonService.lister(commandeId, boutiqueId, utilisateur(authentication));
    }

    @Operation(summary = "Détail d'une livraison")
    @GetMapping("/{id}")
    public LivraisonResponse trouver(@PathVariable Long id, Authentication authentication) {
        return livraisonService.trouver(id, utilisateur(authentication));
    }

    @Operation(summary = "Expédier puis livrer (VENDEUR propriétaire de la boutique)")
    @PatchMapping("/{id}/statut")
    @PreAuthorize("hasAnyRole('VENDEUR', 'ADMIN')")
    public LivraisonResponse changerStatut(@PathVariable Long id, @Valid @RequestBody StatutRequest request,
                                           Authentication authentication) {
        return livraisonService.changerStatut(id, request, utilisateur(authentication));
    }

    @Operation(summary = "Historique du colis")
    @GetMapping("/{id}/suivis")
    public List<SuiviResponse> suivis(@PathVariable Long id, Authentication authentication) {
        return livraisonService.suivis(id, utilisateur(authentication));
    }

    @Operation(summary = "Ajouter une étape de suivi (VENDEUR)")
    @PostMapping("/{id}/suivis")
    @PreAuthorize("hasAnyRole('VENDEUR', 'ADMIN')")
    public ResponseEntity<SuiviResponse> ajouterSuivi(@PathVariable Long id, @Valid @RequestBody SuiviRequest request,
                                                      Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(livraisonService.ajouterSuivi(id, request, utilisateur(authentication)));
    }

    private Utilisateur utilisateur(Authentication authentication) {
        boolean vendeur = authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_VENDEUR".equals(a.getAuthority()));
        return new Utilisateur(UtilisateurConnecte.id(authentication), vendeur,
                UtilisateurConnecte.estAdmin(authentication));
    }
}
