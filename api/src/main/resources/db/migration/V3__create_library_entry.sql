CREATE TABLE library_entry (id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,user_id  BIGINT NOT NULL REFERENCES app_user (id) ON DELETE CASCADE,
  game_id  BIGINT NOT NULL REFERENCES game (id),platform VARCHAR(20) NOT NULL,status   VARCHAR(20) NOT NULL,
  added_at TIMESTAMPTZ NOT NULL DEFAULT now(),CONSTRAINT uk_library_entry UNIQUE (user_id, game_id, platform),
  CONSTRAINT ck_library_entry_platform CHECK (platform IN ('PC', 'PLAYSTATION', 'XBOX', 'NINTENDO', 'MOBILE', 'OTHER')),
  CONSTRAINT ck_library_entry_status CHECK (status IN ('WISHLIST', 'TO_PLAY', 'PLAYING', 'FINISHED', 'DROPPED')));