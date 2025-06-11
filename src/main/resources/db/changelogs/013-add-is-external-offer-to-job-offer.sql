ALTER TABLE job_offer
    ADD is_external_offer BOOLEAN DEFAULT FALSE;

ALTER TABLE job_offer
    ALTER COLUMN is_external_offer SET NOT NULL;
