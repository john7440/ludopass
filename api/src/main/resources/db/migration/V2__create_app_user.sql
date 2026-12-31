CREATE TABLE app_user (id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY, username VARCHAR(30) NOT NULL,
       password_hash VARCHAR(60) NOT NULL, CONSTRAINT ck_app_user_username CHECK (username ~ '^[A-Za-z0-9_-]{3,30}$'));

CREATE UNIQUE INDEX uk_app_user_username ON app_user (upper(username));