package tn.esprit.shopconnect.commande.controller;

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
import tn.esprit.shopconnect.commande.config.UtilisateurConnecte;
import tn.esprit.shopconnect.commande.dto.CommandeRequest;
import tn.esprit.shopconnect.commande.dto.CommandeResponse;
import tn.esprit.shopconnect.commande.exception.ConflitException;
import tn.esprit.shopconnect.commande.service.CommandeService;

@RestController
@RequestMapping("/api/commandes")
@Tag(name = "Commandes", description = "Du panier à la livraison")
public class CommandeController {

    private final CommandeService commandeService;

    public CommandeController(CommandeService commandeService) {
        this.commandeService = commandeService;
    }

    @Operation(summary = "Passer commande avec le contenu de son panier (CLIENT)")
    @PostMapping
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<CommandeResponse> creer(@Valid @RequestBody CommandeRequest request,
                                                  Authentication authentication) {
        CommandeResponse creee = commandeService.creer(UtilisateurConnecte.id(authentication), request);
        return ResponseEntity.created(URI.create("/api/commandes/" + creee.id())).body(creee);
    }

    @Operation(summary = "Détail d'une commande (client propriétaire, vendeur, admin ; appelé par paiement et avis)")
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('CLIENT', 'VENDEUR', 'ADMIN')")
    public CommandeResponse trouver(@PathVariable Long id, Authentication authentication) {
        return commandeService.trouver(id, UtilisateurConnecte.id(authentication), estClientSeulement(authentication));
    }

    @Operation(summary = "Lister : un client voit ses commandes, un vendeur celles de sa boutique (?boutiqueId=)")
    @GetMapping
    @PreAuthorize("hasAnyRole('CLIENT', 'VENDEUR', 'ADMIN')")
    public List<CommandeResponse> lister(@RequestParam(required = false) Long boutiqueId,
                                         Authentication authentication) {
        if (estClientSeulement(authentication)) {
            return commandeService.lister(UtilisateurConnecte.id(authentication), null);
        }
        if (!UtilisateurConnecte.estAdmin(authentication) && boutiqueId == null) {
            throw new ConflitException("Précisez boutiqueId pour lister les commandes de votre boutique");
        }
        return commandeService.lister(null, boutiqueId);
    }

    @Operation(summary = "Annuler une commande non payée : le stock est rendu (CLIENT)")
    @PatchMapping("/{id}/annulation")
    @PreAuthorize("hasAnyRole('CLIENT', 'ADMIN')")
    public CommandeResponse annuler(@PathVariable Long id, Authentication authentication) {
        return commandeService.annuler(id,
                UtilisateurConnecte.id(authentication), UtilisateurConnecte.estAdmin(authentication));
    }

    /** Vrai si l'utilisateur est CLIENT sans être VENDEUR ni ADMIN. */
    private boolean estClientSeulement(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .noneMatch(a -> a.getAuthority().equals("ROLE_VENDEUR") || a.getAuthority().equals("ROLE_ADMIN"));
    }
}
