package tn.esprit.shopconnect.livraison.entity;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;

/**
 * Table 1 de livraison-service : l'expédition d'une commande payée.
 * Elle possède son historique de suivi (composition 1 → 0..*).
 */
@Entity
public class Livraison {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Une seule livraison par commande. */
    @Column(nullable = false, unique = true)
    private Long commandeId;

    @Column(nullable = false)
    private String clientId;

    /** Boutique qui expédie (pour vérifier que le vendeur est bien le propriétaire). */
    @Column(nullable = false)
    private Long boutiqueId;

    @Column(nullable = false)
    private String adresse;

    private String transporteur;

    private String numeroSuivi;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutLivraison statut = StatutLivraison.A_PREPARER;

    private LocalDate dateExpedition;

    @OneToMany(mappedBy = "livraison", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("date ASC")
    private List<SuiviColis> suivis = new ArrayList<>();

    public void ajouterSuivi(SuiviColis suivi) {
        suivi.setLivraison(this);
        suivis.add(suivi);
    }

    public Long getId() {
        return id;
    }

    public Long getCommandeId() {
        return commandeId;
    }

    public void setCommandeId(Long commandeId) {
        this.commandeId = commandeId;
    }

    public String getClientId() {
        return clientId;
    }

    public void setClientId(String clientId) {
        this.clientId = clientId;
    }

    public Long getBoutiqueId() {
        return boutiqueId;
    }

    public void setBoutiqueId(Long boutiqueId) {
        this.boutiqueId = boutiqueId;
    }

    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public String getTransporteur() {
        return transporteur;
    }

    public void setTransporteur(String transporteur) {
        this.transporteur = transporteur;
    }

    public String getNumeroSuivi() {
        return numeroSuivi;
    }

    public void setNumeroSuivi(String numeroSuivi) {
        this.numeroSuivi = numeroSuivi;
    }

    public StatutLivraison getStatut() {
        return statut;
    }

    public void setStatut(StatutLivraison statut) {
        this.statut = statut;
    }

    public LocalDate getDateExpedition() {
        return dateExpedition;
    }

    public void setDateExpedition(LocalDate dateExpedition) {
        this.dateExpedition = dateExpedition;
    }

    public List<SuiviColis> getSuivis() {
        return suivis;
    }
}
