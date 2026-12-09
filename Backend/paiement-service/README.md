# MS5 · paiement-service

**Responsable : Houcemedine Banneni** · Port **8085** · Base **PostgreSQL `paiement_db`**

Paiement **simulé** d'une commande (aucune vraie banque), puis émission de la facture.

## Les deux tables

| Table | Rôle | Relation |
|---|---|---|
| `paiement` | Commande, client, montant, mode, statut, référence unique | 1 paiement → 0..1 facture |
| `facture` | Numéro unique, HT, TVA 19 %, TTC | clé étrangère `paiement_id` (unique) |

## Le parcours

1. **Asynchrone** : `commande.creee` reçu → paiement `EN_ATTENTE` (référence `PAY-XXXXXXXX`).
2. Le client le retrouve : `GET /api/paiements?commandeId=12`.
3. Il confirme : `POST /api/paiements/{id}/confirmation` → **synchrone** vers commande-service (la commande attend-elle toujours ?).
4. Simulation : carte se terminant par **0002** → refusée ; sinon validée. E_DINAR → validé.
5. Validé → facture (HT = TTC / 1,19) + publie `paiement.valide`. Refusé → publie `paiement.refuse`.

## API REST (CLIENT propriétaire, ADMIN)

| Méthode | URI | Codes |
|---|---|---|
| GET | `/api/paiements?commandeId=` | 200 |
| GET | `/api/paiements/{id}` | 200 · 403 · 404 |
| POST | `/api/paiements/{id}/confirmation` | 200 · 409 · 503 |
| PATCH | `/api/paiements/{id}/annulation` | 200 · 409 |
| GET | `/api/paiements/{id}/facture` | 200 · 404 |

Exemple de confirmation :
```json
{ "mode": "CARTE", "numeroCarte": "4242 4242 4242 4242" }
```

## Communication

| Type | Avec |
|---|---|
| Synchrone (appelle) | commande-service `GET /api/commandes/{id}` |
| Asynchrone (consomme) | `commande.creee` |
| Asynchrone (publie) | `paiement.valide`, `paiement.refuse` (avec lignes, adresse, boutique) |

## Questions probables

| Question | Réponse |
|---|---|
| Pourquoi PostgreSQL ? | Transactions ACID et montants exacts (`BigDecimal`, 3 décimales). |
| Pourquoi l'événement contient les lignes et l'adresse ? | Les consommateurs (produit, livraison) n'ont pas de jeton : ils ne peuvent pas rappeler commande-service. |
| Message `commande.creee` reçu deux fois ? | `existsByCommandeId` : pas de doublon (traitement idempotent). |
| Payer une commande annulée ? | Impossible : la commande est relue au moment du paiement (409). |
| Comment est calculée la TVA ? | Le montant est TTC ; HT = TTC / 1,19 ; TVA = TTC − HT. |
