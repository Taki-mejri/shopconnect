package tn.esprit.shopconnect.avis.document;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Collection 1 de avis-service (MongoDB).
 * Les réponses du vendeur sont IMBRIQUÉES dans l'avis (composition 1 → 0..*) :
 * en MongoDB, on stocke ensemble ce qu'on lit ensemble, sans jointure.
 * Index unique (commandeId, produitId) : un seul avis par produit et par commande.
 */
@Document(collection = "avis")
@CompoundIndex(name = "un_avis_par_achat", def = "{'commandeId': 1, 'produitId': 1}", unique = true)
public class Avis {

    @Id
    private String id;

    private Long produitId;

    /** Identifiant Keycloak du client. */
    private String clientId;

    private Long commandeId;

    /** Boutique du produit (pour la réponse du vendeur et le temps réel). */
    private Long boutiqueId;

    /** De 1 à 5 étoiles. */
    private Integer note;

    private String commentaire;

    private StatutAvis statut = StatutAvis.VISIBLE;

    private LocalDateTime dateCreation = LocalDateTime.now();

    private List<ReponseAvis> reponses = new ArrayList<>();

    public String getId() {
        return id;
    }

    public Long getProduitId() {
        return produitId;
    }

    public void setProduitId(Long produitId) {
        this.produitId = produitId;
    }

    public String getClientId() {
        return clientId;
    }

    public void setClientId(String clientId) {
        this.clientId = clientId;
    }

    public Long getCommandeId() {
        return commandeId;
    }

    public void setCommandeId(Long commandeId) {
        this.commandeId = commandeId;
    }

    public Long getBoutiqueId() {
        return boutiqueId;
    }

    public void setBoutiqueId(Long boutiqueId) {
        this.boutiqueId = boutiqueId;
    }

    public Integer getNote() {
        return note;
    }

    public void setNote(Integer note) {
        this.note = note;
    }

    public String getCommentaire() {
        return commentaire;
    }

    public void setCommentaire(String commentaire) {
        this.commentaire = commentaire;
    }

    public StatutAvis getStatut() {
        return statut;
    }

    public void setStatut(StatutAvis statut) {
        this.statut = statut;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public List<ReponseAvis> getReponses() {
        return reponses;
    }
}
