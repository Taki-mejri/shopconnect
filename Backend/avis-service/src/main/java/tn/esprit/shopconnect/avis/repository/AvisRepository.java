package tn.esprit.shopconnect.avis.repository;

import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import tn.esprit.shopconnect.avis.document.Avis;
import tn.esprit.shopconnect.avis.document.StatutAvis;

public interface AvisRepository extends MongoRepository<Avis, String> {

    boolean existsByCommandeIdAndProduitId(Long commandeId, Long produitId);

    List<Avis> findByProduitIdAndStatutOrderByDateCreationDesc(Long produitId, StatutAvis statut);

    List<Avis> findByBoutiqueIdAndStatutOrderByDateCreationDesc(Long boutiqueId, StatutAvis statut);

    List<Avis> findByStatutOrderByDateCreationDesc(StatutAvis statut);
}
