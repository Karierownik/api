ALTER TABLE job_offer
    ADD job_offer_hash_id UUID;

ALTER TABLE job_offer
    ADD CONSTRAINT uc_job_offer_job_offer_hash UNIQUE (job_offer_hash_id);

ALTER TABLE job_offer
    ADD CONSTRAINT JOB_OFFER_HASH_ID_FK FOREIGN KEY (job_offer_hash_id) REFERENCES job_offer_hash (id);

CREATE INDEX job_offer_job_offer_hash_id_index ON job_offer (job_offer_hash_id);