create table account
(
    active                      boolean default true  not null,
    is_password_change_required boolean default false not null,
    two_factor_enabled          boolean default false not null,
    verified                    boolean default false not null,
    blocked_for_inactivity      boolean default false not null,
    account_last_blocked        timestamp(6),
    blocked_till                timestamp(6),
    created_at                  timestamp(6)          not null,
    modified_at                 timestamp(6),
    version                     bigint                not null,
    created_by                  uuid,
    id                          uuid                  not null,
    location_id                 uuid,
    modified_by                 uuid,
    language                    varchar(25)           not null,
    email                       varchar(50)           not null unique,
    first_name                  varchar(50)           not null,
    last_name                   varchar(50)           not null,
    login                       varchar(50)           not null unique,
    password_hash               varchar(255)          not null,
    primary key (id)
);
create table account_role
(
    account_id      uuid not null,
    account_role_id uuid not null,
    primary key (account_id, account_role_id)
);
create table domain
(
    created_at  timestamp(6) not null,
    modified_at timestamp(6),
    version     bigint       not null,
    created_by  uuid,
    id          uuid         not null,
    modified_by uuid,
    name        varchar(50)  not null unique,
    description varchar(128) not null,
    primary key (id)
);
create table job_application
(
    created_at                 timestamp(6) not null,
    modified_at                timestamp(6),
    version                    bigint       not null,
    created_by                 uuid,
    id                         uuid         not null,
    job_application_account_id uuid         not null,
    job_offer_id               uuid         not null,
    modified_by                uuid,
    cv_file_path               varchar(255),
    email_to_send_to           varchar(255) not null,
    primary key (id)
);
create table job_offer
(
    created_at        timestamp(6) not null,
    modified_at       timestamp(6),
    version           bigint       not null,
    created_by        uuid,
    id                uuid         not null,
    location_id       uuid,
    modified_by       uuid,
    specialisation_id uuid         not null,
    employment_type   varchar(20) check (employment_type in ('FULL_TIME', 'PART_TIME', 'NO_PREFERENCE')),
    expertise_area    varchar(20),
    state             varchar(20)  not null check (state in ('PUBLISHED', 'PENDING', 'ARCHIVED')),
    work_mode         varchar(20) check (work_mode in ('REMOTE', 'LOCAL', 'HYBRID', 'NO_PREFERENCE')),
    company_email     varchar(50),
    company_name      varchar(50),
    job_title         varchar(50)  not null,
    content           varchar(255) not null,
    origin_url        varchar(255),
    primary key (id)
);
create table job_offer_hash
(
    created_at  timestamp(6) not null,
    modified_at timestamp(6),
    version     bigint       not null,
    created_by  uuid,
    id          uuid         not null,
    modified_by uuid,
    content     varchar(255) not null unique,
    primary key (id)
);
create table job_offer_technology
(
    job_offer_id  uuid not null,
    technology_id uuid not null,
    primary key (job_offer_id, technology_id)
);
create table location
(
    created_at  timestamp(6) not null,
    modified_at timestamp(6),
    version     bigint       not null,
    created_by  uuid,
    id          uuid         not null,
    modified_by uuid,
    name        varchar(20)  not null,
    primary key (id)
);
create table login_attempt
(
    success     boolean      not null,
    created_at  timestamp(6) not null,
    modified_at timestamp(6),
    time        timestamp(6) not null,
    version     bigint       not null,
    ip_address  varchar(15)  not null,
    account_id  uuid         not null,
    created_by  uuid,
    id          uuid         not null,
    modified_by uuid,
    primary key (id)
);
create table password_hash
(
    account_id          uuid         not null,
    old_password_hashes varchar(255) not null,
    primary key (account_id, old_password_hashes)
);
create table profile
(
    application_limit              integer default 10 not null,
    created_at                     timestamp(6)       not null,
    modified_at                    timestamp(6),
    version                        bigint             not null,
    account_id                     uuid               not null unique,
    created_by                     uuid,
    id                             uuid               not null,
    modified_by                    uuid,
    preferred_employment_type_name varchar(20) check (preferred_employment_type_name in
                                                      ('FULL_TIME', 'PART_TIME', 'NO_PREFERENCE')),
    preferred_work_mode            varchar(20) check (preferred_work_mode in ('REMOTE', 'LOCAL', 'HYBRID', 'NO_PREFERENCE')),
    primary key (id)
);
create table profile_location
(
    location_id uuid not null,
    profile_id  uuid not null,
    primary key (location_id, profile_id)
);
create table profile_technology
(
    profile_id    uuid not null,
    technology_id uuid not null,
    primary key (profile_id, technology_id)
);
create table role
(
    created_at  timestamp(6) not null,
    modified_at timestamp(6),
    version     bigint       not null,
    created_by  uuid,
    id          uuid         not null,
    modified_by uuid,
    name        varchar(25)  not null unique check (name in ('ADMIN', 'MODERATOR', 'CANDIDATE')),
    primary key (id)
);
create table specialisation
(
    created_at  timestamp(6) not null,
    modified_at timestamp(6),
    version     bigint       not null,
    created_by  uuid,
    domain_id   uuid         not null,
    id          uuid         not null,
    modified_by uuid,
    name        varchar(50)  not null unique,
    description varchar(128) not null,
    primary key (id)
);
create table technology
(
    job_offer_count integer default 0 CHECK (job_offer_count >= 0) not null,
    created_at      timestamp(6)                                   not null,
    modified_at     timestamp(6),
    version         bigint                                         not null,
    created_by      uuid,
    id              uuid                                           not null,
    modified_by     uuid,
    name            varchar(50)                                    not null unique,
    description     varchar(128)                                   not null unique,
    primary key (id)
);
create table token
(
    created_at  timestamp(6) not null,
    expires_at  timestamp(6) not null,
    modified_at timestamp(6),
    version     bigint       not null,
    account_id  uuid         not null,
    created_by  uuid,
    id          uuid         not null,
    modified_by uuid,
    type        varchar(20)  not null check (type in ('VERIFY_ACCOUNT', 'PASSWORD_RESET', 'TWO_FACTOR_AUTH',
                                                      'ONE_TIME_PASSWORD', 'CHANGE_EMAIL', 'UNBLOCK_ACCOUNT')),
    content     varchar(128),
    primary key (id)
);
create index account_location_id_index on account (location_id);
create index account_created_by_index on account (created_by);
create index account_modified_by_index on account (modified_by);
create index account_role_account_id_index on account_role (account_id);
create index account_role_role_id_index on account_role (account_role_id);
create index domain_created_by_index on domain (created_by);
create index domain_modified_by_index on domain (modified_by);
create index job_application_account_id_index on job_application (job_application_account_id);
create index job_application_job_offer_id_index on job_application (job_offer_id);
create index job_application_created_by_index on job_application (created_by);
create index job_application_modified_by_index on job_application (modified_by);
create index job_offer_location_id_index on job_offer (location_id);
create index job_offer_specialisation_specialisation_id_index on job_offer (specialisation_id);
create index job_offer_created_by_index on job_offer (created_by);
create index job_offer_modified_by_index on job_offer (modified_by);
create index job_offer_hash_created_by_index on job_offer_hash (created_by);
create index job_offer_hash_modified_by_index on job_offer_hash (modified_by);
create index job_offer_technology_job_offer_id_index on job_offer_technology (job_offer_id);
create index job_offer_technology_technology_id_index on job_offer_technology (technology_id);
create index location_created_by_index on location (created_by);
create index location_modified_by_index on location (modified_by);
create index login_attempt_account_id_index on login_attempt (account_id);
create index login_attempt_created_by_index on login_attempt (created_by);
create index login_attempt_modified_by_index on login_attempt (modified_by);
create index account_password_hashes_account_id_index on password_hash (account_id);
create index profile_account_id_index on profile (account_id);
create index profile_created_by_index on profile (created_by);
create index profile_modified_by_index on profile (modified_by);
create index profile_location_profile_id_index on profile_location (profile_id);
create index profile_location_location_id_index on profile_location (location_id);
create index profile_technology_profile_id_index on profile_technology (profile_id);
create index profile_technology_technology_id_index on profile_technology (technology_id);
create index role_created_by_index on role (created_by);
create index role_modified_by_index on role (modified_by);
create index specialisation_domain_domain_id_index on specialisation (domain_id);
create index specialisation_created_by_index on specialisation (created_by);
create index specialisation_modified_by_index on specialisation (modified_by);
create index technology_created_by_index on technology (created_by);
create index technology_modified_by_index on technology (modified_by);
create index token_account_id_index on token (account_id);
create index token_created_by_index on token (created_by);
create index token_modified_by_index on token (modified_by);
alter table if exists account add constraint FKatwoepbie7ousm3au0cp7hira foreign key (created_by) references account;
alter table if exists account add constraint FKamhcror3cllccnl64tog77g63 foreign key (modified_by) references account;
alter table if exists account add constraint location_id_fk foreign key (location_id) references location;
alter table if exists account_role add constraint account_role_id_fk foreign key (account_role_id) references role;
alter table if exists account_role add constraint user_role_account_id_fk foreign key (account_id) references account;
alter table if exists domain add constraint FKr9d95tepunql6l8j541eug3sg foreign key (created_by) references account;
alter table if exists domain add constraint FKi1arqv87p843xpppr7cdxm47d foreign key (modified_by) references account;
alter table if exists job_application add constraint FK6l93n4cgnt0rqq9mdagr8tuaj foreign key (created_by) references account;
alter table if exists job_application add constraint FKq8yhomrlw4ftg9mycjvtr5472 foreign key (modified_by) references account;
alter table if exists job_application add constraint job_application_account_id_fk foreign key (job_application_account_id) references account;
alter table if exists job_application add constraint job_application_job_offer_id_fk foreign key (job_offer_id) references job_offer;
alter table if exists job_offer add constraint FK9n2h066dulmt7ujhh7uw9sdwp foreign key (created_by) references account;
alter table if exists job_offer add constraint FKoqfxe341wnsvdrmvl5jkuqubu foreign key (modified_by) references account;
alter table if exists job_offer add constraint location_id_fk foreign key (location_id) references location;
alter table if exists job_offer add constraint specialisation_id_fk foreign key (specialisation_id) references specialisation;
alter table if exists job_offer_hash add constraint FKc2soh1401rkwqp2g13oqp6aap foreign key (created_by) references account;
alter table if exists job_offer_hash add constraint FKi42t8gd930jv2j7cdu1l7qpi7 foreign key (modified_by) references account;
alter table if exists job_offer_technology add constraint technology_id_fk foreign key (technology_id) references technology;
alter table if exists job_offer_technology add constraint job_offer_id_fk foreign key (job_offer_id) references job_offer;
alter table if exists location add constraint FK8lemfrcu0aj12ul3911v6k7d4 foreign key (created_by) references account;
alter table if exists location add constraint FKqi7hrbrsec70upayis8frpss9 foreign key (modified_by) references account;
alter table if exists login_attempt add constraint FKc5va725x9f0od9gu1qu96sahl foreign key (created_by) references account;
alter table if exists login_attempt add constraint FKaga551enn3f8rx5fdgx0a3jss foreign key (modified_by) references account;
alter table if exists login_attempt add constraint login_attempt_account_id_fk foreign key (account_id) references account;
alter table if exists password_hash add constraint password_hash_fk foreign key (account_id) references account;
alter table if exists profile add constraint FK3c6c07e9yk6678xpvyplgd9k3 foreign key (created_by) references account;
alter table if exists profile add constraint FK3q4ww43ir6gac9cvjou3sqq71 foreign key (modified_by) references account;
alter table if exists profile add constraint profile_account_id_fk foreign key (account_id) references account;
alter table if exists profile_location add constraint location_id_fk foreign key (location_id) references location;
alter table if exists profile_location add constraint profile_id_fk foreign key (profile_id) references profile;
alter table if exists profile_technology add constraint profile_technology_id_fk foreign key (technology_id) references technology;
alter table if exists profile_technology add constraint profile_id_fk foreign key (profile_id) references profile;
alter table if exists role add constraint FKv0ruhrra489cqn3may1psymd foreign key (created_by) references account;
alter table if exists role add constraint FK7moaulava016d3c7ovspjrq19 foreign key (modified_by) references account;
alter table if exists specialisation add constraint FKcbm1xoxlg92x5fmey3e3ulyb foreign key (created_by) references account;
alter table if exists specialisation add constraint FKkgyvngxwxuof7eq5f7u3k89ox foreign key (modified_by) references account;
alter table if exists specialisation add constraint domain_id_fk foreign key (domain_id) references domain;
alter table if exists technology add constraint FKj0ek4dpiukwupgqx6boatf3w6 foreign key (created_by) references account;
alter table if exists technology add constraint FKinbsrh1pdj253saw17e24nviq foreign key (modified_by) references account;
alter table if exists token add constraint FK8l8kwrbgjxdkba2med6bagc1x foreign key (created_by) references account;
alter table if exists token add constraint FKt0mktu1q8g9c6gvcqgfi9whvu foreign key (modified_by) references account;
alter table if exists token add constraint token_account_id_fk foreign key (account_id) references account;

-- mok account privileges
GRANT SELECT, INSERT, UPDATE, DELETE ON public.account TO mok;
GRANT SELECT, INSERT, DELETE ON public.account_role TO mok;
GRANT SELECT, INSERT ON public.location TO mok;
GRANT SELECT, INSERT, DELETE ON public.login_attempt TO mok;
GRANT SELECT, INSERT, DELETE ON public.password_hash TO mok;
GRANT SELECT, INSERT, DELETE ON public.token TO mok;
GRANT SELECT ON public.role TO mok;


-- moop account privileges
GRANT SELECT ON public.account TO moop;
GRANT SELECT, INSERT ON public.job_offer_hash TO moop;
GRANT SELECT ON public.domain TO moop;
GRANT SELECT, INSERT ON public.job_application TO moop;
GRANT SELECT, INSERT, UPDATE, DELETE ON public.job_offer TO moop;
GRANT SELECT, INSERT, DELETE ON public.job_offer_technology TO moop;
GRANT SELECT, INSERT ON public.location TO moop;
GRANT SELECT ON public.account_role TO moop;
GRANT SELECT ON public.role TO moop;
GRANT SELECT, INSERT, UPDATE ON public.profile TO moop;
GRANT SELECT, INSERT, DELETE ON public.profile_location TO moop;
GRANT SELECT, INSERT, DELETE ON public.profile_technology TO moop;
GRANT SELECT, INSERT, UPDATE, DELETE ON public.specialisation TO moop;
GRANT SELECT, INSERT, UPDATE, DELETE ON public.technology TO moop;


INSERT INTO location (id, version, created_at, modified_at, name)
VALUES ('7de62ad6-e1ca-441e-88bb-6f5559a03d78', 0, NOW(), NULL, 'Warsaw'),
       ('4abb1fb0-7118-48b3-b172-7ec64d792d93', 0, NOW(), NULL, 'Katowice'),
       ('5b2c47fd-8d63-431e-a575-f8c4677b902d', 0, NOW(), NULL, 'Lodz');


INSERT INTO role (id, version, created_at, name)
VALUES ('cbbeca59-f0b1-48c3-85ce-ff20746bbca5', 0, NOW(), 'ADMIN'),
       ('29c0af74-ce52-4d33-a7ab-0ec85bbd3a35', 0, NOW(), 'MODERATOR'),
       ('94f061d9-4e03-408f-9055-5e95a85e12d7', 0, NOW(), 'CANDIDATE');

-- Hasło: P@ssw0rd!
INSERT INTO account (id, version, created_at, modified_at, login, password_hash, first_name, last_name, email, language,
                     two_factor_enabled, active, verified, is_password_change_required, location_id, blocked_till, blocked_for_inactivity)
VALUES ('6ef852c8-1466-4765-8bea-af45b6ae2b8c', 0, NOW(), NULL, 'admin',
        '$2a$12$iFSTpnHyid0m0U.Ua81RZePxmtN3F14Mg4Wb1qRSnyLGG722Vy546', 'Admin', 'System', 'admin@example.com', 'en',
        false, true, true, false, '7de62ad6-e1ca-441e-88bb-6f5559a03d78', NULL, false),
       ('50ac23a1-a939-401d-9080-d8bcbc2fcf72', 0, NOW(), NULL, 'moderator',
        '$2a$12$iFSTpnHyid0m0U.Ua81RZePxmtN3F14Mg4Wb1qRSnyLGG722Vy546', 'Moderator', 'System', 'moderator@example.com',
        'en', FALSE, true, true, false, '7de62ad6-e1ca-441e-88bb-6f5559a03d78', NULL, false),
       ('42e1611e-322c-445d-890c-0b961933d4ef', 0, NOW(), NULL, 'jdoe',
        '$2a$12$iFSTpnHyid0m0U.Ua81RZePxmtN3F14Mg4Wb1qRSnyLGG722Vy546', 'John', 'Doe', 'john.doe@example.com', 'en',
        true, true, true, false, '7de62ad6-e1ca-441e-88bb-6f5559a03d78', NULL, false),
       ('e8448ed4-ea54-452e-99ab-ae19a5f28e65', 0, NOW(), NULL, 'asmith',
        '$2a$12$iFSTpnHyid0m0U.Ua81RZePxmtN3F14Mg4Wb1qRSnyLGG722Vy546', 'Alice', 'Smith', 'alice.smith@example.com',
        'pl', false, true, true, true, '7de62ad6-e1ca-441e-88bb-6f5559a03d78', NULL, false),
       ('53fef3e2-699e-4339-a383-80bce8f6c6c5', 0, NOW(), NULL, 'bob',
        '$2a$12$iFSTpnHyid0m0U.Ua81RZePxmtN3F14Mg4Wb1qRSnyLGG722Vy546', 'Bob', 'Bom', 'bob.bom@example.com', 'en',
        false, true, true, false, '7de62ad6-e1ca-441e-88bb-6f5559a03d78', NULL, false),
       ('8a61ae3f-acf6-446a-8ba9-db576470b5a7', 0, NOW(), NULL, 'Maciek123',
        '$2a$12$iFSTpnHyid0m0U.Ua81RZePxmtN3F14Mg4Wb1qRSnyLGG722Vy546', 'Maciek', 'Kowal', 'kowalM@example.com', 'en',
        false, true, true, false, '7de62ad6-e1ca-441e-88bb-6f5559a03d78', NULL, false),
       ('e83f703a-1cdd-4334-991b-95f4e6bb7789', 0, NOW(), NULL, 'unverified1',
        '$2a$12$iFSTpnHyid0m0U.Ua81RZePxmtN3F14Mg4Wb1qRSnyLGG722Vy546', 'Adam', 'Niezweryfikowany',
        'unverified1@example.com', 'pl', false, true, false, false, '7de62ad6-e1ca-441e-88bb-6f5559a03d78', NULL, false),
       ('e8f11b85-853b-4f35-8581-82e6f4b92f8f', 0, '2025-03-30 13:10:11', NULL, 'unverified2',
        '$2a$12$iFSTpnHyid0m0U.Ua81RZePxmtN3F14Mg4Wb1qRSnyLGG722Vy546', 'Łukasz', 'Niezweryfikowany',
        'unverified2@example.com', 'en', false, true, true, false, '7de62ad6-e1ca-441e-88bb-6f5559a03d78', NULL, false),
       ('22d944cc-b4c8-44ec-8a9b-95318bc8ab54', 0, '2025-03-30 13:10:11', NULL, 'blockedForInactivity',
        '$2a$12$iFSTpnHyid0m0U.Ua81RZePxmtN3F14Mg4Wb1qRSnyLGG722Vy546', 'Łukasz', 'Zablokowany',
        'blockedforinactivity@example.com', 'en', false, true, false, false, '7de62ad6-e1ca-441e-88bb-6f5559a03d78',
        NULL, true);

--- Verification token for unverified2 which is removed with the account
INSERT INTO token (id, version, content, account_id, type, created_at, modified_at, expires_at)
VALUES ('9d641872-cb74-4912-8bf6-2839d66c6e3e', 0, null, 'e8f11b85-853b-4f35-8581-82e6f4b92f8f', 'VERIFY_ACCOUNT',
        NOW(), NULL, '2026-03-30 13:10:11');

INSERT INTO account_role (account_id, account_role_id)
VALUES ('6ef852c8-1466-4765-8bea-af45b6ae2b8c', 'cbbeca59-f0b1-48c3-85ce-ff20746bbca5'),
       ('6ef852c8-1466-4765-8bea-af45b6ae2b8c', '29c0af74-ce52-4d33-a7ab-0ec85bbd3a35'),
       ('50ac23a1-a939-401d-9080-d8bcbc2fcf72', '29c0af74-ce52-4d33-a7ab-0ec85bbd3a35'),
       ('42e1611e-322c-445d-890c-0b961933d4ef', '94f061d9-4e03-408f-9055-5e95a85e12d7'),
       ('e8448ed4-ea54-452e-99ab-ae19a5f28e65', '94f061d9-4e03-408f-9055-5e95a85e12d7'),
       ('53fef3e2-699e-4339-a383-80bce8f6c6c5', '94f061d9-4e03-408f-9055-5e95a85e12d7'),
       ('8a61ae3f-acf6-446a-8ba9-db576470b5a7', '94f061d9-4e03-408f-9055-5e95a85e12d7'),
       ('e83f703a-1cdd-4334-991b-95f4e6bb7789', '94f061d9-4e03-408f-9055-5e95a85e12d7'),
       ('e8f11b85-853b-4f35-8581-82e6f4b92f8f', '94f061d9-4e03-408f-9055-5e95a85e12d7'),
       ('22d944cc-b4c8-44ec-8a9b-95318bc8ab54', '94f061d9-4e03-408f-9055-5e95a85e12d7');

;

INSERT INTO technology (id, version, created_at, modified_at, name, description)
VALUES ('f5759cb6-034f-4585-89d0-bfb4019d62cd', 0, NOW(), NULL, 'Java',
        'obiektowy, wieloplatformowy, wydajny, bezpieczny'),
       ('55a99416-9e4c-4ffe-806b-65dc889f20ae', 0, NOW(), NULL, 'Spring',
        'modularny, elastyczny, kontenerowy, ułatwiający'),
       ('49643781-0139-44a0-b6f4-54fffcf46861', 0, NOW(), NULL, 'JavaScript',
        'dynamiczny, wszechstronny, event-driven, lekki'),
       ('ff5688b8-5b1c-4d27-b606-ffa655a5c8a8', 0, NOW(), NULL, 'React',
        'komponentowy, deklaratywny, interaktywny, wydajny');

INSERT INTO domain (created_at, version, id, name, description)
VALUES ('2025-05-01 08:00:00.000000', 1, 'd1111111-1111-1111-1111-111111111111',
        'Development', 'Covers all roles related to software, hardware, and IT services');

INSERT INTO specialisation (created_at, modified_at, version, domain_id, id, name, description)
VALUES ('2025-06-01 09:00:00.000000', '2025-06-01 10:00:00.000000', 1,
        'd1111111-1111-1111-1111-111111111111', 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa',
        'Software Engineering', 'Specialisation in software development and architecture');

INSERT INTO specialisation (version, domain_id, id, name, description, created_at)
VALUES (0, 'd1111111-1111-1111-1111-111111111111', 'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb',
         'Data Science', 'Specialisation in data analysis, machine learning and AI', '2025-06-01 09:00:00.000000');

INSERT INTO specialisation (created_at, modified_at, version, domain_id, id, name, description)
VALUES ('2025-06-01 09:00:00.000000', '2025-06-01 10:00:00.000000', 1,
        'd1111111-1111-1111-1111-111111111111', 'cccccccc-cccc-cccc-cccc-cccccccccccc',
        'Infrastructure', 'Specialisation in development and management of IT infrastructure');


INSERT INTO job_offer (id, version, created_at, modified_at, job_title, content, state, employment_type,
                       expertise_area, work_mode, company_email, company_name, specialisation_id,
                       origin_url, location_id)
VALUES('11111111-1111-1111-1111-111111111111', 0, '2025-06-01 09:00:00.000000', '2025-06-01 10:00:00.000000',
    'Frontend Developer', 'Develop user interfaces using React and TypeScript.', 'PUBLISHED', 'FULL_TIME',
    'ENGINEERING', 'REMOTE', 'jobs@webtech.io', 'WebTech Ltd.', 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa',
    'https://webtech.io/careers/frontend', '7de62ad6-e1ca-441e-88bb-6f5559a03d78'),
      ('22222222-2222-2222-2222-222222222222', 0, '2025-06-02 08:30:00.000000', '2025-06-02 09:15:00.000000',
       'Backend Developer', 'Build scalable backend services with Java and Spring Boot.', 'PUBLISHED', 'FULL_TIME',
       'ENGINEERING', 'HYBRID', 'jobs@backendcorp.com', 'BackendCorp', 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa',
       'https://backendcorp.com/jobs/backend', '7de62ad6-e1ca-441e-88bb-6f5559a03d78'),
      ('33333333-3333-3333-3333-333333333333', 0, '2025-06-03 10:00:00.000000', '2025-06-03 11:00:00.000000',
       'Data Analyst', 'Analyze business data and build reports.', 'PUBLISHED', 'PART_TIME',
       'DATA_SCIENCE', 'LOCAL', 'careers@analyticsplus.com', 'Analytics Plus', 'bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb',
       'https://analyticsplus.com/careers/data-analyst', '7de62ad6-e1ca-441e-88bb-6f5559a03d78'),
      ('44444444-4444-4444-4444-444444444444', 0, '2025-06-04 09:00:00.000000', '2025-06-04 09:30:00.000000',
       'UX Designer', 'Design intuitive interfaces and user flows.', 'PUBLISHED', 'FULL_TIME',
       'DESIGN', 'REMOTE', 'ux@creativelabs.com', 'Creative Labs', 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa',
       'https://creativelabs.com/jobs/ux-designer', '7de62ad6-e1ca-441e-88bb-6f5559a03d78'),
      ('55555555-5555-5555-5555-555555555555', 0, '2025-06-05 08:00:00.000000', '2025-06-05 08:45:00.000000',
       'DevOps Engineer', 'Maintain CI/CD pipelines and infrastructure.', 'PUBLISHED', 'FULL_TIME',
       'DEVOPS', 'HYBRID', 'hiring@devoptim.com', 'DevOptim', 'cccccccc-cccc-cccc-cccc-cccccccccccc',
       'https://devoptim.com/careers/devops', '7de62ad6-e1ca-441e-88bb-6f5559a03d78');



INSERT INTO job_offer_technology (job_offer_id, technology_id)
VALUES ('11111111-1111-1111-1111-111111111111', 'ff5688b8-5b1c-4d27-b606-ffa655a5c8a8'),
       ('22222222-2222-2222-2222-222222222222', 'f5759cb6-034f-4585-89d0-bfb4019d62cd'),
       ('22222222-2222-2222-2222-222222222222', '55a99416-9e4c-4ffe-806b-65dc889f20ae'),
       ('33333333-3333-3333-3333-333333333333', '49643781-0139-44a0-b6f4-54fffcf46861'),
       ('44444444-4444-4444-4444-444444444444', '49643781-0139-44a0-b6f4-54fffcf46861'),
       ('55555555-5555-5555-5555-555555555555', '55a99416-9e4c-4ffe-806b-65dc889f20ae');