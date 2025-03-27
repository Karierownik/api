CREATE TABLE account
(
    id                          UUID                        NOT NULL,
    version                     BIGINT,
    created_by                  UUID,
    created_at                  TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    modified_at                 TIMESTAMP WITHOUT TIME ZONE,
    modified_by                 UUID,
    login                       VARCHAR(255)                NOT NULL,
    password_hash               VARCHAR(255)                NOT NULL,
    first_name                  VARCHAR(255)                NOT NULL,
    last_name                   VARCHAR(255)                NOT NULL,
    email                       VARCHAR(255)                NOT NULL,
    language                    VARCHAR(255)                NOT NULL,
    two_factor_enabled          BOOLEAN                     NOT NULL,
    active                      BOOLEAN                     NOT NULL,
    verified                    BOOLEAN                     NOT NULL,
    is_password_change_required BOOLEAN                     NOT NULL,
    location_id                 UUID                        NOT NULL,
    blocked_till                TIMESTAMP WITHOUT TIME ZONE,
    CONSTRAINT pk_account PRIMARY KEY (id)
);

CREATE TABLE account_role
(
    account_id      UUID NOT NULL,
    account_role_id UUID NOT NULL,
    CONSTRAINT pk_account_role PRIMARY KEY (account_id, account_role_id)
);

CREATE TABLE domain
(
    id          UUID                        NOT NULL,
    version     BIGINT,
    created_by  UUID,
    created_at  TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    modified_at TIMESTAMP WITHOUT TIME ZONE,
    modified_by UUID,
    name        VARCHAR(255)                NOT NULL,
    description VARCHAR(255)                NOT NULL,
    CONSTRAINT pk_domain PRIMARY KEY (id)
);

CREATE TABLE employment_type
(
    id          UUID                        NOT NULL,
    version     BIGINT,
    created_by  UUID,
    created_at  TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    modified_at TIMESTAMP WITHOUT TIME ZONE,
    modified_by UUID,
    name        VARCHAR(255)                NOT NULL,
    CONSTRAINT pk_employment_type PRIMARY KEY (id)
);

CREATE TABLE job_application
(
    id                         UUID                        NOT NULL,
    version                    BIGINT,
    created_by                 UUID,
    created_at                 TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    modified_at                TIMESTAMP WITHOUT TIME ZONE,
    modified_by                UUID,
    job_application_account_id UUID                        NOT NULL,
    job_offer_id               UUID                        NOT NULL,
    cv_file_path               VARCHAR(255),
    email_to_send_to           VARCHAR(255)                NOT NULL,
    CONSTRAINT pk_job_application PRIMARY KEY (id)
);

CREATE TABLE job_offer
(
    id              UUID                        NOT NULL,
    version         BIGINT,
    created_by      UUID,
    created_at      TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    modified_at     TIMESTAMP WITHOUT TIME ZONE,
    modified_by     UUID,
    job_title       VARCHAR(255)                NOT NULL,
    company_name    VARCHAR(255),
    description     VARCHAR(255)                NOT NULL,
    job_location    VARCHAR(255),
    work_mode       VARCHAR(255),
    origin_url      VARCHAR(255),
    employment_type VARCHAR(255),
    expertise_area  VARCHAR(255),
    company_email   VARCHAR(255),
    CONSTRAINT pk_job_offer PRIMARY KEY (id)
);

CREATE TABLE job_offer_technology
(
    job_offer_id  UUID NOT NULL,
    technology_id UUID NOT NULL,
    CONSTRAINT pk_job_offer_technology PRIMARY KEY (job_offer_id, technology_id)
);

CREATE TABLE location
(
    id          UUID                        NOT NULL,
    version     BIGINT,
    created_by  UUID,
    created_at  TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    modified_at TIMESTAMP WITHOUT TIME ZONE,
    modified_by UUID,
    name        VARCHAR(255)                NOT NULL,
    CONSTRAINT pk_location PRIMARY KEY (id)
);

CREATE TABLE login_attempt
(
    id          UUID                        NOT NULL,
    version     BIGINT,
    created_by  UUID,
    created_at  TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    modified_at TIMESTAMP WITHOUT TIME ZONE,
    modified_by UUID,
    account_id  UUID                        NOT NULL,
    time        TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    ip_address  VARCHAR(255)                NOT NULL,
    success     BOOLEAN                     NOT NULL,
    CONSTRAINT pk_login_attempt PRIMARY KEY (id)
);

CREATE TABLE profile
(
    id                     UUID                        NOT NULL,
    version                BIGINT,
    created_by             UUID,
    created_at             TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    modified_at            TIMESTAMP WITHOUT TIME ZONE,
    modified_by            UUID,
    account_id             UUID                        NOT NULL,
    perferred_work_mode_id UUID                        NOT NULL,
    employment_type_id     UUID                        NOT NULL,
    location_enabled       BOOLEAN,
    CONSTRAINT pk_profile PRIMARY KEY (id)
);

CREATE TABLE profile_technology
(
    profile_id    UUID NOT NULL,
    technology_id UUID NOT NULL,
    CONSTRAINT pk_profile_technology PRIMARY KEY (profile_id, technology_id)
);

CREATE TABLE specialisation
(
    id          UUID                        NOT NULL,
    version     BIGINT,
    created_by  UUID,
    created_at  TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    modified_at TIMESTAMP WITHOUT TIME ZONE,
    modified_by UUID,
    name        VARCHAR(255)                NOT NULL,
    description VARCHAR(255)                NOT NULL,
    domain_id   UUID                        NOT NULL,
    CONSTRAINT pk_specialisation PRIMARY KEY (id)
);

CREATE TABLE technology
(
    id          UUID                        NOT NULL,
    version     BIGINT,
    created_by  UUID,
    created_at  TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    modified_at TIMESTAMP WITHOUT TIME ZONE,
    modified_by UUID,
    name        VARCHAR(255)                NOT NULL,
    description VARCHAR(255)                NOT NULL,
    CONSTRAINT pk_technology PRIMARY KEY (id)
);

CREATE TABLE token
(
    id          UUID                        NOT NULL,
    version     BIGINT,
    created_by  UUID,
    created_at  TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    modified_at TIMESTAMP WITHOUT TIME ZONE,
    modified_by UUID,
    content     VARCHAR(255)                NOT NULL,
    type_id     UUID                        NOT NULL,
    account_id  UUID                        NOT NULL,
    expires_at  TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    CONSTRAINT pk_token PRIMARY KEY (id)
);

CREATE TABLE token_type
(
    id          UUID                        NOT NULL,
    version     BIGINT,
    created_by  UUID,
    created_at  TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    modified_at TIMESTAMP WITHOUT TIME ZONE,
    modified_by UUID,
    token_type  VARCHAR(255),
    CONSTRAINT pk_token_type PRIMARY KEY (id)
);

CREATE TABLE user_role
(
    id          UUID                        NOT NULL,
    version     BIGINT,
    created_by  UUID,
    created_at  TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    modified_at TIMESTAMP WITHOUT TIME ZONE,
    modified_by UUID,
    name        VARCHAR(255)                NOT NULL,
    CONSTRAINT pk_user_role PRIMARY KEY (id)
);

CREATE TABLE work_mode
(
    id          UUID                        NOT NULL,
    version     BIGINT,
    created_by  UUID,
    created_at  TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    modified_at TIMESTAMP WITHOUT TIME ZONE,
    modified_by UUID,
    name        SMALLINT                    NOT NULL,
    CONSTRAINT pk_work_mode PRIMARY KEY (id)
);

ALTER TABLE account
    ADD CONSTRAINT uc_account_created_by UNIQUE (created_by);

ALTER TABLE account
    ADD CONSTRAINT uc_account_login UNIQUE (login);

ALTER TABLE account
    ADD CONSTRAINT uc_account_modified_by UNIQUE (modified_by);

ALTER TABLE domain
    ADD CONSTRAINT uc_domain_created_by UNIQUE (created_by);

ALTER TABLE domain
    ADD CONSTRAINT uc_domain_description UNIQUE (description);

ALTER TABLE domain
    ADD CONSTRAINT uc_domain_modified_by UNIQUE (modified_by);

ALTER TABLE domain
    ADD CONSTRAINT uc_domain_name UNIQUE (name);

ALTER TABLE employment_type
    ADD CONSTRAINT uc_employment_type_created_by UNIQUE (created_by);

ALTER TABLE employment_type
    ADD CONSTRAINT uc_employment_type_modified_by UNIQUE (modified_by);

ALTER TABLE employment_type
    ADD CONSTRAINT uc_employment_type_name UNIQUE (name);

ALTER TABLE job_application
    ADD CONSTRAINT uc_job_application_created_by UNIQUE (created_by);

ALTER TABLE job_application
    ADD CONSTRAINT uc_job_application_modified_by UNIQUE (modified_by);

ALTER TABLE job_offer
    ADD CONSTRAINT uc_job_offer_created_by UNIQUE (created_by);

ALTER TABLE job_offer
    ADD CONSTRAINT uc_job_offer_modified_by UNIQUE (modified_by);

ALTER TABLE location
    ADD CONSTRAINT uc_location_created_by UNIQUE (created_by);

ALTER TABLE location
    ADD CONSTRAINT uc_location_modified_by UNIQUE (modified_by);

ALTER TABLE login_attempt
    ADD CONSTRAINT uc_login_attempt_created_by UNIQUE (created_by);

ALTER TABLE login_attempt
    ADD CONSTRAINT uc_login_attempt_modified_by UNIQUE (modified_by);

ALTER TABLE profile
    ADD CONSTRAINT uc_profile_account UNIQUE (account_id);

ALTER TABLE profile
    ADD CONSTRAINT uc_profile_created_by UNIQUE (created_by);

ALTER TABLE profile
    ADD CONSTRAINT uc_profile_modified_by UNIQUE (modified_by);

ALTER TABLE specialisation
    ADD CONSTRAINT uc_specialisation_created_by UNIQUE (created_by);

ALTER TABLE specialisation
    ADD CONSTRAINT uc_specialisation_description UNIQUE (description);

ALTER TABLE specialisation
    ADD CONSTRAINT uc_specialisation_modified_by UNIQUE (modified_by);

ALTER TABLE specialisation
    ADD CONSTRAINT uc_specialisation_name UNIQUE (name);

ALTER TABLE technology
    ADD CONSTRAINT uc_technology_created_by UNIQUE (created_by);

ALTER TABLE technology
    ADD CONSTRAINT uc_technology_description UNIQUE (description);

ALTER TABLE technology
    ADD CONSTRAINT uc_technology_modified_by UNIQUE (modified_by);

ALTER TABLE technology
    ADD CONSTRAINT uc_technology_name UNIQUE (name);

ALTER TABLE token
    ADD CONSTRAINT uc_token_created_by UNIQUE (created_by);

ALTER TABLE token
    ADD CONSTRAINT uc_token_modified_by UNIQUE (modified_by);

ALTER TABLE token_type
    ADD CONSTRAINT uc_token_type_created_by UNIQUE (created_by);

ALTER TABLE token_type
    ADD CONSTRAINT uc_token_type_modified_by UNIQUE (modified_by);

ALTER TABLE user_role
    ADD CONSTRAINT uc_user_role_created_by UNIQUE (created_by);

ALTER TABLE user_role
    ADD CONSTRAINT uc_user_role_modified_by UNIQUE (modified_by);

ALTER TABLE user_role
    ADD CONSTRAINT uc_user_role_name UNIQUE (name);

ALTER TABLE work_mode
    ADD CONSTRAINT uc_work_mode_created_by UNIQUE (created_by);

ALTER TABLE work_mode
    ADD CONSTRAINT uc_work_mode_modified_by UNIQUE (modified_by);

ALTER TABLE work_mode
    ADD CONSTRAINT uc_work_mode_name UNIQUE (name);

ALTER TABLE specialisation
    ADD CONSTRAINT DOMAIN_ID_FK FOREIGN KEY (domain_id) REFERENCES domain (id);

ALTER TABLE profile
    ADD CONSTRAINT EMPLOYMENT_TYPE_ID_FK FOREIGN KEY (employment_type_id) REFERENCES employment_type (id);

ALTER TABLE account
    ADD CONSTRAINT FK_ACCOUNT_ON_CREATED_BY FOREIGN KEY (created_by) REFERENCES account (id);

ALTER TABLE account
    ADD CONSTRAINT FK_ACCOUNT_ON_MODIFIED_BY FOREIGN KEY (modified_by) REFERENCES account (id);

ALTER TABLE domain
    ADD CONSTRAINT FK_DOMAIN_ON_CREATED_BY FOREIGN KEY (created_by) REFERENCES account (id);

ALTER TABLE domain
    ADD CONSTRAINT FK_DOMAIN_ON_MODIFIED_BY FOREIGN KEY (modified_by) REFERENCES account (id);

ALTER TABLE employment_type
    ADD CONSTRAINT FK_EMPLOYMENT_TYPE_ON_CREATED_BY FOREIGN KEY (created_by) REFERENCES account (id);

ALTER TABLE employment_type
    ADD CONSTRAINT FK_EMPLOYMENT_TYPE_ON_MODIFIED_BY FOREIGN KEY (modified_by) REFERENCES account (id);

ALTER TABLE job_application
    ADD CONSTRAINT FK_JOB_APPLICATION_ON_CREATED_BY FOREIGN KEY (created_by) REFERENCES account (id);

ALTER TABLE job_application
    ADD CONSTRAINT FK_JOB_APPLICATION_ON_MODIFIED_BY FOREIGN KEY (modified_by) REFERENCES account (id);

ALTER TABLE job_offer
    ADD CONSTRAINT FK_JOB_OFFER_ON_CREATED_BY FOREIGN KEY (created_by) REFERENCES account (id);

ALTER TABLE job_offer
    ADD CONSTRAINT FK_JOB_OFFER_ON_MODIFIED_BY FOREIGN KEY (modified_by) REFERENCES account (id);

ALTER TABLE location
    ADD CONSTRAINT FK_LOCATION_ON_CREATED_BY FOREIGN KEY (created_by) REFERENCES account (id);

ALTER TABLE location
    ADD CONSTRAINT FK_LOCATION_ON_MODIFIED_BY FOREIGN KEY (modified_by) REFERENCES account (id);

ALTER TABLE login_attempt
    ADD CONSTRAINT FK_LOGIN_ATTEMPT_ON_CREATED_BY FOREIGN KEY (created_by) REFERENCES account (id);

ALTER TABLE login_attempt
    ADD CONSTRAINT FK_LOGIN_ATTEMPT_ON_MODIFIED_BY FOREIGN KEY (modified_by) REFERENCES account (id);

ALTER TABLE profile
    ADD CONSTRAINT FK_PROFILE_ON_CREATED_BY FOREIGN KEY (created_by) REFERENCES account (id);

ALTER TABLE profile
    ADD CONSTRAINT FK_PROFILE_ON_MODIFIED_BY FOREIGN KEY (modified_by) REFERENCES account (id);

ALTER TABLE specialisation
    ADD CONSTRAINT FK_SPECIALISATION_ON_CREATED_BY FOREIGN KEY (created_by) REFERENCES account (id);

ALTER TABLE specialisation
    ADD CONSTRAINT FK_SPECIALISATION_ON_MODIFIED_BY FOREIGN KEY (modified_by) REFERENCES account (id);

ALTER TABLE technology
    ADD CONSTRAINT FK_TECHNOLOGY_ON_CREATED_BY FOREIGN KEY (created_by) REFERENCES account (id);

ALTER TABLE technology
    ADD CONSTRAINT FK_TECHNOLOGY_ON_MODIFIED_BY FOREIGN KEY (modified_by) REFERENCES account (id);

ALTER TABLE token
    ADD CONSTRAINT FK_TOKEN_ON_CREATED_BY FOREIGN KEY (created_by) REFERENCES account (id);

ALTER TABLE token
    ADD CONSTRAINT FK_TOKEN_ON_MODIFIED_BY FOREIGN KEY (modified_by) REFERENCES account (id);

ALTER TABLE token_type
    ADD CONSTRAINT FK_TOKEN_TYPE_ON_CREATED_BY FOREIGN KEY (created_by) REFERENCES account (id);

ALTER TABLE token_type
    ADD CONSTRAINT FK_TOKEN_TYPE_ON_MODIFIED_BY FOREIGN KEY (modified_by) REFERENCES account (id);

ALTER TABLE user_role
    ADD CONSTRAINT FK_USER_ROLE_ON_CREATED_BY FOREIGN KEY (created_by) REFERENCES account (id);

ALTER TABLE user_role
    ADD CONSTRAINT FK_USER_ROLE_ON_MODIFIED_BY FOREIGN KEY (modified_by) REFERENCES account (id);

ALTER TABLE work_mode
    ADD CONSTRAINT FK_WORK_MODE_ON_CREATED_BY FOREIGN KEY (created_by) REFERENCES account (id);

ALTER TABLE work_mode
    ADD CONSTRAINT FK_WORK_MODE_ON_MODIFIED_BY FOREIGN KEY (modified_by) REFERENCES account (id);

ALTER TABLE job_application
    ADD CONSTRAINT JOB_APPLICATION_ACCOUNT_ID_FK FOREIGN KEY (job_application_account_id) REFERENCES account (id);

ALTER TABLE job_application
    ADD CONSTRAINT JOB_APPLICATION_JOB_OFFER_ID_FK FOREIGN KEY (job_offer_id) REFERENCES job_offer (id);

ALTER TABLE account
    ADD CONSTRAINT LOCATION_ID_FK FOREIGN KEY (location_id) REFERENCES location (id);

ALTER TABLE login_attempt
    ADD CONSTRAINT LOGIN_ATTEMPT_ACCOUNT_ID_FK FOREIGN KEY (account_id) REFERENCES account (id);

ALTER TABLE profile
    ADD CONSTRAINT PERFERRED_WORK_MODE_ID_FK FOREIGN KEY (perferred_work_mode_id) REFERENCES work_mode (id);

ALTER TABLE profile
    ADD CONSTRAINT PROFILE_ACCOUNT_ID_FK FOREIGN KEY (account_id) REFERENCES account (id);

ALTER TABLE token
    ADD CONSTRAINT TOKEN_ACCOUNT_ID_FK FOREIGN KEY (account_id) REFERENCES account (id);

ALTER TABLE token
    ADD CONSTRAINT TYPE_ID_FK FOREIGN KEY (type_id) REFERENCES token_type (id);

ALTER TABLE account_role
    ADD CONSTRAINT account_role_id_fk FOREIGN KEY (account_id) REFERENCES account (id);

ALTER TABLE account_role
    ADD CONSTRAINT account_role_id_fkZLSmwZ FOREIGN KEY (account_role_id) REFERENCES user_role (id);

ALTER TABLE job_offer_technology
    ADD CONSTRAINT technology_id_fk FOREIGN KEY (technology_id) REFERENCES job_offer (id);

ALTER TABLE profile_technology
    ADD CONSTRAINT technology_id_fk6tZrNA FOREIGN KEY (profile_id) REFERENCES technology (id);

ALTER TABLE profile_technology
    ADD CONSTRAINT technology_id_fkPVHxXb FOREIGN KEY (technology_id) REFERENCES profile (id);

ALTER TABLE job_offer_technology
    ADD CONSTRAINT technology_id_fkikbgW4 FOREIGN KEY (job_offer_id) REFERENCES technology (id);

GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA public TO mok;