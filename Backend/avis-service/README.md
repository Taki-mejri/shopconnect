# MS7 · avis-service (service commun)

**Responsable : toute l'équipe** · Port **8087** · Base **MongoDB `avis_db`**

Avis des clients sur les produits reçus, réponses des vendeurs, **diffusés en temps réel (WebSocket)**.

## Technologie avancée

| Technologie | Où | Pourquoi |
|---|---|---|
| **WebSocket + STOMP** | `websocket/WebSocketConfig`, `DiffusionAvis` | Le serveur pousse chaque nouvel avis ou réponse aux navigateurs abonnés, sans rafraîchir |
| **Agrégation MongoDB** | `AvisService.moyenne` | La moyenne et le nombre d'avis sont calculés par la base (`$match` + `$group`) |
| **Document imbriqué + index unique** | `Avis` / `ReponseAvis`, `@CompoundIndex` | Les réponses sont stockées dans l'avis ; un seul avis par produit et par commande |

## Les deux "tables" (collections MongoDB)

| Document | Rôle | Relation |
|---|---|---|
| `Avis` (collection `avis`) | produit, client, commande, boutique, note 1-5, commentaire, statut | 1 avis → 0..* réponses |
| `ReponseAvis` (imbriqué) | réponse du vendeur | n'existe pas sans son avis |

## API REST

| Méthode | URI | Rôle | Codes |
|---|---|---|---|
| GET | `/api/avis?produitId=` ou `?boutiqueId=` | public | 200 |
| GET | `/api/avis/produits/{id}/moyenne` | public | 200 |
| POST | `/api/avis` | CLIENT (produit reçu) | 201 · 403 · 409 · 503 |
| POST | `/api/avis/{id}/reponses` | VENDEUR de la boutique | 201 · 403 · 404 |
| PATCH | `/api/avis/{id}/moderation` | ADMIN | 200 · 404 |

## Temps réel

Connexion STOMP : `ws://localhost:<GATEWAY_PORT>/ws`. Abonnements :
`/topic/produits/{produitId}` (page produit) et `/topic/boutiques/{boutiqueId}` (tableau de bord vendeur).

## Communication

| Type | Avec | Quand |
|---|---|---|
| Synchrone | commande-service | avant un avis : commande du client, LIVREE, contient le produit |
| Synchrone | boutique-service | avant une réponse : le vendeur est-il propriétaire ? |

## Questions probables

| Question | Réponse |
|---|---|
| Pourquoi MongoDB ? | Avis = documents flexibles, réponses imbriquées, agrégations rapides. |
| Pourquoi imbriquer les réponses ? | On les lit toujours avec l'avis : un seul document, pas de jointure. |
| Comment empêcher deux avis sur le même achat ? | Index unique `(commandeId, produitId)` + vérification avant l'enregistrement. |
| Différence REST / WebSocket ? | REST : le client demande. WebSocket : connexion ouverte, le serveur envoie dès qu'il y a du nouveau. |
| Pourquoi la Gateway route `/ws/**` en `lb:ws://` ? | Elle fait passer la connexion WebSocket vers avis-service trouvé dans Eureka. |
