package tn.esprit.shopconnect.produit.repository;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import tn.esprit.shopconnect.produit.entity.Produit;
import tn.esprit.shopconnect.produit.entity.StatutProduit;

public interface ProduitRepository extends JpaRepository<Produit, Long> {

    /**
     * Recherche avec filtres facultatifs : un paramètre null est ignoré.
     * Exemple : GET /api/produits?categorieId=2&prixMax=50
     */
    @Query("""
            select p from Produit p
            where (:categorieId is null or p.categorie.id = :categorieId)
              and (:prixMax is null or p.prix <= :prixMax)
              and (:boutiqueId is null or p.boutiqueId = :boutiqueId)
              and (:statut is null or p.statut = :statut)
            order by p.id desc
            """)
    List<Produit> rechercher(@Param("categorieId") Long categorieId,
                             @Param("prixMax") BigDecimal prixMax,
                             @Param("boutiqueId") Long boutiqueId,
                             @Param("statut") StatutProduit statut);

    boolean existsByCategorieId(Long categorieId);
}
