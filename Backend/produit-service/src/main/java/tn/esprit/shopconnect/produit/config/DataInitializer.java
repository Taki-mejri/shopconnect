package tn.esprit.shopconnect.produit.config;

import java.math.BigDecimal;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import tn.esprit.shopconnect.produit.entity.Categorie;
import tn.esprit.shopconnect.produit.entity.Produit;
import tn.esprit.shopconnect.produit.entity.StatutProduit;
import tn.esprit.shopconnect.produit.repository.CategorieRepository;
import tn.esprit.shopconnect.produit.repository.ProduitRepository;

/**
 * Données de démo au premier démarrage (base vide).
 * Les produits appartiennent à la boutique n°1 ("Boutique Démo"),
 * créée de la même façon par boutique-service.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Long BOUTIQUE_DEMO_ID = 1L;

    private final CategorieRepository categorieRepository;
    private final ProduitRepository produitRepository;

    public DataInitializer(CategorieRepository categorieRepository, ProduitRepository produitRepository) {
        this.categorieRepository = categorieRepository;
        this.produitRepository = produitRepository;
    }

    @Override
    public void run(String... args) {
        if (categorieRepository.count() == 0) {
            categorieRepository.save(new Categorie("Vêtements", "Chemises, pantalons, vestes"));
            categorieRepository.save(new Categorie("Électronique", "Téléphones, accessoires, audio"));
            categorieRepository.save(new Categorie("Maison", "Décoration, cuisine, linge"));
            categorieRepository.save(new Categorie("Beauté", "Parfums, soins, bougies"));
        }
        if (produitRepository.count() == 0) {
            Categorie vetements = categorieRepository.findAll().get(0);
            produitRepository.save(produit("Chemise en lin blanche", "Coupe droite, 100 % lin", "79.000", 20, vetements));
            produitRepository.save(produit("Chemise Oxford bleue", "Coton Oxford, col boutonné", "65.000", 15, vetements));
            produitRepository.save(produit("Veste en jean", "Denim brut, coupe classique", "120.000", 8, vetements));
        }
    }

    private Produit produit(String nom, String description, String prix, int stock, Categorie categorie) {
        Produit p = new Produit();
        p.setBoutiqueId(BOUTIQUE_DEMO_ID);
        p.setNom(nom);
        p.setDescription(description);
        p.setPrix(new BigDecimal(prix));
        p.setQuantiteStock(stock);
        p.setCategorie(categorie);
        p.setStatut(StatutProduit.EN_VENTE);
        return p;
    }
}
