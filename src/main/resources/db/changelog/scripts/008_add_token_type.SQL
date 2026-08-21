--liquibase formated SQL
--changeset verification_token:003

ALTER TABLE verification_tokens ADD COLUMN type VARCHAR(50);

UPDATE verification_tokens SET type = 'EMAIL_VERIFICATION';

ALTER TABLE verification_tokens ALTER COLUMN type SET NOT NULL;