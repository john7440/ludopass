CREATE TABLE game (
                      id           BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                      title        VARCHAR(200) NOT NULL,
                      release_date DATE,
                      image_url    VARCHAR(500),
                      rawg_id      INTEGER,
                      CONSTRAINT ck_game_title_not_blank CHECK (btrim(title) <> ''),
                      CONSTRAINT uk_game_rawg_id UNIQUE (rawg_id)
);