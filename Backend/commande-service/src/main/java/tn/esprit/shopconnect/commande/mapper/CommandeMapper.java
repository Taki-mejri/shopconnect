package tn.esprit.shopconnect.commande.mapper;

import tn.esprit.shopconnect.commande.dto.CommandeCreeeEvent;
import tn.esprit.shopconnect.commande.dto.CommandeResponse;
import tn.esprit.shopconnect.commande.dto.LigneCommandeResponse;
import tn.esprit.shopconnect.commande.dto.LigneEvent;
import tn.esprit.shopconnect.commande.entity.Commande;
import tn.esprit.shopconnect.commande.entity.LigneCommande;

public final class CommandeMapper {

    private CommandeMapper() {
    }

    public static CommandeResponse versResponse(Commande c) {
        return new CommandeResponse(
                c.getId(),
                c.getClientId(),
                c.getBoutiqueId(),
                c.getAdresseLivraison(),
                c.getMontantTotal(),
                c.getStatut(),
                c.getDateCommande(),
                c.getLignes().stream().map(CommandeMapper::versResponse).toList());
    }

    public static LigneCommandeResponse versResponse(LigneCommande l) {
        return new LigneCommandeResponse(l.getProduitId(), l.getQuantite(), l.getPrixUnitaire(), l.getSousTotal());
    }

    public static CommandeCreeeEvent versEvenement(Commande c) {
        return new CommandeCreeeEvent(
                c.getId(),
                c.getClientId(),
                c.getBoutiqueId(),
                c.getMontantTotal(),
                c.getLignes().stream()
                        .map(l -> new LigneEvent(l.getProduitId(), l.getQuantite(), l.getPrixUnitaire()))
                        .toList());
    }
}
