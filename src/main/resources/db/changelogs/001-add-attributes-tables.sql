CREATE TABLE account_attribute
(
    account_id   UUID         NOT NULL,
    attribute_id UUID         NOT NULL,
    value        VARCHAR(255) NOT NULL,
    account      UUID         NOT NULL,
    attribute    UUID         NOT NULL,
    CONSTRAINT pk_account_attribute PRIMARY KEY (account, attribute)
);

CREATE TABLE attribute
(
    id          UUID         NOT NULL,
    version     BIGINT       NOT NULL,
    created_by  UUID,
    created_at  TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    modified_at TIMESTAMP WITHOUT TIME ZONE,
    modified_by UUID,
    name        VARCHAR(255) NOT NULL,
    CONSTRAINT pk_attribute PRIMARY KEY (id)
);

ALTER TABLE attribute
    ADD CONSTRAINT uc_attribute_name UNIQUE (name);

ALTER TABLE account_attribute
    ADD CONSTRAINT ACCOUNT_ATTRIBUTE_ACCOUNT_ID_FK FOREIGN KEY (account_id) REFERENCES account (id);

CREATE INDEX account_attribute_account_id_index ON account_attribute (account_id);

ALTER TABLE account_attribute
    ADD CONSTRAINT ACCOUNT_ATTRIBUTE_ATTRIBUTE_ID_FK FOREIGN KEY (attribute_id) REFERENCES attribute (id);

CREATE INDEX account_attribute_attribute_id_index ON account_attribute (attribute_id);

ALTER TABLE attribute
    ADD CONSTRAINT FK_ATTRIBUTE_ON_CREATED_BY FOREIGN KEY (created_by) REFERENCES account (id);

ALTER TABLE attribute
    ADD CONSTRAINT FK_ATTRIBUTE_ON_MODIFIED_BY FOREIGN KEY (modified_by) REFERENCES account (id);

GRANT SELECT, INSERT, UPDATE, DELETE ON public.account_attribute TO mok;
GRANT SELECT ON public.attribute TO mok;

INSERT INTO attribute (id, version, created_at, modified_at, name)
VALUES ('00000000-0000-0000-0000-000000000002', 0, NOW(), NULL, 'page_size'),
       ('00000000-0000-0000-0000-000000000003', 0, NOW(), NULL, 'sort_by'),
       ('00000000-0000-0000-0000-000000000004', 0, NOW(), NULL, 'desc');
