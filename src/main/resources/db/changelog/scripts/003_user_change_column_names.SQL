--liquibase formated sql
--changeset user:003

ALTER TABLE users
RENAME COLUMN createdat TO created_at;

ALTER TABLE users
RENAME COLUMN lastupdatedat to last_updated_at;

ALTER TABLE users
RENAME COLUMN externalid to external_id;
