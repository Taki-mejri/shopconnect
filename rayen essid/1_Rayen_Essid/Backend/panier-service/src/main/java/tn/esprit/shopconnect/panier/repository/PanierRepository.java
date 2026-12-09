package tn.esprit.shopconnect.panier.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.esprit.shopconnect.panier.entity.Panier;

public interface PanierRepository extends JpaRepository<Panier, Long> {

    Optional<Panier> findByClientId(String clientId);
}
