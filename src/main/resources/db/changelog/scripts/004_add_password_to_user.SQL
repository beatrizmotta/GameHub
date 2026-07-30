--liquibase formated SQL
--changeset user:004

ALTER TABLE users
ADD COLUMN password VARCHAR(100);