-- Pour trouver « Pokémon » en tapant « pokemon »
CREATE EXTENSION IF NOT EXISTS unaccent;

-- Ordre alphabétique français : « Élite » entre « Doom » et « Fez », et non après « Zelda »
ALTER TABLE game ALTER COLUMN title TYPE VARCHAR(200) COLLATE "fr-x-icu";