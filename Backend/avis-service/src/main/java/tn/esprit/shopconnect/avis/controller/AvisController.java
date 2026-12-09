package tn.esprit.shopconnect.avis.controller;

import java.net.URI;
import java.util.List;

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
import tn.esprit.shopconnect.avis.config.UtilisateurConnecte;
import tn.esprit.shopconnect.avis.dto.AvisRequest;
import tn.esprit.shopconnect.avis.dto.AvisResponse;
import tn.esprit.shopconnect.avis.dto.ModerationRequest;
import tn.esprit.shopconnect.avis.dto.MoyenneResponse;
import tn.esprit.shopconnect.avis.dto.ReponseRequest;
import tn.esprit.shopconnect.avis.service.AvisService;

@RestController
@RequestMapping("/api/avis")
@Tag(name = "Avis", description = "Avis clients, réponses des vendeurs, temps réel via WebSocket /ws")
public class AvisController {

    private final AvisService avisService;

    public AvisController(AvisService avisService) {
        this.avisService = avisService;
    }

    @Operation(summary = "Avis visibles d'un produit (?produitId=) ou d'une boutique (?boutiqueId=) — public")
    @GetMapping
    public List<AvisResponse> lister(@RequestParam(required = false) Long produitId,
                                     @RequestParam(required = false) Long boutiqueId) {
        return avisService.lister(produitId, boutiqueId);
    }

    @Operation(summary = "Note moyenne d'un produit (agrégation MongoDB) — public")
    @GetMapping("/produits/{produitId}/moyenne")
    public MoyenneResponse moyenne(@PathVariable Long produitId) {
        return avisService.moyenne(produitId);
    }

    @Operation(summary = "Noter un produit reçu (CLIENT)")
    @PostMapping
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<AvisResponse> creer(@Valid @RequestBody AvisRequest request, Authentication authentication) {
        AvisResponse avis = avisService.creer(request, UtilisateurConnecte.id(authentication));
        return ResponseEntity.created(URI.create("/api/avis/" + avis.id())).body(avis);
    }

    @Operation(summary = "Répondre à un avis (VENDEUR de la boutique)")
    @PostMapping("/{id}/reponses")
    @PreAuthorize("hasAnyRole('VENDEUR', 'ADMIN')")
    public ResponseEntity<AvisResponse> repondre(@PathVariable String id, @Valid @RequestBody ReponseRequest request,
                                                 Authentication authentication) {
        AvisResponse avis = avisService.repondre(id, request.message(),
                UtilisateurConnecte.id(authentication), UtilisateurConnecte.estAdmin(authentication));
        return ResponseEntity.created(URI.create("/api/avis/" + id)).body(avis);
    }

    @Operation(summary = "Masquer ou réafficher un avis (ADMIN)")
    @PatchMapping("/{id}/moderation")
    @PreAuthorize("hasRole('ADMIN')")
    public AvisResponse moderer(@PathVariable String id, @Valid @RequestBody ModerationRequest request) {
        return avisService.moderer(id, request.statut());
    }
}
