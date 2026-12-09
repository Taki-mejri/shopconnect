package tn.esprit.shopconnect.produit.entity;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Version;

/**
 * Table 2 de produit-service.
 * Plusieurs produits appartiennent à une catégorie (relation 0..* → 1).
 * La boutique n'est PAS une entité ici : elle vit dans boutique-service,
 * on ne garde que son identifiant (boutiqueId).
 */
@Entity
public class Produit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Identifiant de la boutique dans boutique-service (pas de clé étrangère entre bases). */
    @Column(nullable = false)
    private Long boutiqueId;

    @Column(nullable = false)
    private String nom;

    @Column(length = 2000)
    private String description;

    @Column(nullable = false, precision = 10, scale = 3)
    private BigDecimal prix;

    /** Quantité encore disponible à la vente. */
    @Column(nullable = false)
    private Integer quantiteStock;

    /** Quantité bloquée par des commandes pas encore payées. */
    @Column(nullable = false)
    private Integer quantiteReservee = 0;

    private String imageUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutProduit statut = StatutProduit.BROUILLON;

    /** Clé étrangère categorie_id dans la table produit. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "categorie_id")
    private Categorie categorie;

    /**
     * Verrou optimiste : si deux clients réservent le même produit en même temps,
     * la deuxième mise à jour échoue (409) au lieu de vendre un stock inexistant.
     */
    @Version
    private Long version;

    public Long getId() {
        return id;
    }

    public Long getBoutiqueId() {
        return boutiqueId;
    }

    public void setBoutiqueId(Long boutiqueId) {
        this.boutiqueId = boutiqueId;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getPrix() {
        return prix;
    }

    public void setPrix(BigDecimal prix) {
        this.prix = prix;
    }

    public Integer getQuantiteStock() {
        return quantiteStock;
    }

    public void setQuantiteStock(Integer quantiteStock) {
        this.quantiteStock = quantiteStock;
    }

    public Integer getQuantiteReservee() {
        return quantiteReservee;
    }

    public void setQuantiteReservee(Integer quantiteReservee) {
        this.quantiteReservee = quantiteReservee;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public StatutProduit getStatut() {
        return statut;
    }

    public void setStatut(StatutProduit statut) {
        this.statut = statut;
    }

    public Categorie getCategorie() {
        return categorie;
    }

    public void setCategorie(Categorie categorie) {
        this.categorie = categorie;
    }

    public Long getVersion() {
        return version;
    }
}
