# 1. Session par cookie plutôt que JWT

28 décembre 2026, acceptée

## Contexte

Le front Angular et l'API sont servis sur la même adresse. Il faut savoir qui fait chaque requête.

## Décision

Une session gérée par Spring Security. Le navigateur ne garde qu'un identifiant, dans un cookie HttpOnly et SameSite=Lax.

## Pourquoi pas un JWT

- Un jeton rangé dans le navigateur peut être lu par un script malveillant, pas un cookie HttpOnly
- Une session se ferme tout de suite à la déconnexion, un JWT reste valable jusqu'à son expiration
- Un JWT sert surtout à plusieurs services ou à une application mobile, ce que LudoPass n'a pas

## Conséquences

- Un cookie part tout seul avec chaque requête : la protection CSRF est obligatoire
- Les sessions sont en mémoire : redémarrer l'API déconnecte tout le monde
- Avec plusieurs instances de l'API, il faudrait partager les sessions