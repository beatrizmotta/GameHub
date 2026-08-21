--liquibase formated SQL
--changeset verification_token:002

ALTER TABLE verification_tokens DROP COLUMN created_date;
ALTER TABLE verification_tokens RENAME COLUMN is_valid TO was_used;