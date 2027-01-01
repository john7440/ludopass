# Cadrage : LudoPass

Version du 24 décembre 2026

## 1. Le besoin

**LudoPass** est une ludothèque personnelle.

Un joueur possède des jeux sur plusieurs plateformes et ne sait plus ce qu'il a, ce qu'il a commencé, ni ce qu'il a envie de faire ensuite.

**Objectif** : ranger ses jeux au même endroit, suivre leur avancement et choisir le prochain.

**Objectif de méthode** : mener un petit projet complet avec un tableau kanban, des milestones, des pull requests et une CI dès la première semaine.

## 2. Le périmètre

| Inclus | Exclu |
| --- | --- |
| Comptes et collection personnelle | Amis, partage, commentaires |
| Statuts : envie, à jouer, en cours, terminé, abandonné | Prix, achats, liens vers les boutiques |
| Note, temps de jeu, date de fin | Synchronisation avec Steam, PlayStation ou Xbox |
| Recherche dans IGDB et ajout à la main | Recommandations automatiques |
| Filtres et tableau de bord | Application mobile |

Règle : une nouvelle idée devient une issue dans le Backlog. Elle n'entre dans une milestone que si une autre en sort.

## 3. Les choix techniques

| Partie | Choix | Raison |
| --- | --- | --- |
| API | Spring Boot 4.2, Java 21 | Version à jour, avec des correctifs gratuits |
| Front | Angular 22 | Front séparé, ce que Distopia ne permettait pas |
| Base | PostgreSQL | Déjà utilisé dans SpringApiRest |
| Schéma | Flyway | Évolutions versionnées, ce qui manquait à Distopia |
| Jeux | API IGDB (voir docs/decisions/0002-igdb-plutot-que-rawg.md) | Grand catalogue, gratuit pour un projet non commercial |
| Connexion | Session par cookie HttpOnly (voir docs/decisions/0001-session-ou-jwt.md) | Front et API sur la même adresse, aucun jeton lisible en JavaScript |
| Livraison | Docker Compose, GitHub Actions | Démarrage en une commande, vérification à chaque pull request |

## 4. Le modèle de données

| Table | Contenu | Règle principale |
| --- | --- | --- |
| `app_user` | nom, mot de passe haché| Nom unique, sans tenir compte des majuscules |
| `game` | titre, date de sortie, image, `igdb_id` facultatif | `igdb_id` unique s'il existe |
| `library_entry` | utilisateur, jeu, plateforme, statut, note, temps de jeu, date de fin | Une seule ligne par utilisateur, jeu et plateforme |

## 5. Le planning

| Milestone | Échéance | Résultat visible |
| --- | --- | --- |
| v0.1 Socle | 3 janvier 2027 | Un jeu saisi à la main est enregistré et affiché, la CI est verte |
| v0.2 Ma collection | 5 janvier 2027 | Chacun gère sa collection et trouve ses jeux dans IGDB |
| v1.0 Version publiée | 10 janvier 2027 | Application testée, accessible, documentée |

Si une échéance ne tient pas, on réduit le périmètre avant de repousser la date. Dans tous les cas, l'écart est noté dans le bilan.

**À sortir en premier** : le graphique par mois, puis le tri de la collection.

## 6. L'organisation

### Le tableau

| Colonne | Une carte y entre quand | Limite |
| --- | --- | --- |
| Backlog | l'idée est notée | |
| Todo | l'issue est claire et dans la milestone en cours | |
| In Progress | la branche est créée | 2 cartes |
| In Review | la pull request est ouverte | 2 cartes |
| Done | la pull request est fusionnée | |

### Le parcours d'une issue

1. Prendre la première carte de « Todo » et la passer en « In Progress ».
2. Créer la branche indiquée dans l'issue, depuis `main`.
3. Faire de petits commits : `feat(library): add the status filter`.
4. Ouvrir une pull request avec `Closes #12` dans la description, et passer la carte en « In Review ».
5. Relire son propre code, attendre la CI verte, puis fusionner.

### Quand une issue est-elle terminée ?

- Tous les critères d'acceptation sont cochés.
- Les tests sont écrits et la CI est verte.
- Le résultat a été essayé à la main dans le navigateur.
- La documentation est à jour si le comportement a changé.

### Chaque dimanche, 15 minutes

Fermer ce qui est fini, regarder l'avancement de la milestone, choisir les cartes de la semaine, et écrire trois lignes dans `docs/journal.md` : fait, bloqué, suite.

## 7. Les risques

| Risque | Réponse |
| --- | --- |
| IGDB en panne ou fermé | Données copiées en base, ajout à la main toujours possible |
| Secret IGDB divulgué | Secret côté API seulement, absent de Git et des logs |
| Périmètre qui grossit | Liste des exclusions, règle « une entre, une sort » |
| Manque de temps en janvier | Issues de deux ou trois soirées, liste de ce qui sort en premier |
| Révisions du titre négligées | Fin du projet le 10 janvier, 3 mois avant l'examen |
