# À lire · Houcemedine Banneni

| | |
|---|---|
| Membre | **Houcemedine Banneni** |
| Microservice | **MS5 · paiement-service** (dossier `Backend\paiement-service`) |
| Port | **8085** |
| Base de données | PostgreSQL `paiement_db` |

Paiement simulé d'une commande (aucune vraie banque), puis émission de la facture.

## Les deux tables

| Table | Rôle |
|---|---|
| `paiement` | Commande, client, montant, mode, statut, référence unique |
| `facture` | Numéro unique, HT, TVA 19 %, TTC |

Relation : 1 paiement → 0..1 facture. `facture` porte la clé étrangère `paiement_id` (unique).

## Avec qui le service communique

| Type | Avec | Quand |
|---|---|---|
| Synchrone (appelle) | commande-service `GET /api/commandes/{id}` | à la confirmation : la commande attend-elle toujours son paiement ? |
| Asynchrone (consomme) | `commande.creee` | création du paiement EN_ATTENTE |
| Asynchrone (publie) | `paiement.valide`, `paiement.refuse` | avec les lignes, l'adresse et la boutique |

Synchrone = appel REST (OpenFeign), on attend la réponse. Asynchrone = événement RabbitMQ, personne n'attend.

## À faire avant la validation

Lis le `README.md` du service (`Backend\paiement-service\README.md`) : il détaille le code paquet par paquet, l'API REST
et les questions probables avec leurs réponses. **Le validateur posera des questions sur ce code
(critère « Compréhension du code », 3 points).** Tu dois pouvoir expliquer les deux tables, chaque endpoint et chaque communication ci-dessus.

Ce dossier ne contient que ton microservice. Pour le lancer avec le reste (Gateway, Keycloak, bases, front), il faut aussi le dossier `7_Commun_equipe`.
