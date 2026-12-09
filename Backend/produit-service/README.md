# MS3 · produit-service

**Responsable : Taki Mejri** · Port **8083** · Base **MySQL `produit_db`**

Le catalogue de ShopConnect : les **catégories**, les **produits** et le **stock**.

## Les deux tables

| Table | Rôle | Relation |
|---|---|---|
| `categorie` | Classement des produits (Vêtements, Maison...) | 1 catégorie → 0..* produits |
| `produit` | Un article vendu par une boutique | clé étrangère `categorie_id` |

La boutique n'est **pas** une table ici : elle appartient à boutique-service. On garde seulement
`boutiqueId` (un nombre). Deux microservices ne partagent jamais une base.

## Organisation du code

| Paquet | Contenu | Pourquoi |
|---|---|---|
| `entity` | `Categorie`, `Produit`, `StatutProduit` | Tables JPA (`@Entity`) |
| `repository` | `CategorieRepository`, `ProduitRepository` | Accès à MySQL avec Spring Data JPA |
| `dto` | `ProduitRequest`, `ProduitResponse`... | Ce qui entre et sort de l'API (jamais l'entité) |
| `mapper` | `ProduitMapper` | Entité → DTO |
| `service` | `ProduitService`, `CategorieService` | Règles métier |
| `controller` | `ProduitController`, `CategorieController` | Endpoints REST |
| `client` | `BoutiqueClient` + fallback | Appel **synchrone** à boutique-service (OpenFeign) |
| `messaging` | `RabbitConfig`, `PaiementEventListener` | Événements **asynchrones** (RabbitMQ) |
| `config` | Sécurité, Feign, Swagger, données de démo (4 catégories, 3 produits de la boutique n°1) | Configuration technique |
| `exception` | Exceptions + `GlobalExceptionHandler` | Codes HTTP clairs (400, 403, 404, 409, 503) |

## API REST

| Méthode | URI | Rôle | Codes |
|---|---|---|---|
| GET | `/api/produits?categorieId=&prixMax=&boutiqueId=&statut=` | public | 200 |
| GET | `/api/produits/{id}` | public | 200 · 404 |
| POST | `/api/produits` | VENDEUR | 201 · 400 · 403 · 404 · 409 · 503 |
| PUT | `/api/produits/{id}` | VENDEUR | 200 · 400 · 403 · 404 |
| DELETE | `/api/produits/{id}` | VENDEUR | 204 · 403 · 404 · 409 |
| PATCH | `/api/produits/{id}/reservation` | CLIENT (via commande-service) | 200 · 404 · 409 |
| PATCH | `/api/produits/{id}/liberation` | CLIENT (compensation, via commande-service) | 200 · 404 |
| GET | `/api/categories` · `/api/categories/{id}` | public | 200 · 404 |
| POST · PUT · DELETE | `/api/categories[/{id}]` | ADMIN | 201/200/204 · 409 |

Swagger : http://localhost:8083/swagger-ui.html

## Les 3 parcours à savoir expliquer

**1. Un vendeur crée un produit** (`POST /api/produits`)
1. La Gateway vérifie le jeton, puis `SecurityConfig` le revérifie ici.
2. `@PreAuthorize("hasAnyRole('VENDEUR','ADMIN')")` : un client reçoit 403.
3. `ProduitService.creer` appelle `BoutiqueClient.getBoutique(id)` → **appel synchrone** à boutique-service.
4. Boutique inexistante → 404 · non validée → 409 · d'un autre vendeur → 403 · service en panne → 503.
5. Le produit est enregistré, réponse **201 Created**.

**2. Un client commande** (commande-service appelle `PATCH /api/produits/{id}/reservation`)
- Stock insuffisant ou produit pas EN_VENTE → **409**.
- Sinon : `quantiteStock` baisse, `quantiteReservee` augmente. À 0 → statut `RUPTURE`.
- `@Version` sur `Produit` : si deux clients réservent en même temps, le second reçoit 409 au lieu de survendre.
- Si un autre produit de la commande est en rupture, commande-service appelle `PATCH /liberation` pour rendre ce stock (compensation).

**3. Le paiement est refusé ou validé** (événements RabbitMQ)
- `PaiementEventListener` reçoit le message dans la file `produit.paiement-refuse`.
- `libererStock` remet les quantités en stock. Personne n'attend de réponse : c'est **asynchrone**.
- `paiement.valide` fait l'inverse : la réservation devient une vente (`confirmerStock`).

## Questions probables du validateur

| Question | Réponse courte |
|---|---|
| Pourquoi des DTO ? | Ne pas exposer l'entité, valider les entrées (`@Valid`), éviter les boucles JSON Categorie ↔ Produit. |
| Pourquoi `FetchType.LAZY` ? | La catégorie n'est chargée que si on y accède. Le mapping se fait dans la transaction du service. |
| Pourquoi pas de clé étrangère vers la boutique ? | Elle est dans une autre base (boutique-service). Entre services : un identifiant + un appel API. |
| Que se passe-t-il si boutique-service est arrêté ? | Le circuit breaker Resilience4j appelle le fallback → statut INDISPONIBLE → 503. |
| Comment le jeton arrive à boutique-service ? | `FeignConfig` recopie l'en-tête `Authorization` dans l'appel Feign. |
| Où sont le port et la base ? | Pas ici : dans le Config Server (`produit-service.yml`). |
| Comment les rôles Keycloak deviennent `hasRole` ? | `JwtAuthConverter` lit `realm_access.roles` et ajoute le préfixe `ROLE_`. |
| Pourquoi la réservation est synchrone et la libération asynchrone ? | La commande doit savoir tout de suite s'il y a du stock ; la libération peut se faire plus tard. |

## Lancer seul (développement)

Prérequis démarrés : MySQL, RabbitMQ, Keycloak, config-server, eureka-server.

```bash
cd Backend/produit-service
mvn spring-boot:run
```
