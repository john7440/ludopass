-- IGDB remplace RAWG (voir docs/decisions/0002-igdb-plutot-que-rawg.md)
ALTER TABLE game RENAME COLUMN rawg_id TO igdb_id;
ALTER TABLE game RENAME CONSTRAINT uk_game_rawg_id TO uk_game_igdb_id;
