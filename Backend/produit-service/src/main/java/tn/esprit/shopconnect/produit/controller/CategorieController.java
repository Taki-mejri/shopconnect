package tn.esprit.shopconnect.produit.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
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
import tn.esprit.shopconnect.produit.dto.CategorieRequest;
import tn.esprit.shopconnect.produit.dto.CategorieResponse;
import tn.esprit.shopconnect.produit.service.CategorieService;

@RestController
@RequestMapping("/api/categories")
@Tag(name = "Catégories", description = "Classement des produits")
public class CategorieController {

    private final CategorieService categorieService;

    public CategorieController(CategorieService categorieService) {
        this.categorieService = categorieService;
    }

    @Operation(summary = "Lister les catégories — public")
    @GetMapping
    public List<CategorieResponse> lister() {
        return categorieService.lister();
    }

    @Operation(summary = "Détail d'une catégorie — public")
    @GetMapping("/{id}")
    public CategorieResponse trouver(@PathVariable Long id) {
        return categorieService.trouver(id);
    }

    @Operation(summary = "Créer une catégorie (ADMIN)")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CategorieResponse> creer(@Valid @RequestBody CategorieRequest request) {
        CategorieResponse creee = categorieService.creer(request);
        return ResponseEntity.created(URI.create("/api/categories/" + creee.id())).body(creee);
    }

    @Operation(summary = "Modifier une catégorie (ADMIN)")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public CategorieResponse modifier(@PathVariable Long id, @Valid @RequestBody CategorieRequest request) {
        return categorieService.modifier(id, request);
    }

    @Operation(summary = "Supprimer une catégorie vide (ADMIN)")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        categorieService.supprimer(id);
        return ResponseEntity.noContent().build();
    }
}
