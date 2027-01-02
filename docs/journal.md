# Journal

## 27 décembre 2026

- **Fait** : issues 1 à 5 (le dépôt, les squelettes de l'API et du front, la CI et la base de données)
- **Bloqué** : port 5432 déjà pris (passage au 5433), Maven lancé avec Java 17 au lieu du 21
- **Suite** : issues 6 et 7, pour finir la v0.1 avant le 3 janvier (avancé au 28 décembre)

## 1er janvier 2027

- **Fait** : issues 6 à 12, versions v0.1.0 et v0.2.0 publiées, la v0.2 avec 4 jours d'avance
- **Bloqué** : inscription impossible sur RAWG, remplacé par IGDB (décision 0002)
- **Appris** : essayer avec de vraies données a montré des jeux de fans dans la recherche, ce que les tests ne voyaient pas (issue 34)
- **Suite** : dashboard, test e2e, audit et Docker pour la v1.0


## 2 janvier 2027

- **Fait** : dashboard, test e2e, audit, limite des essais de connexion (issue 38) et recherche améliorée pour avoir les jeux officiel en 1er(issue 34)
- **Bloqué** : j'avais Caffeine déclaré en `runtime`, donc invisible à la compilation. Et IGDB refusait le premier filtre, alors que le test était vert : il vérifiait le texte envoyé, pas la réponse
- **Appris** : compter un essai de connexion avant de vérifier le mot de passe, sinon des essais simultanés passent. Et regarder les vraies données avant de choisir : le type d'IGDB ne suffit pas, le nombre de votes oui
- **Suite** : Docker Compose (issue 16), puis la v1.0.0 (note: je suis largement en avance sur mon planning)