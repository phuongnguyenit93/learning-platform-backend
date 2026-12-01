-- Run once AFTER 01_schema.sql. Application data is populated separately.
INSERT INTO LANGUAGE (CODE, NAME, IS_ACTIVE) VALUES
    ('vi', 'Tiếng Việt', 1),
    ('en', 'English', 1);

INSERT INTO APP_ROLE (CODE) VALUES ('USER'), ('ADMIN');
