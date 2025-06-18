
ALTER table job_application
    DROP COLUMN email_to_send_to;

ALTER table job_application
    DROP CONSTRAINT job_application_account_id_fk;

ALTER table job_application
    RENAME COLUMN job_application_account_id to profile_id;

ALTER table job_application
    ADD CONSTRAINT job_application_profile_id_fk
    FOREIGN KEY (profile_id)
    REFERENCES profile;

INSERT INTO public.profile (id, version, application_limit, preferred_work_mode, preferred_employment_type_name, account_id, created_at)
VALUES (
           gen_random_uuid(),  -- Generate a random UUID for the profile ID
           0,                  -- Version starts at 0
           5,                  -- Application limit (adjust as needed)
           'REMOTE',           -- Preferred work mode (assuming REMOTE, HYBRID, ONSITE are valid values)
           'FULL_TIME',        -- Employment type (assuming FULL_TIME, PART_TIME, CONTRACT are valid values)
           (SELECT id FROM account WHERE login = 'bob'),  -- Get bob's account ID
           NOW()              -- Created timestamp
       );


ALTER TABLE job_application
ADD CONSTRAINT job_application_job_offer_profile_unique UNIQUE (profile_id, job_offer_id);



-- If you want to add some technologies to bob's profile:
-- First, you'll need technology records. Example:
-- INSERT INTO profile_technology (profile_id, technology_id)
-- SELECT
--     (SELECT id FROM profile p JOIN account ac ON ac.id=p.account_id WHERE ac.login = 'bob'),
--     t.id
-- FROM technology t
-- WHERE t.name IN ('Java', 'Spring', 'PostgreSQL')  -- Adjust technology names as available
--     LIMIT 3;
--
-- -- If you want to add preferred locations:
-- INSERT INTO profile_location (profile_id, location_id)
-- SELECT
--     (SELECT id FROM profile p JOIN account ac ON ac.id=p.account_id WHERE ac.login = 'bob'),
--     l.id
-- FROM location l
-- WHERE l.city IN ('Warsaw', 'Krakow')  -- Adjust city names as available
--     LIMIT 2;
