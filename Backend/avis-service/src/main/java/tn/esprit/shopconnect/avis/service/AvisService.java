package tn.esprit.shopconnect.avis.service;

import java.util.List;

import org.bson.Document;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Service;

import tn.esprit.shopconnect.avis.client.BoutiqueClient;
import tn.esprit.shopconnect.avis.client.CommandeClient;
import tn.esprit.shopconnect.avis.document.Avis;
import tn.esprit.shopconnect.avis.document.ReponseAvis;
import tn.esprit.shopconnect.avis.document.StatutAvis;
import tn.esprit.shopconnect.avis.dto.AvisRequest;
import tn.esprit.shopconnect.avis.dto.AvisResponse;
import tn.esprit.shopconnect.avis.dto.BoutiqueDto;
import tn.esprit.shopconnect.avis.dto.CommandeDto;
import tn.esprit.shopconnect.avis.dto.MoyenneResponse;
import tn.esprit.shopconnect.avis.exception.AccesInterditException;
import tn.esprit.shopconnect.avis.exception.ConflitException;
import tn.esprit.shopconnect.avis.exception.RessourceIntrouvableException;
import tn.esprit.shopconnect.avis.mapper.AvisMapper;
import tn.esprit.shopconnect.avis.repository.AvisRepository;
import tn.esprit.shopconnect.avis.websocket.DiffusionAvis;

/**
 * Règle principale : on ne note qu'un produit REÇU.
 * avis-service le vérifie en relisant la commande (appel synchrone à commande-service) :
 * elle doit appartenir au client, être LIVREE et contenir le produit.
 */
@Service
public class AvisService {

    private final AvisRepository avisRepository;
    private final MongoTemplate mongoTemplate;
    private final CommandeClient commandeClient;
    private final BoutiqueClient boutiqueClient;
    private final DiffusionAvis diffusion;

    public AvisService(AvisRepository avisRepository, MongoTemplate mongoTemplate, CommandeClient commandeClient,
                       BoutiqueClient boutiqueClient, DiffusionAvis diffusion) {
        this.avisRepository = avisRepository;
        this.mongoTemplate = mongoTemplate;
        this.commandeClient = commandeClient;
        this.boutiqueClient = boutiqueClient;
        this.diffusion = diffusion;
    }

    // ------------------------------------------------------------------ client

    public AvisResponse creer(AvisRequest request, String clientId) {
        CommandeDto commande = commandeClient.getCommande(request.commandeId());

        if (!clientId.equals(commande.clientId())) {
            throw new AccesInterditException("Cette commande ne vous appartient pas");
        }
        if (!CommandeDto.LIVREE.equals(commande.statut())) {
            throw new ConflitException("Vous pourrez noter ce produit une fois la commande livrée");
        }
        boolean produitCommande = commande.lignes().stream()
                .anyMatch(l -> l.produitId().equals(request.produitId()));
        if (!produitCommande) {
            throw new ConflitException("Ce produit ne fait pas partie de la commande");
        }
        if (avisRepository.existsByCommandeIdAndProduitId(request.commandeId(), request.produitId())) {
            throw new ConflitException("Vous avez déjà donné votre avis sur ce produit");
        }

        Avis avis = new Avis();
        avis.setProduitId(request.produitId());
        avis.setCommandeId(request.commandeId());
        avis.setClientId(clientId);
        avis.setBoutiqueId(commande.boutiqueId());
        avis.setNote(request.note());
        avis.setCommentaire(request.commentaire());

        AvisResponse reponse = AvisMapper.versResponse(avisRepository.save(avis));
        diffusion.diffuser(DiffusionAvis.NOUVEL_AVIS, reponse);
        return reponse;
    }

    // ------------------------------------------------------------------ public

    public List<AvisResponse> lister(Long produitId, Long boutiqueId) {
        List<Avis> avis;
        if (produitId != null) {
            avis = avisRepository.findByProduitIdAndStatutOrderByDateCreationDesc(produitId, StatutAvis.VISIBLE);
        } else if (boutiqueId != null) {
            avis = avisRepository.findByBoutiqueIdAndStatutOrderByDateCreationDesc(boutiqueId, StatutAvis.VISIBLE);
        } else {
            avis = avisRepository.findByStatutOrderByDateCreationDesc(StatutAvis.VISIBLE);
        }
        return avis.stream().map(AvisMapper::versResponse).toList();
    }

    /**
     * Agrégation MongoDB (calculée par la base, pas en Java) :
     * $match produitId + VISIBLE → $group : moyenne des notes et nombre d'avis.
     */
    public MoyenneResponse moyenne(Long produitId) {
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("produitId").is(produitId)
                        .and("statut").is(StatutAvis.VISIBLE.name())),
                Aggregation.group("produitId")
                        .avg("note").as("moyenne")
                        .count().as("nombreAvis"));

        Document resultat = mongoTemplate.aggregate(aggregation, "avis", Document.class).getUniqueMappedResult();
        if (resultat == null) {
            return new MoyenneResponse(produitId, 0, 0);
        }
        double moyenne = ((Number) resultat.get("moyenne")).doubleValue();
        long nombre = ((Number) resultat.get("nombreAvis")).longValue();
        return new MoyenneResponse(produitId, Math.round(moyenne * 10) / 10.0, nombre);
    }

    // ----------------------------------------------------------------- vendeur

    public AvisResponse repondre(String avisId, String message, String vendeurId, boolean estAdmin) {
        Avis avis = chercher(avisId);
        if (!estAdmin) {
            BoutiqueDto boutique = boutiqueClient.getBoutique(avis.getBoutiqueId());
            if (!vendeurId.equals(boutique.vendeurKeycloakId())) {
                throw new AccesInterditException("Seul le vendeur de la boutique peut répondre à cet avis");
            }
        }
        avis.getReponses().add(new ReponseAvis(avis.getBoutiqueId(), message));
        AvisResponse reponse = AvisMapper.versResponse(avisRepository.save(avis));
        diffusion.diffuser(DiffusionAvis.NOUVELLE_REPONSE, reponse);
        return reponse;
    }

    // ----------------------------------------------------------- administrateur

    public AvisResponse moderer(String avisId, StatutAvis statut) {
        Avis avis = chercher(avisId);
        avis.setStatut(statut);
        return AvisMapper.versResponse(avisRepository.save(avis));
    }

    private Avis chercher(String id) {
        return avisRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Avis " + id + " introuvable"));
    }
}
