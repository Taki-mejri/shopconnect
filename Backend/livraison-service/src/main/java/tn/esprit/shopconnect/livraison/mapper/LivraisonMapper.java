package tn.esprit.shopconnect.livraison.mapper;

import tn.esprit.shopconnect.livraison.dto.LivraisonEvent;
import tn.esprit.shopconnect.livraison.dto.LivraisonResponse;
import tn.esprit.shopconnect.livraison.dto.SuiviResponse;
import tn.esprit.shopconnect.livraison.entity.Livraison;
import tn.esprit.shopconnect.livraison.entity.SuiviColis;

public final class LivraisonMapper {

    private LivraisonMapper() {
    }

    public static LivraisonResponse versResponse(Livraison l) {
        return new LivraisonResponse(
                l.getId(),
                l.getCommandeId(),
                l.getClientId(),
                l.getBoutiqueId(),
                l.getAdresse(),
                l.getTransporteur(),
                l.getNumeroSuivi(),
                l.getStatut(),
                l.getDateExpedition(),
                l.getSuivis().stream().map(LivraisonMapper::versResponse).toList());
    }

    public static SuiviResponse versResponse(SuiviColis s) {
        return new SuiviResponse(s.getId(), s.getDate(), s.getEtape(), s.getCommentaire());
    }

    public static LivraisonEvent versEvenement(Livraison l) {
        return new LivraisonEvent(l.getId(), l.getCommandeId(), l.getClientId(), l.getStatut().name());
    }
}
