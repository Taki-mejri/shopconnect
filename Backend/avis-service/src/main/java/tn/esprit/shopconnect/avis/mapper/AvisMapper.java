package tn.esprit.shopconnect.avis.mapper;

import tn.esprit.shopconnect.avis.document.Avis;
import tn.esprit.shopconnect.avis.document.ReponseAvis;
import tn.esprit.shopconnect.avis.dto.AvisResponse;
import tn.esprit.shopconnect.avis.dto.ReponseResponse;

public final class AvisMapper {

    private AvisMapper() {
    }

    public static AvisResponse versResponse(Avis a) {
        return new AvisResponse(
                a.getId(),
                a.getProduitId(),
                a.getClientId(),
                a.getCommandeId(),
                a.getBoutiqueId(),
                a.getNote(),
                a.getCommentaire(),
                a.getStatut(),
                a.getDateCreation(),
                a.getReponses().stream().map(AvisMapper::versResponse).toList());
    }

    public static ReponseResponse versResponse(ReponseAvis r) {
        return new ReponseResponse(r.getId(), r.getMessage(), r.getDateReponse());
    }
}
