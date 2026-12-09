package tn.esprit.shopconnect.paiement.controller;

import java.util.List;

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
import tn.esprit.shopconnect.paiement.config.UtilisateurConnecte;
import tn.esprit.shopconnect.paiement.dto.ConfirmationRequest;
import tn.esprit.shopconnect.paiement.dto.FactureResponse;
import tn.esprit.shopconnect.paiement.dto.PaiementResponse;
import tn.esprit.shopconnect.paiement.service.PaiementService;

/**
 * Le paiement est créé automatiquement à la commande (événement "commande.creee").
 * Le client le retrouve avec GET /api/paiements?commandeId=..., puis le confirme.
 */
@RestController
@RequestMapping("/api/paiements")
@Tag(name = "Paiements", description = "Paiement simulé et facture")
@PreAuthorize("hasAnyRole('CLIENT', 'ADMIN')")
public class PaiementController {

    private final PaiementService paiementService;

    public PaiementController(PaiementService paiementService) {
        this.paiementService = paiementService;
    }

    @Operation(summary = "Mes paiements, ou le paiement d'une commande (?commandeId=)")
    @GetMapping
    public List<PaiementResponse> lister(@RequestParam(required = false) Long commandeId,
                                         Authentication authentication) {
        return paiementService.lister(commandeId,
                UtilisateurConnecte.id(authentication), UtilisateurConnecte.estAdmin(authentication));
    }

    @Operation(summary = "Détail d'un paiement")
    @GetMapping("/{id}")
    public PaiementResponse trouver(@PathVariable Long id, Authentication authentication) {
        return paiementService.trouver(id,
                UtilisateurConnecte.id(authentication), UtilisateurConnecte.estAdmin(authentication));
    }

    @Operation(summary = "Payer (simulé ; carte se terminant par 0002 = refusée)")
    @PostMapping("/{id}/confirmation")
    public PaiementResponse confirmer(@PathVariable Long id, @Valid @RequestBody ConfirmationRequest request,
                                      Authentication authentication) {
        return paiementService.confirmer(id, request,
                UtilisateurConnecte.id(authentication), UtilisateurConnecte.estAdmin(authentication));
    }

    @Operation(summary = "Abandonner le paiement : commande annulée, stock rendu")
    @PatchMapping("/{id}/annulation")
    public PaiementResponse annuler(@PathVariable Long id, Authentication authentication) {
        return paiementService.annuler(id,
                UtilisateurConnecte.id(authentication), UtilisateurConnecte.estAdmin(authentication));
    }

    @Operation(summary = "Facture d'un paiement validé")
    @GetMapping("/{id}/facture")
    public FactureResponse facture(@PathVariable Long id, Authentication authentication) {
        return paiementService.facture(id,
                UtilisateurConnecte.id(authentication), UtilisateurConnecte.estAdmin(authentication));
    }
}
