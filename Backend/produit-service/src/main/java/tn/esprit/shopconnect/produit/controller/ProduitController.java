package tn.esprit.shopconnect.produit.controller;

import java.math.BigDecimal;
import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import tn.esprit.shopconnect.produit.config.UtilisateurConnecte;
import tn.esprit.shopconnect.produit.dto.ProduitRequest;
import tn.esprit.shopconnect.produit.dto.ProduitResponse;
import tn.esprit.shopconnect.produit.dto.ReservationRequest;
import tn.esprit.shopconnect.produit.entity.StatutProduit;
import tn.esprit.shopconnect.produit.service.ProduitService;

@RestController
@RequestMapping("/api/produits")
@Tag(name = "Produits", description = "Catalogue et stock")
public class ProduitController {

    private final ProduitService produitService;

    public ProduitController(ProduitService produitService) {
        this.produitService = produitService;
    }

    @Operation(summary = "Rechercher des produits (filtres facultatifs) — public")
    @GetMapping
    public List<ProduitResponse> rechercher(@RequestParam(required = false) Long categorieId,
                                            @RequestParam(required = false) BigDecimal prixMax,
                                            @RequestParam(required = false) Long boutiqueId,
                                            @RequestParam(required = false) StatutProduit statut) {
        return produitService.rechercher(categorieId, prixMax, boutiqueId, statut);
    }

    @Operation(summary = "Détail d'un produit — public")
    @GetMapping("/{id}")
    public ProduitResponse trouver(@PathVariable Long id) {
        return produitService.trouver(id);
    }

    @Operation(summary = "Créer un produit dans sa boutique (VENDEUR)")
    @PostMapping
    @PreAuthorize("hasAnyRole('VENDEUR', 'ADMIN')")
    public ResponseEntity<ProduitResponse> creer(@Valid @RequestBody ProduitRequest request,
                                                 Authentication authentication) {
        ProduitResponse cree = produitService.creer(request,
                UtilisateurConnecte.id(authentication), UtilisateurConnecte.estAdmin(authentication));
        return ResponseEntity.created(URI.create("/api/produits/" + cree.id())).body(cree);
    }

    @Operation(summary = "Modifier un de ses produits (VENDEUR)")
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('VENDEUR', 'ADMIN')")
    public ProduitResponse modifier(@PathVariable Long id, @Valid @RequestBody ProduitRequest request,
                                    Authentication authentication) {
        return produitService.modifier(id, request,
                UtilisateurConnecte.id(authentication), UtilisateurConnecte.estAdmin(authentication));
    }

    @Operation(summary = "Supprimer un de ses produits (VENDEUR)")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('VENDEUR', 'ADMIN')")
    public ResponseEntity<Void> supprimer(@PathVariable Long id, Authentication authentication) {
        produitService.supprimer(id,
                UtilisateurConnecte.id(authentication), UtilisateurConnecte.estAdmin(authentication));
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Réserver du stock (appelé par commande-service)")
    @PatchMapping("/{id}/reservation")
    @PreAuthorize("hasAnyRole('CLIENT', 'ADMIN')")
    public ProduitResponse reserver(@PathVariable Long id, @Valid @RequestBody ReservationRequest request) {
        return produitService.reserver(id, request.quantite());
    }

    @Operation(summary = "Annuler une réservation (compensation appelée par commande-service)")
    @PatchMapping("/{id}/liberation")
    @PreAuthorize("hasAnyRole('CLIENT', 'ADMIN')")
    public ProduitResponse liberer(@PathVariable Long id, @Valid @RequestBody ReservationRequest request) {
        return produitService.libererUneReservation(id, request.quantite());
    }
}
