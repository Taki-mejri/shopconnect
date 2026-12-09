package tn.esprit.shopconnect.paiement.mapper;

import tn.esprit.shopconnect.paiement.dto.CommandeDto;
import tn.esprit.shopconnect.paiement.dto.FactureResponse;
import tn.esprit.shopconnect.paiement.dto.PaiementEvent;
import tn.esprit.shopconnect.paiement.dto.PaiementResponse;
import tn.esprit.shopconnect.paiement.entity.Facture;
import tn.esprit.shopconnect.paiement.entity.Paiement;

public final class PaiementMapper {

    private PaiementMapper() {
    }

    public static PaiementResponse versResponse(Paiement p) {
        return new PaiementResponse(
                p.getId(),
                p.getCommandeId(),
                p.getClientId(),
                p.getMontant(),
                p.getMode(),
                p.getStatut(),
                p.getReference(),
                p.getDatePaiement(),
                p.getFacture() != null ? p.getFacture().getNumero() : null);
    }

    public static FactureResponse versResponse(Facture f) {
        return new FactureResponse(
                f.getId(),
                f.getNumero(),
                f.getMontantHT(),
                f.getTva(),
                f.getMontantTTC(),
                f.getDateEmission(),
                f.getPaiement().getId(),
                f.getPaiement().getCommandeId());
    }

    public static PaiementEvent versEvenement(Paiement p, CommandeDto commande) {
        return new PaiementEvent(
                p.getId(),
                p.getCommandeId(),
                p.getClientId(),
                p.getMontant(),
                p.getStatut().name(),
                commande.boutiqueId(),
                commande.adresseLivraison(),
                commande.lignes().stream()
                        .map(l -> new PaiementEvent.LigneEvent(l.produitId(), l.quantite()))
                        .toList());
    }
}
