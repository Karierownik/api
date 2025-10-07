CREATE TABLE company
(
    id          UUID        NOT NULL,
    version     BIGINT      NOT NULL,
    created_by  UUID,
    created_at  TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    modified_at TIMESTAMP WITHOUT TIME ZONE,
    modified_by UUID,
    name        VARCHAR(80) NOT NULL,
    img_url     VARCHAR(80),
    email       VARCHAR(50),
    CONSTRAINT pk_company PRIMARY KEY (id)
);

INSERT INTO company (id, version, created_at, modified_at, name)
VALUES ('00000000-0000-0000-0000-000000000001', 1, '2025-06-10 09:25:00.000000', '2025-06-10 09:25:00.000000',
        'Karierownik');

ALTER TABLE job_offer
    ADD company_id UUID;

UPDATE job_offer
SET company_id = '00000000-0000-0000-0000-000000000001';

ALTER TABLE job_offer
    ALTER COLUMN company_id SET NOT NULL;

ALTER TABLE company
    ADD CONSTRAINT uc_company_name UNIQUE (name);

ALTER TABLE job_offer
    ADD CONSTRAINT COMPANY_ID_FK FOREIGN KEY (company_id) REFERENCES company (id);

ALTER TABLE company
    ADD CONSTRAINT FK_COMPANY_ON_CREATED_BY FOREIGN KEY (created_by) REFERENCES account (id);
CREATE INDEX company_created_by_index ON company (created_by);

ALTER TABLE company
    ADD CONSTRAINT FK_COMPANY_ON_MODIFIED_BY FOREIGN KEY (modified_by) REFERENCES account (id);
CREATE INDEX company_modified_by_index ON company (modified_by);

GRANT SELECT, INSERT, UPDATE, DELETE ON company TO admin;
GRANT SELECT, INSERT, UPDATE, DELETE ON company TO moop;