# MS6 · livraison-service

**Responsable : Syrine Ayedi** · Port **8086** · Base **MySQL `livraison_db`**

Une commande payée devient une livraison, suivie étape par étape jusqu'au client.

## Les deux tables

| Table | Rôle | Relation |
|---|---|---|
| `livraison` | Commande (unique), client, boutique, adresse, transporteur, n° de suivi, statut | 1 livraison → 0..* suivis (composition) |
| `suivi_colis` | Une étape datée (« Expédié », « Livré »...) | clé étrangère `livraison_id` |

Statuts, sans retour en arrière : `A_PREPARER → EXPEDIEE → LIVREE`.

## Le parcours

1. **Asynchrone** : `paiement.valide` reçu → livraison `A_PREPARER` + premier suivi.
2. Le vendeur expédie : `PATCH /api/livraisons/{id}/statut` avec transporteur et n° de suivi.
   **Synchrone** vers boutique-service : est-il le propriétaire de la boutique ? Puis publie `livraison.expediee`.
3. Le vendeur marque livré → publie `livraison.livree` → la commande passe LIVREE, le client peut noter.

## API REST

| Méthode | URI | Rôle | Codes |
|---|---|---|---|
| GET | `/api/livraisons?commandeId=&boutiqueId=` | client (les siennes), vendeur (sa boutique), admin | 200 · 403 |
| GET | `/api/livraisons/{id}` | idem | 200 · 403 · 404 |
| PATCH | `/api/livraisons/{id}/statut` | VENDEUR propriétaire | 200 · 403 · 409 |
| GET | `/api/livraisons/{id}/suivis` | idem lecture | 200 |
| POST | `/api/livraisons/{id}/suivis` | VENDEUR propriétaire | 201 · 409 |

Exemple d'expédition :
```json
{ "statut": "EXPEDIEE", "transporteur": "Aramex", "numeroSuivi": "TN123456" }
```

## Communication

| Type | Avec |
|---|---|
| Synchrone (appelle) | boutique-service `GET /api/boutiques/{id}` |
| Asynchrone (consomme) | `paiement.valide` |
| Asynchrone (publie) | `livraison.expediee`, `livraison.livree` |

## Questions probables

| Question | Réponse |
|---|---|
| Qui crée la livraison ? | Personne à la main : l'événement `paiement.valide`. |
| Pourquoi garder `boutiqueId` ? | Pour vérifier que le vendeur qui expédie est le propriétaire (appel à boutique-service). |
| Peut-on passer de A_PREPARER à LIVREE ? | Non : 409. Il faut d'abord expédier. |
| Pourquoi `@OrderBy("date ASC")` ? | L'historique du colis est toujours renvoyé dans l'ordre chronologique. |
