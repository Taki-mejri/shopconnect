# MS1 · panier-service

**Responsable : Rayen Essid** · Port **8081** · Base **MySQL `panier_db`**

Le panier du client : ajouter, modifier, retirer des produits avant de commander.

## Les deux tables

| Table | Rôle | Relation |
|---|---|---|
| `panier` | Un panier par client (`clientId` = identifiant Keycloak, unique) | 1 panier → 0..* lignes (composition) |
| `ligne_panier` | Un produit et sa quantité | clé étrangère `panier_id` |

Règle : **un panier = une boutique** (`Panier.boutiqueId`), car une commande est expédiée par une seule boutique.

## Organisation du code

| Paquet | Contenu |
|---|---|
| `entity` | `Panier`, `LignePanier` (méthodes `ajouterLigne`, `recalculer`...) |
| `repository` | `PanierRepository.findByClientId` |
| `dto` | requêtes, réponses, `ProduitDto` (réponse de produit-service), `CommandeCreeeEvent` |
| `service` | `PanierService` : règles métier |
| `controller` | `PanierController` : `/api/paniers/{clientId}/...` |
| `client` | `ProduitClient` (Feign) + fallback + `FeignErreurs` |
| `messaging` | `RabbitConfig`, `CommandeEventListener` |
| `config` · `exception` | sécurité, Swagger · erreurs HTTP |

## API REST (rôle CLIENT, uniquement son propre panier ; ADMIN tout)

| Méthode | URI | Codes |
|---|---|---|
| GET | `/api/paniers/{clientId}` | 200 · 403 |
| GET | `/api/paniers/{clientId}/total` | 200 |
| POST | `/api/paniers/{clientId}/lignes` | 201 · 404 · 409 · 503 |
| PUT | `/api/paniers/{clientId}/lignes/{produitId}` | 200 · 404 · 409 |
| DELETE | `/api/paniers/{clientId}/lignes/{produitId}` | 204 · 404 |
| DELETE | `/api/paniers/{clientId}` | 204 |

## Communication

| Type | Avec | Quand |
|---|---|---|
| Synchrone (appelle) | produit-service `GET /api/produits/{id}` | à chaque ajout ou changement de quantité : prix, statut, stock |
| Synchrone (appelé par) | commande-service `GET /api/paniers/{clientId}` | au moment de passer commande |
| Asynchrone (consomme) | `commande.creee` | le panier du client est vidé |

## Questions probables

| Question | Réponse |
|---|---|
| Pourquoi pas de service "utilisateur" ? | Les comptes sont gérés par Keycloak. `clientId` = claim `sub` du jeton. |
| Comment un client ne voit que son panier ? | `verifierAcces` compare `{clientId}` au `sub` du jeton (sinon 403). |
| Le stock est-il bloqué quand on ajoute au panier ? | Non. Il est seulement vérifié ; la réservation se fait à la commande. |
| Pourquoi garder le prix dans la ligne ? | Afficher le total sans rappeler produit-service ; il est mis à jour à chaque modification. |
| Si produit-service est arrêté ? | Le circuit breaker appelle le fallback → 503, le panier reste consultable. |
