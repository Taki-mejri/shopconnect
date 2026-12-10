# À lire · Chams Gabsi

| | |
|---|---|
| Membre | **Chams Gabsi** |
| Microservice | **MS4 · commande-service** (dossier `Backend\commande-service`) |
| Port | **8084** |
| Base de données | MySQL `commande_db` |

Transforme le panier en commande, réserve le stock, puis suit le statut jusqu'à la livraison.

## Les deux tables

| Table | Rôle |
|---|---|
| `commande` | Client, boutique, adresse, montant, statut |
| `ligne_commande` | Produit, quantité, prix figé à la commande |

Relation : 1 commande → 1..* lignes (composition). `ligne_commande` porte la clé étrangère `commande_id`. Statuts : EN_ATTENTE_PAIEMENT → PAYEE → EXPEDIEE → LIVREE, ou ANNULEE.

## Avec qui le service communique

| Type | Avec | Quand |
|---|---|---|
| Synchrone (appelle) | panier-service | lire le panier au moment de passer commande |
| Synchrone (appelle) | produit-service (`/reservation`, `/liberation`) | réserver le stock ; le rendre si un produit échoue (compensation) |
| Synchrone (appelé par) | paiement-service, avis-service `GET /api/commandes/{id}` | relire la commande |
| Asynchrone (publie) | `commande.creee` | paiement-service crée le paiement, panier-service vide le panier |
| Asynchrone (consomme) | `paiement.valide`, `paiement.refuse` | la commande passe PAYEE ou ANNULEE |
| Asynchrone (consomme) | `livraison.expediee`, `livraison.livree` | la commande passe EXPEDIEE ou LIVREE |

Synchrone = appel REST (OpenFeign), on attend la réponse. Asynchrone = événement RabbitMQ, personne n'attend.

## À faire avant la validation

Lis le `README.md` du service (`Backend\commande-service\README.md`) : il détaille le code paquet par paquet, l'API REST
et les questions probables avec leurs réponses. **Le validateur posera des questions sur ce code
(critère « Compréhension du code », 3 points).** Tu dois pouvoir expliquer les deux tables, chaque endpoint et chaque communication ci-dessus.

Ce dossier ne contient que ton microservice. Pour le lancer avec le reste (Gateway, Keycloak, bases, front), il faut aussi le dossier `7_Commun_equipe`.
