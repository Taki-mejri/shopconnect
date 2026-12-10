# MS4 · commande-service

**Responsable : Chams Gabsi** · Port **8084** · Base **MySQL `commande_db`**

Transforme le panier en commande, réserve le stock, puis suit le statut jusqu'à la livraison.

## Les deux tables

| Table | Rôle | Relation |
|---|---|---|
| `commande` | Client, boutique, adresse, montant, statut | 1 commande → 1..* lignes (composition) |
| `ligne_commande` | Produit, quantité, **prix figé** à la commande | clé étrangère `commande_id` |

Statuts : `EN_ATTENTE_PAIEMENT → PAYEE → EXPEDIEE → LIVREE`, ou `ANNULEE`.

## Passer commande (`POST /api/commandes`) — à savoir expliquer

1. **Synchrone** : lire le panier (`PanierClient`).
2. **Synchrone** : réserver le stock de chaque produit (`ProduitClient.reserver`). Le prix renvoyé par produit-service fait foi.
3. Si un produit échoue (rupture → 409), on **rend** le stock déjà réservé (`compenser` → `/liberation`) : c'est une **compensation** (saga).
4. Enregistrer la commande `EN_ATTENTE_PAIEMENT`.
5. **Asynchrone** : publier `commande.creee` → paiement-service crée le paiement, panier-service vide le panier.

## API REST

| Méthode | URI | Rôle | Codes |
|---|---|---|---|
| POST | `/api/commandes` | CLIENT | 201 · 400 · 409 · 503 |
| GET | `/api/commandes/{id}` | client propriétaire, VENDEUR, ADMIN | 200 · 403 · 404 |
| GET | `/api/commandes?boutiqueId=` | client = les siennes ; vendeur = `boutiqueId` | 200 · 409 |
| PATCH | `/api/commandes/{id}/annulation` | CLIENT propriétaire | 200 · 403 · 409 |

## Communication

| Type | Avec |
|---|---|
| Synchrone (appelle) | panier-service, produit-service (réservation, libération) |
| Synchrone (appelé par) | paiement-service, avis-service (`GET /api/commandes/{id}`) |
| Asynchrone (publie) | `commande.creee` |
| Asynchrone (consomme) | `paiement.valide` → PAYEE · `paiement.refuse` → ANNULEE · `livraison.expediee` → EXPEDIEE · `livraison.livree` → LIVREE |

## Questions probables

| Question | Réponse |
|---|---|
| Pourquoi la réservation est synchrone ? | Le client doit savoir tout de suite si la commande est possible. |
| Que se passe-t-il si le 2e produit est en rupture ? | Le 1er est libéré (compensation), aucune commande n'est créée, 409. |
| Pourquoi figer le prix dans la ligne ? | Le prix du catalogue peut changer ; la commande garde le prix payé. |
| Pourquoi des événements pour le statut ? | commande-service n'a pas à attendre paiement ni livraison : ils le préviennent. |
| Si RabbitMQ est arrêté au moment d'un paiement ? | Le message reste dans la file durable dès que RabbitMQ revient ; rien n'est perdu côté files. |
