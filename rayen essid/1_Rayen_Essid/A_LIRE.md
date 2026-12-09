# À lire · Rayen Essid

| | |
|---|---|
| Membre | **Rayen Essid** |
| Microservice | **MS1 · panier-service** (dossier `Backend\panier-service`) |
| Port | **8081** |
| Base de données | MySQL `panier_db` |

Le panier du client : ajouter, modifier, retirer des produits avant de commander.

## Les deux tables

| Table | Rôle |
|---|---|
| `panier` | Un panier par client (`clientId` = identifiant Keycloak, unique) |
| `ligne_panier` | Un produit et sa quantité |

Relation : 1 panier → 0..* lignes (composition). `ligne_panier` porte la clé étrangère `panier_id`. Règle : un panier = une seule boutique (`Panier.boutiqueId`).

## Avec qui le service communique

| Type | Avec | Quand |
|---|---|---|
| Synchrone (appelle) | produit-service `GET /api/produits/{id}` | à chaque ajout ou changement de quantité : prix, statut, stock |
| Synchrone (appelé par) | commande-service `GET /api/paniers/{clientId}` | au moment de passer commande |
| Asynchrone (consomme) | événement `commande.creee` | le panier du client est vidé |

Synchrone = appel REST (OpenFeign), on attend la réponse. Asynchrone = événement RabbitMQ, personne n'attend.

## À faire avant la validation

Lis le `README.md` du service (`Backend\panier-service\README.md`) : il détaille le code paquet par paquet, l'API REST
et les questions probables avec leurs réponses. **Le validateur posera des questions sur ce code
(critère « Compréhension du code », 3 points).** Tu dois pouvoir expliquer les deux tables, chaque endpoint et chaque communication ci-dessus.

Ce dossier ne contient que ton microservice. Pour le lancer avec le reste (Gateway, Keycloak, bases, front), il faut aussi le dossier `7_Commun_equipe`.
