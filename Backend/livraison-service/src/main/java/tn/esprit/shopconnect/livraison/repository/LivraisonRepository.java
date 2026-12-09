package tn.esprit.shopconnect.livraison.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.esprit.shopconnect.livraison.entity.Livraison;

public interface LivraisonRepository extends JpaRepository<Livraison, Long> {

    boolean existsByCommandeId(Long commandeId);

    Optional<Livraison> findByCommandeId(Long commandeId);

    List<Livraison> findByBoutiqueIdOrderByIdDesc(Long boutiqueId);

    List<Livraison> findByClientIdOrderByIdDesc(String clientId);

    List<Livraison> findAllByOrderByIdDesc();
}
