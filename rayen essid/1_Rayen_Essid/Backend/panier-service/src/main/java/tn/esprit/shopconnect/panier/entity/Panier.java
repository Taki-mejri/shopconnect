package tn.esprit.shopconnect.panier.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;

/**
 * Table 1 de panier-service : un panier par client.
 * Il possède ses lignes (composition 1 → 0..*).
 */
@Entity
public class Panier {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Identifiant Keycloak du client (claim "sub" du jeton). */
    @Column(nullable = false, unique = true)
    private String clientId;

    /**
     * Boutique des produits du panier. Règle : un panier = une boutique,
     * car une commande est envoyée et livrée par une seule boutique.
     */
    private Long boutiqueId;

    @Column(nullable = false, precision = 12, scale = 3)
    private BigDecimal total = BigDecimal.ZERO;

    private LocalDateTime dateMaj = LocalDateTime.now();

    @OneToMany(mappedBy = "panier", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<LignePanier> lignes = new ArrayList<>();

    public Panier() {
    }

    public Panier(String clientId) {
        this.clientId = clientId;
    }

    public Optional<LignePanier> ligneDuProduit(Long produitId) {
        return lignes.stream().filter(l -> l.getProduitId().equals(produitId)).findFirst();
    }

    public void ajouterLigne(LignePanier ligne) {
        ligne.setPanier(this);
        lignes.add(ligne);
    }

    public void retirerLigne(LignePanier ligne) {
        lignes.remove(ligne);
        ligne.setPanier(null);
    }

    public void vider() {
        lignes.forEach(l -> l.setPanier(null));
        lignes.clear();
    }

    /** Recalcule le total et la date ; un panier vide n'est plus lié à une boutique. */
    public void recalculer() {
        total = lignes.stream()
                .map(LignePanier::getSousTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (lignes.isEmpty()) {
            boutiqueId = null;
        }
        dateMaj = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public String getClientId() {
        return clientId;
    }

    public Long getBoutiqueId() {
        return boutiqueId;
    }

    public void setBoutiqueId(Long boutiqueId) {
        this.boutiqueId = boutiqueId;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public LocalDateTime getDateMaj() {
        return dateMaj;
    }

    public List<LignePanier> getLignes() {
        return lignes;
    }
}
