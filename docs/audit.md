# Audit d'accessibilité et de sécurité

2 janvier 2027, avant la v1.0.0

## Accessibilité

| Contrôle | Comment | Résultat |
| --- | --- | --- |
| Règles automatiques | axe-core sur les 9 pages, à chaque pull request (`front/e2e/audit.spec.ts`) | Aucune erreur |
| Parcours au clavier | À la main, sans souris | OK |

axe-core ne trouve qu'une partie des problèmes. Le parcours au clavier en a montré deux, corrigés :

- Le bouton vert ne montrait pas qu'il avait le focus
- Après un changement de page, le focus était perdu. Il va maintenant sur le contenu de la nouvelle page

### Parcours au clavier

- [X] Créer un compte et se connecter
- [X] Chercher un jeu, le choisir et l'ajouter
- [X] Modifier la note, puis annuler avec le bouton : le focus revient sur " Modifier "
- [X] Retirer un jeu
- [X] Filtrer la collection, puis effacer les filtres
- [X] Le focus se voit toujours, et l'on peut toujours continuer

## Sécurité

| Risque | Protection |
| --- | --- |
| Script injecté dans une page | Angular échappe les textes, et la Content Security Policy refuse tout script qui ne vient pas de nos fichiers |
| Session volée | Cookie illisible en JavaScript (`HttpOnly`) |
| Requête envoyée depuis un autre site | Cookie `SameSite=Lax` et jeton CSRF |
| Lecture des données d'un autre joueur | Le nom vient de la session, jamais de la requête, et des tests le vérifient |
| Mot de passe divulgué | Haché avec bcrypt, jamais renvoyé ni écrit dans les logs |
| Secret IGDB divulgué | Côté API seulement, absent de Git |
| Dépendance vulnérable | Alertes Dependabot et `npm audit` : 0 vulnérabilité trouvée|
| Mots de passe essayés à la chaîne | 5 essais par nom, puis 15 minutes de blocage |

### Ce qui reste

| Limite | Décision |
| --- | --- |
| Les essais sont comptés par nom, pas par adresse IP | Accepté : quelqu'un peut bloquer le compte d'un autre pendant 15 minutes, mais pas y entrer |
| La page peut être affichée dans le cadre d'un autre site | En-tête à ajouter avec le serveur web (issue 16) |
| Le cookie n'est pas réservé au HTTPS | À régler avec le serveur web (issue 16) |
| Une image peut venir de n'importe quelle adresse | Accepté : un joueur peut saisir l'adresse de son image, et une image n'exécute rien |
