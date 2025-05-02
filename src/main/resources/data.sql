
-- mok account privileges
GRANT SELECT,INSERT,UPDATE,DELETE ON public.account       TO mok;
GRANT SELECT, INSERT, DELETE ON public.account_role TO mok;
GRANT SELECT,INSERT               ON public.location      TO mok;
GRANT SELECT,INSERT               ON public.login_attempt TO mok;
GRANT SELECT, INSERT, DELETE ON public.password_hash TO mok;
GRANT SELECT, INSERT, DELETE ON public.token TO mok;
GRANT SELECT                      ON public.role          TO mok;


-- moop account privileges
GRANT SELECT                      ON public.account               TO moop;
GRANT SELECT,INSERT               ON public.job_offer_hash        TO moop;
GRANT SELECT                      ON public.domain                TO moop;
GRANT SELECT,INSERT               ON public.job_application       TO moop;
GRANT SELECT,INSERT,UPDATE,DELETE ON public.job_offer             TO moop;
GRANT SELECT,INSERT,DELETE        ON public.job_offer_technology  TO moop;
GRANT SELECT,INSERT               ON public.location              TO moop;
GRANT SELECT,INSERT,UPDATE        ON public.profile               TO moop;
GRANT SELECT,INSERT,DELETE        ON public.profile_location      TO moop;
GRANT SELECT,INSERT,DELETE        ON public.profile_technology    TO moop;
GRANT SELECT,INSERT,UPDATE,DELETE ON public.specialisation        TO moop;
GRANT SELECT,INSERT,UPDATE,DELETE ON public.technology            TO moop;


INSERT INTO location (id, version, created_at, modified_at, name)
VALUES
    ('7de62ad6-e1ca-441e-88bb-6f5559a03d78', 0, NOW(), NULL, 'Warsaw'),
    ('4abb1fb0-7118-48b3-b172-7ec64d792d93', 0, NOW(), NULL, 'Katowice'),
    ('5b2c47fd-8d63-431e-a575-f8c4677b902d', 0, NOW(), NULL, 'Lodz');


INSERT INTO role (id, version, created_at, name) VALUES
                                                          ('cbbeca59-f0b1-48c3-85ce-ff20746bbca5', 0, NOW(), 'ADMIN'),
                                                          ('29c0af74-ce52-4d33-a7ab-0ec85bbd3a35', 0, NOW(), 'MODERATOR'),
                                                          ('94f061d9-4e03-408f-9055-5e95a85e12d7', 0, NOW(), 'CANDIDATE');

-- Hasło: P@ssw0rd!
INSERT INTO account (id, version, created_at, modified_at, login, password_hash, first_name, last_name, email, language, two_factor_enabled, active, verified, is_password_change_required, location_id, blocked_till)
VALUES
    ('6ef852c8-1466-4765-8bea-af45b6ae2b8c', 0, NOW(), NULL, 'admin', '$2a$12$iFSTpnHyid0m0U.Ua81RZePxmtN3F14Mg4Wb1qRSnyLGG722Vy546', 'Admin', 'System', 'admin@example.com', 'en', false, true, true, false, '7de62ad6-e1ca-441e-88bb-6f5559a03d78', NULL),
    ('50ac23a1-a939-401d-9080-d8bcbc2fcf72', 0, NOW(), NULL, 'moderator', '$2a$12$iFSTpnHyid0m0U.Ua81RZePxmtN3F14Mg4Wb1qRSnyLGG722Vy546', 'Moderator', 'System', 'moderator@example.com', 'en', FALSE, true, true, false, '7de62ad6-e1ca-441e-88bb-6f5559a03d78', NULL),
    ('42e1611e-322c-445d-890c-0b961933d4ef', 0, NOW(), NULL, 'jdoe', '$2a$12$iFSTpnHyid0m0U.Ua81RZePxmtN3F14Mg4Wb1qRSnyLGG722Vy546', 'John', 'Doe', 'john.doe@example.com', 'en', true, true, true, false, '7de62ad6-e1ca-441e-88bb-6f5559a03d78', NULL),
    ('e8448ed4-ea54-452e-99ab-ae19a5f28e65', 0, NOW(), NULL, 'asmith', '$2a$12$iFSTpnHyid0m0U.Ua81RZePxmtN3F14Mg4Wb1qRSnyLGG722Vy546', 'Alice', 'Smith', 'alice.smith@example.com', 'pl', false, true, true, true, '7de62ad6-e1ca-441e-88bb-6f5559a03d78', NULL),
    ('53fef3e2-699e-4339-a383-80bce8f6c6c5', 0, NOW(), NULL, 'bob', '$2a$12$iFSTpnHyid0m0U.Ua81RZePxmtN3F14Mg4Wb1qRSnyLGG722Vy546', 'Bob', 'Bom', 'bob.bom@example.com', 'en', false, true, true, false, '7de62ad6-e1ca-441e-88bb-6f5559a03d78', NULL),
    ('8a61ae3f-acf6-446a-8ba9-db576470b5a7', 0, NOW(), NULL, 'Maciek123', '$2a$12$iFSTpnHyid0m0U.Ua81RZePxmtN3F14Mg4Wb1qRSnyLGG722Vy546', 'Maciek', 'Kowal', 'kowalM@example.com', 'en', false, true, true, false, '7de62ad6-e1ca-441e-88bb-6f5559a03d78', NULL),
    ('e83f703a-1cdd-4334-991b-95f4e6bb7789', 0, NOW(), NULL, 'unverified1', '$2a$12$iFSTpnHyid0m0U.Ua81RZePxmtN3F14Mg4Wb1qRSnyLGG722Vy546', 'Adam', 'Niezweryfikowany', 'unverified1@example.com', 'pl', false, true, false, false, '7de62ad6-e1ca-441e-88bb-6f5559a03d78', NULL),
    ('e8f11b85-853b-4f35-8581-82e6f4b92f8f', 0, '2025-03-30 13:10:11', NULL, 'unverified2', '$2a$12$iFSTpnHyid0m0U.Ua81RZePxmtN3F14Mg4Wb1qRSnyLGG722Vy546', 'Łukasz', 'Niezweryfikowany', 'unverified2@example.com', 'en', false, true, false, false, '7de62ad6-e1ca-441e-88bb-6f5559a03d78', NULL);

--- Verification token for unverified2 which is removed with the account
INSERT INTO token (id, version, content, account_id, type, created_at, modified_at, expires_at)
VALUES ('9d641872-cb74-4912-8bf6-2839d66c6e3e', 0, null, 'e8f11b85-853b-4f35-8581-82e6f4b92f8f', 'ACTIVATE_ACCOUNT', NOW(), NULL, '2026-03-30 13:10:11');

INSERT INTO account_role (account_id, account_role_id)
VALUES
    ('6ef852c8-1466-4765-8bea-af45b6ae2b8c', 'cbbeca59-f0b1-48c3-85ce-ff20746bbca5'),
    ('6ef852c8-1466-4765-8bea-af45b6ae2b8c', '29c0af74-ce52-4d33-a7ab-0ec85bbd3a35'),
    ('50ac23a1-a939-401d-9080-d8bcbc2fcf72', '29c0af74-ce52-4d33-a7ab-0ec85bbd3a35'),
    ('42e1611e-322c-445d-890c-0b961933d4ef', '94f061d9-4e03-408f-9055-5e95a85e12d7'),
    ('e8448ed4-ea54-452e-99ab-ae19a5f28e65', '94f061d9-4e03-408f-9055-5e95a85e12d7'),
    ('53fef3e2-699e-4339-a383-80bce8f6c6c5', '94f061d9-4e03-408f-9055-5e95a85e12d7'),
    ('8a61ae3f-acf6-446a-8ba9-db576470b5a7', '94f061d9-4e03-408f-9055-5e95a85e12d7');

INSERT INTO technology (id, version, created_at, modified_at, name, description)
VALUES
    ('f5759cb6-034f-4585-89d0-bfb4019d62cd', 0, NOW(), NULL, 'Java', 'obiektowy, wieloplatformowy, wydajny, bezpieczny'),
    ('55a99416-9e4c-4ffe-806b-65dc889f20ae', 0, NOW(), NULL, 'Spring', 'modularny, elastyczny, kontenerowy, ułatwiający'),
    ('49643781-0139-44a0-b6f4-54fffcf46861', 0, NOW(), NULL, 'JavaScript', 'dynamiczny, wszechstronny, event-driven, lekki'),
    ('ff5688b8-5b1c-4d27-b606-ffa655a5c8a8', 0, NOW(), NULL, 'React', 'komponentowy, deklaratywny, interaktywny, wydajny');
