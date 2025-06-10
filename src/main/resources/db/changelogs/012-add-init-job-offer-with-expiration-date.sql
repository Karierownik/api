INSERT INTO job_offer (id, version, created_at, modified_at, job_title, content, expiration_date, state,
                       employment_type, expertise_area,
                       work_mode, specialisation_id, origin_url, location_id, company_id)
VALUES ('6a000000-0000-0000-0000-000000000021', 1, '2025-06-15 09:00:00.000000', '2025-06-15 09:00:00.000000',
        'Cloud Infrastructure Engineer (AWS/GCP)',
        'Lead deployment and automation of cloud systems using **Terraform, Ansible, and CI/CD tools**. Experience with multi-cloud environments and proactive monitoring solutions is a must. Remote-first, occasional travel to HQ.',
        '2025-06-09', 'PUBLISHED', 'FULL_TIME', 'SENIOR', 'REMOTE', '73000000-0000-0000-0000-000000000007',
        'https://skyreach.io/jobs/cloud-infra-engineer', '7de62ad6-e1ca-441e-88bb-6f5559a03d78',
        '00000000-0000-0000-0000-000000000001');

INSERT INTO job_offer_technology (job_offer_id, technology_id)
VALUES ('6a000000-0000-0000-0000-000000000021', '74000000-0000-0000-0000-000000000021'),
       ('6a000000-0000-0000-0000-000000000021', '74000000-0000-0000-0000-000000000022'),
       ('6a000000-0000-0000-0000-000000000021', '74000000-0000-0000-0000-000000000023');

INSERT INTO job_offer (id, version, created_at, modified_at, job_title, content, expiration_date, state,
                       employment_type, expertise_area,
                       work_mode, specialisation_id, origin_url, location_id, company_id)
VALUES ('6a000000-0000-0000-0000-000000000022', 1, '2025-06-15 10:30:00.000000', '2025-06-15 10:30:00.000000',
        'Platform Reliability Engineer',
        'Focus on system reliability engineering in high-availability microservice environments. Strong background in **Kubernetes, monitoring, on-call rotations**, and infrastructure as code. Role based in London, hybrid working model.',
        '2025-06-09', 'PUBLISHED', 'FULL_TIME', 'MID', 'HYBRID', '73000000-0000-0000-0000-000000000007',
        'https://nimbustech.com/jobs/reliability-engineer', '7de62ad6-e1ca-441e-88bb-6f5559a03d78',
        '00000000-0000-0000-0000-000000000001');

INSERT INTO job_offer_technology (job_offer_id, technology_id)
VALUES ('6a000000-0000-0000-0000-000000000022', '74000000-0000-0000-0000-000000000021'),
       ('6a000000-0000-0000-0000-000000000022', '74000000-0000-0000-0000-000000000024'),
       ('6a000000-0000-0000-0000-000000000022', '74000000-0000-0000-0000-000000000023');