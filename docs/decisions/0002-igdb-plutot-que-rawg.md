# 2. IGDB plutôt que RAWG

1er janvier 2027, acceptée

## Contexte

Le cadrage prévoyait RAWG pour trouver un jeu par son nom. Au moment de l'utiliser, son site chargeait sans fin : impossible de créer un compte, donc d'obtenir une clé.

## Décision

La recherche passe par IGDB, la base de jeux de Twitch.

## Pourquoi

- Gratuit pour un projet non commercial
- L'identifiant et le secret voyagent dans les en-têtes et le corps des requêtes. La clé RAWG, elle, voyageait dans l'URL, donc souvent dans les logs
- IGDB préfère que les données soient copiées chez nous, ce que le cadrage prévoyait déjà

## Conséquences

- Il faut demander un jeton à Twitch, le garder, et le renouveler quand il est refusé
- 4 requêtes par seconde au maximum : les recherches sont gardées une heure en mémoire
- Si IGDB ne répond pas, l'ajout à la main marche toujours
- La colonne `rawg_id` devient `igdb_id` (migration V6)
- Les genres ne sont pas copiés : aucun écran ne les affiche. Ils feront une issue si le besoin arrive
