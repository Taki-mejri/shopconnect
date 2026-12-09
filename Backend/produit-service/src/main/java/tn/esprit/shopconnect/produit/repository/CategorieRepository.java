package tn.esprit.shopconnect.produit.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.esprit.shopconnect.produit.entity.Categorie;

public interface CategorieRepository extends JpaRepository<Categorie, Long> {

    boolean existsByNomIgnoreCase(String nom);
}
