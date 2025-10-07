-- liquibase formatted sql

-- changeset kamil:1759860558482-1
CREATE TABLE account
(
    id                          UUID NOT NULL,
    version                     BIGINT           NOT NULL,
    created_by                  UUID NULL,
    created_at                  datetime         NOT NULL,
    modified_at                 datetime NULL,
    modified_by                 UUID NULL,
    login                       VARCHAR(50)      NOT NULL,
    password_hash               VARCHAR(255)     NOT NULL,
    first_name                  VARCHAR(50)      NOT NULL,
    last_name                   VARCHAR(50)      NOT NULL,
    email                       VARCHAR(50)      NOT NULL,
    language                    VARCHAR(2)       NOT NULL,
    two_factor_enabled          BIT(1) DEFAULT 0 NOT NULL,
    active                      BIT(1) DEFAULT 1 NOT NULL,
    verified                    BIT(1) DEFAULT 0 NOT NULL,
    is_password_change_required BIT(1) DEFAULT 0 NOT NULL,
    blocked_for_inactivity      BIT(1) DEFAULT 0 NOT NULL,
    location_id                 UUID NULL,
    blocked_till                datetime NULL,
    account_last_blocked        datetime NULL,
    CONSTRAINT pk_account PRIMARY KEY (id)
);

-- changeset kamil:1759860558482-2
CREATE TABLE account_attribute
(
    account_id   UUID NOT NULL,
    attribute_id UUID NOT NULL,
    value        VARCHAR(50) NOT NULL,
    CONSTRAINT pk_account_attribute PRIMARY KEY (account_id, attribute_id)
);

-- changeset kamil:1759860558482-3
CREATE TABLE account_role
(
    account_id      UUID NOT NULL,
    account_role_id UUID NOT NULL,
    CONSTRAINT pk_account_role PRIMARY KEY (account_id, account_role_id)
);

-- changeset kamil:1759860558482-4
CREATE TABLE attribute
(
    id          UUID NOT NULL,
    version     BIGINT      NOT NULL,
    created_by  UUID NULL,
    created_at  datetime    NOT NULL,
    modified_at datetime NULL,
    modified_by UUID NULL,
    name        VARCHAR(50) NOT NULL,
    CONSTRAINT pk_attribute PRIMARY KEY (id)
);

-- changeset kamil:1759860558482-5
CREATE TABLE company
(
    id          UUID NOT NULL,
    version     BIGINT      NOT NULL,
    created_by  UUID NULL,
    created_at  datetime    NOT NULL,
    modified_at datetime NULL,
    modified_by UUID NULL,
    name        VARCHAR(80) NOT NULL,
    img_url     VARCHAR(80) NULL,
    email       VARCHAR(50) NULL,
    CONSTRAINT pk_company PRIMARY KEY (id)
);

-- changeset kamil:1759860558482-6
CREATE TABLE domain
(
    id            UUID NOT NULL,
    version       BIGINT       NOT NULL,
    created_by    UUID NULL,
    created_at    datetime     NOT NULL,
    modified_at   datetime NULL,
    modified_by   UUID NULL,
    name          VARCHAR(50)  NOT NULL,
    `description` VARCHAR(128) NOT NULL,
    CONSTRAINT pk_domain PRIMARY KEY (id)
);

-- changeset kamil:1759860558482-7
CREATE TABLE job_application
(
    id           UUID NOT NULL,
    version      BIGINT   NOT NULL,
    created_by   UUID NULL,
    created_at   datetime NOT NULL,
    modified_at  datetime NULL,
    modified_by  UUID NULL,
    profile_id   UUID NOT NULL,
    job_offer_id UUID NOT NULL,
    cv_file_path VARCHAR(255) NULL,
    CONSTRAINT pk_job_application PRIMARY KEY (id)
);

-- changeset kamil:1759860558482-8
CREATE TABLE job_offer
(
    id                UUID NOT NULL,
    version           BIGINT           NOT NULL,
    created_by        UUID NULL,
    created_at        datetime         NOT NULL,
    modified_at       datetime NULL,
    modified_by       UUID NULL,
    job_title         VARCHAR(400)     NOT NULL,
    content           TEXT     NOT NULL,
    expiration_date   date NULL,
    location_id       UUID NULL,
    work_mode         VARCHAR(20)      NOT NULL,
    origin_url        VARCHAR(255) NULL,
    employment_type   VARCHAR(20)      NOT NULL,
    expertise_area    VARCHAR(50) NULL,
    state             VARCHAR(20)      NOT NULL,
    specialisation_id UUID NOT NULL,
    company_id        UUID NOT NULL,
    is_external_offer BIT(1) DEFAULT 0 NOT NULL,
    job_offer_hash_id UUID NOT NULL,
    CONSTRAINT pk_job_offer PRIMARY KEY (id)
);

-- changeset kamil:1759860558482-9
CREATE TABLE job_offer_hash
(
    id          UUID NOT NULL,
    version     BIGINT       NOT NULL,
    created_by  UUID NULL,
    created_at  datetime     NOT NULL,
    modified_at datetime NULL,
    modified_by UUID NULL,
    content     VARCHAR(255) NOT NULL,
    CONSTRAINT pk_job_offer_hash PRIMARY KEY (id)
);

-- changeset kamil:1759860558482-10
CREATE TABLE job_offer_technology
(
    job_offer_id  UUID NOT NULL,
    technology_id UUID NOT NULL,
    CONSTRAINT pk_job_offer_technology PRIMARY KEY (job_offer_id, technology_id)
);

-- changeset kamil:1759860558482-11
CREATE TABLE location
(
    id          UUID NOT NULL,
    version     BIGINT      NOT NULL,
    created_by  UUID NULL,
    created_at  datetime    NOT NULL,
    modified_at datetime NULL,
    modified_by UUID NULL,
    name        VARCHAR(70) NOT NULL,
    CONSTRAINT pk_location PRIMARY KEY (id)
);

-- changeset kamil:1759860558482-12
CREATE TABLE login_attempt
(
    id          UUID NOT NULL,
    version     BIGINT      NOT NULL,
    created_by  UUID NULL,
    created_at  datetime    NOT NULL,
    modified_at datetime NULL,
    modified_by UUID NULL,
    account_id  UUID NOT NULL,
    time        datetime    NOT NULL,
    ip_address  VARCHAR(15) NOT NULL,
    success     BIT(1)      NOT NULL,
    CONSTRAINT pk_login_attempt PRIMARY KEY (id)
);

-- changeset kamil:1759860558482-13
CREATE TABLE password_hash
(
    account_id          UUID NOT NULL,
    old_password_hashes VARCHAR(255) NOT NULL
);

-- changeset kamil:1759860558482-14
CREATE TABLE profile
(
    id                             UUID NOT NULL,
    version                        BIGINT         NOT NULL,
    created_by                     UUID NULL,
    created_at                     datetime       NOT NULL,
    modified_at                    datetime NULL,
    modified_by                    UUID NULL,
    account_id                     UUID NOT NULL,
    preferred_work_mode            VARCHAR(20)    NOT NULL,
    preferred_employment_type_name VARCHAR(20)    NOT NULL,
    application_limit              INT DEFAULT 10 NOT NULL,
    CONSTRAINT pk_profile PRIMARY KEY (id)
);

-- changeset kamil:1759860558482-15
CREATE TABLE profile_location
(
    location_id UUID NOT NULL,
    profile_id  UUID NOT NULL,
    CONSTRAINT pk_profile_location PRIMARY KEY (location_id, profile_id)
);

-- changeset kamil:1759860558482-16
CREATE TABLE profile_technology
(
    profile_id    UUID NOT NULL,
    technology_id UUID NOT NULL,
    CONSTRAINT pk_profile_technology PRIMARY KEY (profile_id, technology_id)
);

-- changeset kamil:1759860558482-17
CREATE TABLE `role`
(
    id          UUID NOT NULL,
    version     BIGINT      NOT NULL,
    created_by  UUID NULL,
    created_at  datetime    NOT NULL,
    modified_at datetime NULL,
    modified_by UUID NULL,
    name        VARCHAR(25) NOT NULL,
    CONSTRAINT pk_role PRIMARY KEY (id)
);

-- changeset kamil:1759860558482-18
CREATE TABLE specialisation
(
    id            UUID NOT NULL,
    version       BIGINT       NOT NULL,
    created_by    UUID NULL,
    created_at    datetime     NOT NULL,
    modified_at   datetime NULL,
    modified_by   UUID NULL,
    name          VARCHAR(50)  NOT NULL,
    `description` VARCHAR(400) NOT NULL,
    domain_id     UUID NOT NULL,
    CONSTRAINT pk_specialisation PRIMARY KEY (id)
);

-- changeset kamil:1759860558482-19
CREATE TABLE technology
(
    id              UUID NOT NULL,
    version         BIGINT                                     NOT NULL,
    created_by      UUID NULL,
    created_at      datetime                                   NOT NULL,
    modified_at     datetime NULL,
    modified_by     UUID NULL,
    name            VARCHAR(50)                                NOT NULL,
    `description`   VARCHAR(400)                               NOT NULL,
    job_offer_count INT               NOT NULL DEFAULT 0,
    image_url       VARCHAR(300) NULL,
    CONSTRAINT pk_technology PRIMARY KEY (id)
);

-- changeset kamil:1759860558482-20
CREATE TABLE token
(
    id          UUID NOT NULL,
    version     BIGINT      NOT NULL,
    created_by  UUID NULL,
    created_at  datetime    NOT NULL,
    modified_at datetime NULL,
    modified_by UUID NULL,
    content     VARCHAR(128) NULL,
    type        VARCHAR(20) NOT NULL,
    account_id  UUID NOT NULL,
    expires_at  datetime    NOT NULL,
    CONSTRAINT pk_token PRIMARY KEY (id)
);

-- changeset kamil:1759860558482-21
ALTER TABLE job_application
    ADD CONSTRAINT job_application_job_offer_profile_unique UNIQUE (job_offer_id, profile_id);

-- changeset kamil:1759860558482-22
ALTER TABLE account
    ADD CONSTRAINT uc_account_email UNIQUE (email);

-- changeset kamil:1759860558482-23
ALTER TABLE account
    ADD CONSTRAINT uc_account_login UNIQUE (login);

-- changeset kamil:1759860558482-24
ALTER TABLE attribute
    ADD CONSTRAINT uc_attribute_name UNIQUE (name);

-- changeset kamil:1759860558482-25
ALTER TABLE company
    ADD CONSTRAINT uc_company_name UNIQUE (name);

-- changeset kamil:1759860558482-26
ALTER TABLE domain
    ADD CONSTRAINT uc_domain_name UNIQUE (name);

-- changeset kamil:1759860558482-27
ALTER TABLE job_offer_hash
    ADD CONSTRAINT uc_job_offer_hash_content UNIQUE (content);

-- changeset kamil:1759860558482-28
ALTER TABLE job_offer
    ADD CONSTRAINT uc_job_offer_job_offer_hash UNIQUE (job_offer_hash_id);

-- changeset kamil:1759860558482-29
ALTER TABLE location
    ADD CONSTRAINT uc_location_name UNIQUE (name);

-- changeset kamil:1759860558482-30
ALTER TABLE profile
    ADD CONSTRAINT uc_profile_account UNIQUE (account_id);

-- changeset kamil:1759860558482-31
ALTER TABLE `role`
    ADD CONSTRAINT uc_role_name UNIQUE (name);

-- changeset kamil:1759860558482-32
ALTER TABLE specialisation
    ADD CONSTRAINT uc_specialisation_name UNIQUE (name);

-- changeset kamil:1759860558482-33
ALTER TABLE technology
    ADD CONSTRAINT uc_technology_name UNIQUE (name);

-- changeset kamil:1759860558482-73
ALTER TABLE account_attribute
    ADD CONSTRAINT ACCOUNT_ATTRIBUTE_ACCOUNT_ID_FK FOREIGN KEY (account_id) REFERENCES account (id);
CREATE INDEX account_attribute_account_id_index ON account_attribute (account_id);

-- changeset kamil:1759860558482-74
ALTER TABLE account_attribute
    ADD CONSTRAINT ACCOUNT_ATTRIBUTE_ATTRIBUTE_ID_FK FOREIGN KEY (attribute_id) REFERENCES attribute (id);
CREATE INDEX account_attribute_attribute_id_index ON account_attribute (attribute_id);

-- changeset kamil:1759860558482-75
ALTER TABLE account
    ADD CONSTRAINT ACCOUNT_LOCATION_ID_FK FOREIGN KEY (location_id) REFERENCES location (id);
CREATE INDEX account_location_id_index ON account (location_id);

-- changeset kamil:1759860558482-76
ALTER TABLE job_offer
    ADD CONSTRAINT COMPANY_ID_FK FOREIGN KEY (company_id) REFERENCES company (id);

-- changeset kamil:1759860558482-77
ALTER TABLE specialisation
    ADD CONSTRAINT DOMAIN_ID_FK FOREIGN KEY (domain_id) REFERENCES domain (id);
CREATE INDEX specialisation_domain_domain_id_index ON specialisation (domain_id);

-- changeset kamil:1759860558482-78
ALTER TABLE account
    ADD CONSTRAINT FK_ACCOUNT_ON_CREATED_BY FOREIGN KEY (created_by) REFERENCES account (id);
CREATE INDEX account_created_by_index ON account (created_by);

-- changeset kamil:1759860558482-79
ALTER TABLE account
    ADD CONSTRAINT FK_ACCOUNT_ON_MODIFIED_BY FOREIGN KEY (modified_by) REFERENCES account (id);
CREATE INDEX account_modified_by_index ON account (modified_by);

-- changeset kamil:1759860558482-80
ALTER TABLE attribute
    ADD CONSTRAINT FK_ATTRIBUTE_ON_CREATED_BY FOREIGN KEY (created_by) REFERENCES account (id);

-- changeset kamil:1759860558482-81
ALTER TABLE attribute
    ADD CONSTRAINT FK_ATTRIBUTE_ON_MODIFIED_BY FOREIGN KEY (modified_by) REFERENCES account (id);

-- changeset kamil:1759860558482-82
ALTER TABLE company
    ADD CONSTRAINT FK_COMPANY_ON_CREATED_BY FOREIGN KEY (created_by) REFERENCES account (id);
CREATE INDEX company_created_by_index ON company (created_by);

-- changeset kamil:1759860558482-83
ALTER TABLE company
    ADD CONSTRAINT FK_COMPANY_ON_MODIFIED_BY FOREIGN KEY (modified_by) REFERENCES account (id);
CREATE INDEX company_modified_by_index ON company (modified_by);

-- changeset kamil:1759860558482-84
ALTER TABLE domain
    ADD CONSTRAINT FK_DOMAIN_ON_CREATED_BY FOREIGN KEY (created_by) REFERENCES account (id);
CREATE INDEX domain_created_by_index ON domain (created_by);

-- changeset kamil:1759860558482-85
ALTER TABLE domain
    ADD CONSTRAINT FK_DOMAIN_ON_MODIFIED_BY FOREIGN KEY (modified_by) REFERENCES account (id);
CREATE INDEX domain_modified_by_index ON domain (modified_by);

-- changeset kamil:1759860558482-86
ALTER TABLE job_application
    ADD CONSTRAINT FK_JOB_APPLICATION_ON_CREATED_BY FOREIGN KEY (created_by) REFERENCES account (id);
CREATE INDEX job_application_created_by_index ON job_application (created_by);

-- changeset kamil:1759860558482-87
ALTER TABLE job_application
    ADD CONSTRAINT FK_JOB_APPLICATION_ON_MODIFIED_BY FOREIGN KEY (modified_by) REFERENCES account (id);
CREATE INDEX job_application_modified_by_index ON job_application (modified_by);

-- changeset kamil:1759860558482-88
ALTER TABLE job_offer_hash
    ADD CONSTRAINT FK_JOB_OFFER_HASH_ON_CREATED_BY FOREIGN KEY (created_by) REFERENCES account (id);
CREATE INDEX job_offer_hash_created_by_index ON job_offer_hash (created_by);

-- changeset kamil:1759860558482-89
ALTER TABLE job_offer_hash
    ADD CONSTRAINT FK_JOB_OFFER_HASH_ON_MODIFIED_BY FOREIGN KEY (modified_by) REFERENCES account (id);
CREATE INDEX job_offer_hash_modified_by_index ON job_offer_hash (modified_by);

-- changeset kamil:1759860558482-90
ALTER TABLE job_offer
    ADD CONSTRAINT FK_JOB_OFFER_ON_CREATED_BY FOREIGN KEY (created_by) REFERENCES account (id);
CREATE INDEX job_offer_created_by_index ON job_offer (created_by);

-- changeset kamil:1759860558482-91
ALTER TABLE job_offer
    ADD CONSTRAINT FK_JOB_OFFER_ON_MODIFIED_BY FOREIGN KEY (modified_by) REFERENCES account (id);
CREATE INDEX job_offer_modified_by_index ON job_offer (modified_by);

-- changeset kamil:1759860558482-92
ALTER TABLE location
    ADD CONSTRAINT FK_LOCATION_ON_CREATED_BY FOREIGN KEY (created_by) REFERENCES account (id);
CREATE INDEX location_created_by_index ON location (created_by);

-- changeset kamil:1759860558482-93
ALTER TABLE location
    ADD CONSTRAINT FK_LOCATION_ON_MODIFIED_BY FOREIGN KEY (modified_by) REFERENCES account (id);
CREATE INDEX location_modified_by_index ON location (modified_by);

-- changeset kamil:1759860558482-94
ALTER TABLE login_attempt
    ADD CONSTRAINT FK_LOGIN_ATTEMPT_ON_CREATED_BY FOREIGN KEY (created_by) REFERENCES account (id);
CREATE INDEX login_attempt_created_by_index ON login_attempt (created_by);

-- changeset kamil:1759860558482-95
ALTER TABLE login_attempt
    ADD CONSTRAINT FK_LOGIN_ATTEMPT_ON_MODIFIED_BY FOREIGN KEY (modified_by) REFERENCES account (id);
CREATE INDEX login_attempt_modified_by_index ON login_attempt (modified_by);

-- changeset kamil:1759860558482-96
ALTER TABLE profile
    ADD CONSTRAINT FK_PROFILE_ON_CREATED_BY FOREIGN KEY (created_by) REFERENCES account (id);
CREATE INDEX profile_created_by_index ON profile (created_by);

-- changeset kamil:1759860558482-97
ALTER TABLE profile
    ADD CONSTRAINT FK_PROFILE_ON_MODIFIED_BY FOREIGN KEY (modified_by) REFERENCES account (id);
CREATE INDEX profile_modified_by_index ON profile (modified_by);

-- changeset kamil:1759860558482-98
ALTER TABLE `role`
    ADD CONSTRAINT FK_ROLE_ON_CREATED_BY FOREIGN KEY (created_by) REFERENCES account (id);
CREATE INDEX role_created_by_index ON `role` (created_by);

-- changeset kamil:1759860558482-99
ALTER TABLE `role`
    ADD CONSTRAINT FK_ROLE_ON_MODIFIED_BY FOREIGN KEY (modified_by) REFERENCES account (id);
CREATE INDEX role_modified_by_index ON `role` (modified_by);

-- changeset kamil:1759860558482-100
ALTER TABLE specialisation
    ADD CONSTRAINT FK_SPECIALISATION_ON_CREATED_BY FOREIGN KEY (created_by) REFERENCES account (id);
CREATE INDEX specialisation_created_by_index ON specialisation (created_by);

-- changeset kamil:1759860558482-101
ALTER TABLE specialisation
    ADD CONSTRAINT FK_SPECIALISATION_ON_MODIFIED_BY FOREIGN KEY (modified_by) REFERENCES account (id);
CREATE INDEX specialisation_modified_by_index ON specialisation (modified_by);

-- changeset kamil:1759860558482-102
ALTER TABLE technology
    ADD CONSTRAINT FK_TECHNOLOGY_ON_CREATED_BY FOREIGN KEY (created_by) REFERENCES account (id);
CREATE INDEX technology_created_by_index ON technology (created_by);

-- changeset kamil:1759860558482-103
ALTER TABLE technology
    ADD CONSTRAINT FK_TECHNOLOGY_ON_MODIFIED_BY FOREIGN KEY (modified_by) REFERENCES account (id);
CREATE INDEX technology_modified_by_index ON technology (modified_by);

-- changeset kamil:1759860558482-104
ALTER TABLE token
    ADD CONSTRAINT FK_TOKEN_ON_CREATED_BY FOREIGN KEY (created_by) REFERENCES account (id);
CREATE INDEX token_created_by_index ON token (created_by);

-- changeset kamil:1759860558482-105
ALTER TABLE token
    ADD CONSTRAINT FK_TOKEN_ON_MODIFIED_BY FOREIGN KEY (modified_by) REFERENCES account (id);
CREATE INDEX token_modified_by_index ON token (modified_by);

-- changeset kamil:1759860558482-106
ALTER TABLE job_application
    ADD CONSTRAINT JOB_APPLICATION_JOB_OFFER_ID_FK FOREIGN KEY (job_offer_id) REFERENCES job_offer (id);
CREATE INDEX job_application_job_offer_id_index ON job_application (job_offer_id);

-- changeset kamil:1759860558482-107
ALTER TABLE job_application
    ADD CONSTRAINT JOB_APPLICATION_PROFILE_ID_FK FOREIGN KEY (profile_id) REFERENCES profile (id);
CREATE INDEX job_application_account_id_index ON job_application (profile_id);

-- changeset kamil:1759860558482-108
ALTER TABLE job_offer
    ADD CONSTRAINT JOB_OFFER_HASH_ID_FK FOREIGN KEY (job_offer_hash_id) REFERENCES job_offer_hash (id);
CREATE INDEX job_offer_job_offer_hash_id_index ON job_offer (job_offer_hash_id);

-- changeset kamil:1759860558482-109
ALTER TABLE job_offer
    ADD CONSTRAINT JOB_OFFER_LOCATION_ID_FK FOREIGN KEY (location_id) REFERENCES location (id);
CREATE INDEX job_offer_location_id_index ON job_offer (location_id);

-- changeset kamil:1759860558482-110
ALTER TABLE login_attempt
    ADD CONSTRAINT LOGIN_ATTEMPT_ACCOUNT_ID_FK FOREIGN KEY (account_id) REFERENCES account (id);
CREATE INDEX login_attempt_account_id_index ON login_attempt (account_id);

-- changeset kamil:1759860558482-111
ALTER TABLE profile
    ADD CONSTRAINT PROFILE_ACCOUNT_ID_FK FOREIGN KEY (account_id) REFERENCES account (id);
CREATE INDEX profile_account_id_index ON profile (account_id);

-- changeset kamil:1759860558482-112
ALTER TABLE job_offer
    ADD CONSTRAINT SPECIALISATION_ID_FK FOREIGN KEY (specialisation_id) REFERENCES specialisation (id);
CREATE INDEX job_offer_specialisation_specialisation_id_index ON job_offer (specialisation_id);

-- changeset kamil:1759860558482-113
ALTER TABLE token
    ADD CONSTRAINT TOKEN_ACCOUNT_ID_FK FOREIGN KEY (account_id) REFERENCES account (id);
CREATE INDEX token_account_id_index ON token (account_id);

-- changeset kamil:1759860558482-114
ALTER TABLE account_role
    ADD CONSTRAINT account_role_id_fk FOREIGN KEY (account_id) REFERENCES account (id);

-- changeset kamil:1759860558482-115
ALTER TABLE account_role
    ADD CONSTRAINT account_role_id_fkWIclW0 FOREIGN KEY (account_role_id) REFERENCES `role` (id);

-- changeset kamil:1759860558482-116
ALTER TABLE job_offer_technology
    ADD CONSTRAINT job_offer_id_fk FOREIGN KEY (job_offer_id) REFERENCES job_offer (id);

-- changeset kamil:1759860558482-117
ALTER TABLE job_offer_technology
    ADD CONSTRAINT job_offer_id_fkiJtkT4 FOREIGN KEY (technology_id) REFERENCES technology (id);

-- changeset kamil:1759860558482-118
ALTER TABLE password_hash
    ADD CONSTRAINT password_hash_fk FOREIGN KEY (account_id) REFERENCES account (id);
CREATE INDEX account_password_hashes_account_id_index ON password_hash (account_id);

-- changeset kamil:1759860558482-119
ALTER TABLE profile_technology
    ADD CONSTRAINT profile_id_fk FOREIGN KEY (profile_id) REFERENCES profile (id);

-- changeset kamil:1759860558482-120
ALTER TABLE profile_location
    ADD CONSTRAINT profile_id_fk3iwEvt FOREIGN KEY (location_id) REFERENCES location (id);

-- changeset kamil:1759860558482-121
ALTER TABLE profile_technology
    ADD CONSTRAINT profile_id_fkptvSvE FOREIGN KEY (technology_id) REFERENCES technology (id);

-- changeset kamil:1759860558482-122
ALTER TABLE profile_location
    ADD CONSTRAINT profile_id_fkvkJUrI FOREIGN KEY (profile_id) REFERENCES profile (id);

GRANT SELECT, INSERT, UPDATE, DELETE ON `ssbd01`.`account` TO 'mok'@'%';
GRANT SELECT, INSERT, DELETE ON `ssbd01`.`account_role` TO 'mok'@'%';
GRANT SELECT, INSERT ON `ssbd01`.`location` TO 'mok'@'%';
GRANT SELECT, INSERT, DELETE ON `ssbd01`.`login_attempt` TO 'mok'@'%';
GRANT SELECT, INSERT, DELETE ON `ssbd01`.`password_hash` TO 'mok'@'%';
GRANT SELECT, INSERT, DELETE ON `ssbd01`.`token` TO 'mok'@'%';
GRANT SELECT ON `ssbd01`.`role` TO 'mok'@'%';

GRANT SELECT ON `ssbd01`.`account` TO 'moop'@'%';
GRANT SELECT, INSERT ON `ssbd01`.`job_offer_hash` TO 'moop'@'%';
GRANT SELECT ON `ssbd01`.`domain` TO 'moop'@'%';
GRANT SELECT, INSERT ON `ssbd01`.`job_application` TO 'moop'@'%';
GRANT SELECT, INSERT, UPDATE, DELETE ON `ssbd01`.`job_offer` TO 'moop'@'%';
GRANT SELECT, INSERT, DELETE ON `ssbd01`.`job_offer_technology` TO 'moop'@'%';
GRANT SELECT, INSERT ON `ssbd01`.`location` TO 'moop'@'%';
GRANT SELECT ON `ssbd01`.`account_role` TO 'moop'@'%';
GRANT SELECT ON `ssbd01`.`role` TO 'moop'@'%';
GRANT SELECT, INSERT, UPDATE ON `ssbd01`.`profile` TO 'moop'@'%';
GRANT SELECT, INSERT, DELETE ON `ssbd01`.`profile_location` TO 'moop'@'%';
GRANT SELECT, INSERT, DELETE ON `ssbd01`.`profile_technology` TO 'moop'@'%';
GRANT SELECT, INSERT, UPDATE, DELETE ON `ssbd01`.`specialisation` TO 'moop'@'%';
GRANT SELECT, INSERT, UPDATE, DELETE ON `ssbd01`.`technology` TO 'moop'@'%';