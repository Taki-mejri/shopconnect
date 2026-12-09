package tn.esprit.shopconnect.paiement.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;

/**
 * Table 2 de paiement-service : la facture émise quand le paiement est validé.
 * Clé étrangère paiement_id (unique : une facture par paiement).
 */
@Entity
public class Facture {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Ex. FAC-2026-000012 */
    @Column(nullable = false, unique = true)
    private String numero;

    @Column(nullable = false, precision = 12, scale = 3)
    private BigDecimal montantHT;

    @Column(nullable = false, precision = 12, scale = 3)
    private BigDecimal tva;

    @Column(nullable = false, precision = 12, scale = 3)
    private BigDecimal montantTTC;

    @Column(nullable = false)
    private LocalDateTime dateEmission = LocalDateTime.now();

    @OneToOne(optional = false)
    @JoinColumn(name = "paiement_id", unique = true)
    private Paiement paiement;

    public Long getId() {
        return id;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public BigDecimal getMontantHT() {
        return montantHT;
    }

    public void setMontantHT(BigDecimal montantHT) {
        this.montantHT = montantHT;
    }

    public BigDecimal getTva() {
        return tva;
    }

    public void setTva(BigDecimal tva) {
        this.tva = tva;
    }

    public BigDecimal getMontantTTC() {
        return montantTTC;
    }

    public void setMontantTTC(BigDecimal montantTTC) {
        this.montantTTC = montantTTC;
    }

    public LocalDateTime getDateEmission() {
        return dateEmission;
    }

    public Paiement getPaiement() {
        return paiement;
    }

    public void setPaiement(Paiement paiement) {
        this.paiement = paiement;
    }
}
