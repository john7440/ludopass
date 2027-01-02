# LudoPass

Ma ludothèque de jeux vidéo : ranger ses jeux, suivre leur avancement et choisir le prochain

## Où en est le projet

En construction (La v1.0 est prévue pour le 10 janvier 2027)

- [Tableau kanban](https://github.com/users/john7440/projects/2)
- [Milestones](https://github.com/john7440/ludopass/milestones)
- [Cadrage : besoin, périmètre et organisation](docs/cadrage.md)

## Technologies

| Partie | Choix |
| --- | --- |
| API | Spring Boot 4.2, Java 21 |
| Front | Angular 22 |
| Base de données | PostgreSQL, Flyway |
| Livraison | Docker Compose, GitHub Actions |

## Lancer le projet

Copier `.env.example` en `.env`, puis remplir les valeurs.
La recherche de jeux demande un identifiant et un secret IGDB, créés sur la [console Twitch](https://dev.twitch.tv/console/apps). 
Sans eux, le reste de l'application fonctionne.

### Base de données

Il faut Docker :

```
docker compose up -d db
```

Flyway crée les tables au démarrage de l'API.

### API

Il faut Java 21:

```
cd api
./mvnw spring-boot:run
```

L'API répond sur http://localhost:8080/actuator/health

| Requête | Effet |
| --- | --- |
| `POST /api/accounts` | Crée un compte |
| `POST /api/login`, `POST /api/logout` | Ouvre et ferme la session |
| `GET /api/me` | Le compte connecté |
| `GET /api/games?page=0&size=20` | Liste paginée, triée par titre |
| `GET /api/games/{id}` | Un jeu |
| `POST /api/games` | Ajoute un jeu |
| `GET /api/igdb/games?title=zelda` | Cherche un jeu dans IGDB |
| `POST /api/igdb/games/{igdbId}` | Copie un jeu d'IGDB dans le catalogue |
| `GET /api/library?status=PLAYING&platform=PC&title=zelda&sort=RATING&page=0&size=20` | Ma collection, filtrée et triée (`TITLE`, `RATING` ou `ADDED`) |
| `POST /api/library` | Range un jeu dans ma collection |
| `PUT /api/library/{id}/progress` | Change le statut, la note et le temps de jeu |
| `DELETE /api/library/{id}` | Retire un jeu de ma collection |
| `GET /api/dashboard` | Mes chiffres : jeux par statut, temps, note moyenne, jeux terminés par mois |

>Sans connexion, l'API répond 401, sauf pour créer un compte et se connecter.

### Front

Il faut Node 22, 24 ou 26 (L'API doit être lancée à côté !) :

```
cd front
npm install
npm start
```

L'application est sur http://localhost:4200

Le parcours principal est aussi testé dans un vrai navigateur, avec une base vide et un faux IGDB. 
> Il faut d'abord arrêter l'API et le front, car le test utilise les mêmes ports

```
cd front
npx playwright install chromium
npm run e2e
```

## Lancer les tests

Docker doit être lancé : les tests de l'API démarrent leur propre PostgreSQL.

```
cd api
./mvnw verify
```

```
cd front
npx prettier --check src e2e playwright.config.mjs
npm test -- --watch=false
```

La **CI** lance ces **vérifications à chaque pull request**.