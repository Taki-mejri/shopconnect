package tn.esprit.shopconnect.panier.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import tn.esprit.shopconnect.panier.config.UtilisateurConnecte;
import tn.esprit.shopconnect.panier.dto.AjoutLigneRequest;
import tn.esprit.shopconnect.panier.dto.PanierResponse;
import tn.esprit.shopconnect.panier.dto.QuantiteRequest;
import tn.esprit.shopconnect.panier.dto.TotalResponse;
import tn.esprit.shopconnect.panier.exception.AccesInterditException;
import tn.esprit.shopconnect.panier.service.PanierService;

/**
 * {clientId} = identifiant Keycloak du client. Un client ne voit que SON panier
 * (vérifié avec le jeton), l'administrateur peut tout voir.
 */
@RestController
@RequestMapping("/api/paniers/{clientId}")
@Tag(name = "Panier", description = "Panier du client avant la commande")
@PreAuthorize("hasAnyRole('CLIENT', 'ADMIN')")
public class PanierController {

    private final PanierService panierService;

    public PanierController(PanierService panierService) {
        this.panierService = panierService;
    }

    @Operation(summary = "Consulter son panier (appelé aussi par commande-service)")
    @GetMapping
    public PanierResponse consulter(@PathVariable String clientId, Authentication authentication) {
        verifierAcces(clientId, authentication);
        return panierService.consulter(clientId);
    }

    @Operation(summary = "Total et nombre d'articles")
    @GetMapping("/total")
    public TotalResponse total(@PathVariable String clientId, Authentication authentication) {
        verifierAcces(clientId, authentication);
        return panierService.total(clientId);
    }

    @Operation(summary = "Ajouter un produit (vérifie prix et stock dans produit-service)")
    @PostMapping("/lignes")
    public ResponseEntity<PanierResponse> ajouter(@PathVariable String clientId,
                                                  @Valid @RequestBody AjoutLigneRequest request,
                                                  Authentication authentication) {
        verifierAcces(clientId, authentication);
        return ResponseEntity.status(HttpStatus.CREATED).body(panierService.ajouter(clientId, request));
    }

    @Operation(summary = "Changer la quantité d'un produit")
    @PutMapping("/lignes/{produitId}")
    public PanierResponse modifierQuantite(@PathVariable String clientId, @PathVariable Long produitId,
                                           @Valid @RequestBody QuantiteRequest request,
                                           Authentication authentication) {
        verifierAcces(clientId, authentication);
        return panierService.modifierQuantite(clientId, produitId, request.quantite());
    }

    @Operation(summary = "Retirer un produit du panier")
    @DeleteMapping("/lignes/{produitId}")
    public ResponseEntity<Void> retirer(@PathVariable String clientId, @PathVariable Long produitId,
                                        Authentication authentication) {
        verifierAcces(clientId, authentication);
        panierService.retirer(clientId, produitId);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Vider le panier")
    @DeleteMapping
    public ResponseEntity<Void> vider(@PathVariable String clientId, Authentication authentication) {
        verifierAcces(clientId, authentication);
        panierService.vider(clientId);
        return ResponseEntity.noContent().build();
    }

    private void verifierAcces(String clientId, Authentication authentication) {
        if (!UtilisateurConnecte.estAdmin(authentication)
                && !clientId.equals(UtilisateurConnecte.id(authentication))) {
            throw new AccesInterditException("Vous ne pouvez accéder qu'à votre propre panier");
        }
    }
}
