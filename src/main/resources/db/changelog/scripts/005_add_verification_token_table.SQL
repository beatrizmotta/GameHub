--liquibase formated SQL
--changeset verification_token:001

CREATE TABLE verification_tokens (
    id uuid PRIMARY KEY UNIQUE NOT NULL,
    created_date timestamp,
    expiry_date timestamp,
    user_id SERIAL REFERENCES users (id),
    is_valid boolean
)