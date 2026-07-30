--liquibase formated sql
--changeset user:001

CREATE TABLE users (
    id SERIAL PRIMARY KEY ,
    externalId uuid,
    name VARCHAR(200),
    createdAt timestamp NOT NULL,
    lastUpdatedAt timestamp NOT NULL
);