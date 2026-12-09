# À lire · Syrine Ayedi

| | |
|---|---|
| Membre | **Syrine Ayedi** |
| Microservice | **MS6 · livraison-service** (dossier `Backend\livraison-service`) |
| Port | **8086** |
| Base de données | MySQL `livraison_db` |

Une commande payée devient une livraison, suivie étape par étape jusqu'au client.

## Les deux tables

| Table | Rôle |
|---|---|
| `livraison` | Commande (unique), client, boutique, adresse, transporteur, n° de suivi, statut |
| `suivi_colis` | Une étape datée (« Expédié », « Livré »...) |

Relation : 1 livraison → 0..* suivis (composition). `suivi_colis` porte la clé étrangère `livraison_id`. Statuts, sans retour en arrière : A_PREPARER → EXPEDIEE → LIVREE.

## Avec qui le service communique

| Type | Avec | Quand |
|---|---|---|
| Synchrone (appelle) | boutique-service `GET /api/boutiques/{id}` | le vendeur qui expédie est-il le propriétaire de la boutique ? |
| Asynchrone (consomme) | `paiement.valide` | création de la livraison A_PREPARER et du premier suivi |
| Asynchrone (publie) | `livraison.expediee`, `livraison.livree` | commande-service met à jour le statut de la commande |

Synchrone = appel REST (OpenFeign), on attend la réponse. Asynchrone = événement RabbitMQ, personne n'attend.

## À faire avant la validation

Lis le `README.md` du service (`Backend\livraison-service\README.md`) : il détaille le code paquet par paquet, l'API REST
et les questions probables avec leurs réponses. **Le validateur posera des questions sur ce code
(critère « Compréhension du code », 3 points).** Tu dois pouvoir expliquer les deux tables, chaque endpoint et chaque communication ci-dessus.

Ce dossier ne contient que ton microservice. Pour le lancer avec le reste (Gateway, Keycloak, bases, front), il faut aussi le dossier `7_Commun_equipe`.
