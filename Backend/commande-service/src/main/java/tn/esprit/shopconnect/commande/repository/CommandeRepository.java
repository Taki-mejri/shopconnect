package tn.esprit.shopconnect.commande.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.esprit.shopconnect.commande.entity.Commande;

public interface CommandeRepository extends JpaRepository<Commande, Long> {

    List<Commande> findByClientIdOrderByIdDesc(String clientId);

    List<Commande> findByBoutiqueIdOrderByIdDesc(Long boutiqueId);

    List<Commande> findAllByOrderByIdDesc();
}
