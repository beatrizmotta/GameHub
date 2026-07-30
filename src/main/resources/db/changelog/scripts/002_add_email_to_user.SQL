--liquibase formated sql
--changeset user:002

ALTER TABLE users ADD COLUMN email VARCHAR;
