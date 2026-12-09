package tn.esprit.shopconnect.paiement.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.esprit.shopconnect.paiement.entity.Paiement;

public interface PaiementRepository extends JpaRepository<Paiement, Long> {

    Optional<Paiement> findByCommandeId(Long commandeId);

    boolean existsByCommandeId(Long commandeId);

    List<Paiement> findByClientIdOrderByIdDesc(String clientId);
}
