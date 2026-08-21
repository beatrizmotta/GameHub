--liquibase formated SQL
--changeset user:005

ALTER TABLE users
ADD COLUMN is_verified boolean not null default false;