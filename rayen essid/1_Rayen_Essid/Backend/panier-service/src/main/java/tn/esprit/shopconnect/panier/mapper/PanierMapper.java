package tn.esprit.shopconnect.panier.mapper;

import tn.esprit.shopconnect.panier.dto.LignePanierResponse;
import tn.esprit.shopconnect.panier.dto.PanierResponse;
import tn.esprit.shopconnect.panier.entity.LignePanier;
import tn.esprit.shopconnect.panier.entity.Panier;

public final class PanierMapper {

    private PanierMapper() {
    }

    public static PanierResponse versResponse(Panier p) {
        return new PanierResponse(
                p.getId(),
                p.getClientId(),
                p.getBoutiqueId(),
                p.getTotal(),
                p.getDateMaj(),
                p.getLignes().stream().map(PanierMapper::versResponse).toList());
    }

    public static LignePanierResponse versResponse(LignePanier l) {
        return new LignePanierResponse(l.getProduitId(), l.getQuantite(), l.getPrixUnitaire(), l.getSousTotal());
    }
}
