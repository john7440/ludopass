ALTER TABLE library_entry
    ADD COLUMN rating INTEGER,
    ADD COLUMN hours_played INTEGER,
    ADD COLUMN finished_on DATE,
    ADD CONSTRAINT ck_library_entry_rating CHECK (rating BETWEEN 1 AND 10),
    ADD CONSTRAINT ck_library_entry_hours_played CHECK (hours_played BETWEEN 0 AND 99999),
    ADD CONSTRAINT ck_library_entry_finished_on CHECK (finished_on IS NULL OR status = 'FINISHED');