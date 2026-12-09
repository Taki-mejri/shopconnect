package tn.esprit.shopconnect.produit.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.esprit.shopconnect.produit.dto.CategorieRequest;
import tn.esprit.shopconnect.produit.dto.CategorieResponse;
import tn.esprit.shopconnect.produit.entity.Categorie;
import tn.esprit.shopconnect.produit.exception.ConflitException;
import tn.esprit.shopconnect.produit.exception.RessourceIntrouvableException;
import tn.esprit.shopconnect.produit.mapper.ProduitMapper;
import tn.esprit.shopconnect.produit.repository.CategorieRepository;
import tn.esprit.shopconnect.produit.repository.ProduitRepository;

@Service
public class CategorieService {

    private final CategorieRepository categorieRepository;
    private final ProduitRepository produitRepository;

    public CategorieService(CategorieRepository categorieRepository, ProduitRepository produitRepository) {
        this.categorieRepository = categorieRepository;
        this.produitRepository = produitRepository;
    }

    @Transactional(readOnly = true)
    public List<CategorieResponse> lister() {
        return categorieRepository.findAll().stream()
                .map(ProduitMapper::versResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CategorieResponse trouver(Long id) {
        return ProduitMapper.versResponse(chercher(id));
    }

    @Transactional
    public CategorieResponse creer(CategorieRequest request) {
        if (categorieRepository.existsByNomIgnoreCase(request.nom())) {
            throw new ConflitException("La catégorie '" + request.nom() + "' existe déjà");
        }
        Categorie categorie = new Categorie(request.nom(), request.description());
        return ProduitMapper.versResponse(categorieRepository.save(categorie));
    }

    @Transactional
    public CategorieResponse modifier(Long id, CategorieRequest request) {
        Categorie categorie = chercher(id);
        categorie.setNom(request.nom());
        categorie.setDescription(request.description());
        return ProduitMapper.versResponse(categorie);
    }

    @Transactional
    public void supprimer(Long id) {
        Categorie categorie = chercher(id);
        if (produitRepository.existsByCategorieId(id)) {
            throw new ConflitException("Impossible de supprimer une catégorie qui contient des produits");
        }
        categorieRepository.delete(categorie);
    }

    /** Utilisé aussi par ProduitService pour rattacher un produit à sa catégorie. */
    @Transactional(readOnly = true)
    public Categorie chercher(Long id) {
        return categorieRepository.findById(id)
                .orElseThrow(() -> new RessourceIntrouvableException("Catégorie " + id + " introuvable"));
    }
}
