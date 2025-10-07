INSERT INTO job_offer (id, version, created_at, modified_at, job_title, content, state, employment_type, expertise_area,
                       work_mode, company_email, company_name, specialisation_id, origin_url, location_id)
VALUES ('6a000000-0000-0000-0000-000000000001', 1, '2025-06-10 09:00:00.000000', '2025-06-10 09:00:00.000000',
        'Senior Java Developer',
        'We are seeking an experienced Java developer to join our distributed team working on financial systems. Requirements: 5+ years Java, Spring Boot, microservices, cloud experience.',
        'PUBLISHED', 'FULL_TIME', 'SENIOR', 'REMOTE',
        'careers@fintechx.com', 'FinTech X', '73000000-0000-0000-0000-000000000001',
        'https://fintechx.com/careers/123', '7de62ad6-e1ca-441e-88bb-6f5559a03d78'),

       ('6a000000-0000-0000-0000-000000000002', 1, '2025-06-10 09:05:00.000000', '2025-06-10 09:05:00.000000',
        'Java Spring Boot Engineer',
        'Join our e-commerce platform team! Required skills: Java 11+, Spring Boot, REST APIs, Kubernetes. Nice to have: AWS, CI/CD pipelines.',
        'PUBLISHED', 'FULL_TIME', 'MID', 'HYBRID',
        'hr@shopcore.com', 'ShopCore', '73000000-0000-0000-0000-000000000001',
        'https://shopcore.com/jobs/456', '7de62ad6-e1ca-441e-88bb-6f5559a03d78'),

       ('6a000000-0000-0000-0000-000000000003', 1, '2025-06-10 09:10:00.000000', '2025-06-10 09:10:00.000000',
        'Backend Java Developer',
        'Part-time position for Java developer to maintain legacy systems. Spring Boot, JPA, SQL required. 20-30 hours/week.',
        'PUBLISHED', 'PART_TIME', 'JUNIOR', 'REMOTE',
        'jobs@legacytech.io', 'LegacyTech Solutions', '73000000-0000-0000-0000-000000000001',
        'https://legacytech.io/careers', '7de62ad6-e1ca-441e-88bb-6f5559a03d78'),

       ('6a000000-0000-0000-0000-000000000004', 1, '2025-06-10 09:15:00.000000', '2025-06-10 09:15:00.000000',
        'Spring Boot Microservices Architect',
        'Lead our microservices transformation! 8+ years Java/Spring Boot, Docker, Kafka, event-driven architecture. On-site position.',
        'PUBLISHED', 'FULL_TIME', 'EXPERT', 'LOCAL',
        'talent@bankcorp.com', 'BankCorp', '73000000-0000-0000-0000-000000000001',
        'https://bankcorp.com/jobs/789', '7de62ad6-e1ca-441e-88bb-6f5559a03d78'),

       ('6a000000-0000-0000-0000-000000000005', 1, '2025-06-10 09:20:00.000000', '2025-06-10 09:20:00.000000',
        'Java/Spring Boot Mentor',
        'Seeking experienced developer to mentor junior engineers. Part-time flexible hours. Must have 5+ years Spring Boot experience.',
        'PUBLISHED', 'PART_TIME', 'SENIOR', 'NO_PREFERENCE',
        'education@devacademy.edu', 'Dev Academy', '73000000-0000-0000-0000-000000000001',
        'https://devacademy.edu/mentors', '7de62ad6-e1ca-441e-88bb-6f5559a03d78');

INSERT INTO job_offer_technology (job_offer_id, technology_id)
VALUES ('6a000000-0000-0000-0000-000000000001', '74000000-0000-0000-0000-000000000001'),
       ('6a000000-0000-0000-0000-000000000001', '74000000-0000-0000-0000-000000000002'),
       ('6a000000-0000-0000-0000-000000000001', '74000000-0000-0000-0000-000000000011'),
       ('6a000000-0000-0000-0000-000000000002', '74000000-0000-0000-0000-000000000011'),
       ('6a000000-0000-0000-0000-000000000002', '74000000-0000-0000-0000-000000000001'),
       ('6a000000-0000-0000-0000-000000000002', '74000000-0000-0000-0000-000000000002'),
       ('6a000000-0000-0000-0000-000000000003', '74000000-0000-0000-0000-000000000001'),
       ('6a000000-0000-0000-0000-000000000003', '74000000-0000-0000-0000-000000000002'),
       ('6a000000-0000-0000-0000-000000000004', '74000000-0000-0000-0000-000000000001'),
       ('6a000000-0000-0000-0000-000000000004', '74000000-0000-0000-0000-000000000002'),
       ('6a000000-0000-0000-0000-000000000005', '74000000-0000-0000-0000-000000000001'),
       ('6a000000-0000-0000-0000-000000000005', '74000000-0000-0000-0000-000000000002');

INSERT INTO job_offer (id, version, created_at, modified_at, job_title, content, state, employment_type, expertise_area,
                       work_mode, company_email, company_name, specialisation_id, origin_url, location_id)
VALUES ('6a000000-0000-0000-0000-000000000006', 1, '2025-06-10 09:25:00.000000', '2025-06-10 09:25:00.000000',
        'Senior Node.js Developer',
        'Lead our API development team building scalable microservices. Required: 5+ years Node.js, Express, TypeScript, AWS Lambda. Bonus: GraphQL experience.',
        'PUBLISHED', 'FULL_TIME', 'SENIOR', 'REMOTE',
        'careers@apistudio.com', 'API Studio', '73000000-0000-0000-0000-000000000001',
        'https://apistudio.com/jobs/node-dev', '7de62ad6-e1ca-441e-88bb-6f5559a03d78'),

       ('6a000000-0000-0000-0000-000000000007', 1, '2025-06-10 09:30:00.000000', '2025-06-10 09:30:00.000000',
        'Full Stack Node.js Engineer',
        'Develop our SaaS platform with Node.js backend and React frontend. Requirements: NestJS, MongoDB, Docker. 3 days/week onsite required.',
        'PUBLISHED', 'FULL_TIME', 'MID', 'HYBRID',
        'hiring@cloudappz.io', 'CloudAppz', '73000000-0000-0000-0000-000000000001',
        'https://cloudappz.io/careers/789', '7de62ad6-e1ca-441e-88bb-6f5559a03d78');


INSERT INTO job_offer_technology (job_offer_id, technology_id)
VALUES ('6a000000-0000-0000-0000-000000000006', '74000000-0000-0000-0000-000000000003'),
       ('6a000000-0000-0000-0000-000000000007', '74000000-0000-0000-0000-000000000003');

INSERT INTO job_offer (id, version, created_at, modified_at, job_title, content, state, employment_type, expertise_area,
                       work_mode, company_email, company_name, specialisation_id, origin_url, location_id)
VALUES ('6a000000-0000-0000-0000-000000000008', 1, '2025-06-10 09:35:00.000000', '2025-06-10 09:35:00.000000',
        'Django Backend Developer',
        'Build REST APIs for our education platform. Must have: Django REST Framework, PostgreSQL, Celery. 3+ years professional Python experience required.',
        'PUBLISHED', 'FULL_TIME', 'MID', 'REMOTE',
        'jobs@edutech.com', 'EduTech Solutions', '73000000-0000-0000-0000-000000000001',
        'https://edutech.com/jobs/backend', '7de62ad6-e1ca-441e-88bb-6f5559a03d78'),

       ('6a000000-0000-0000-0000-000000000009', 1, '2025-06-10 09:40:00.000000', '2025-06-10 09:40:00.000000',
        'Python/Django Team Lead',
        'Lead a team developing CMS solutions. Requirements: 7+ years Django, AWS deployment, CI/CD pipelines. Must work from our Berlin office.',
        'PUBLISHED', 'FULL_TIME', 'SENIOR', 'LOCAL',
        'recruitment@contentengine.com', 'ContentEngine', '73000000-0000-0000-0000-000000000001',
        'https://contentengine.com/careers/lead', '7de62ad6-e1ca-441e-88bb-6f5559a03d78');

INSERT INTO job_offer_technology (job_offer_id, technology_id)
VALUES ('6a000000-0000-0000-0000-000000000008', '74000000-0000-0000-0000-000000000004'),
       ('6a000000-0000-0000-0000-000000000009', '74000000-0000-0000-0000-000000000004');

INSERT INTO job_offer (id, version, created_at, modified_at, job_title, content, state, employment_type, expertise_area,
                       work_mode, company_email, company_name, specialisation_id, origin_url, location_id)
VALUES ('6a000000-0000-0000-0000-000000000010', 1, '2025-06-10 09:45:00.000000', '2025-06-10 09:45:00.000000',
        'Golang Microservices Developer',
        'Develop high-performance distributed systems in Go. Required: gRPC, Kubernetes, Redis. 2 days/week in London office.',
        'PUBLISHED', 'FULL_TIME', 'MID', 'HYBRID',
        'talent@distributedx.co.uk', 'DistributedX', '73000000-0000-0000-0000-000000000001',
        'https://distributedx.co.uk/jobs/golang', '7de62ad6-e1ca-441e-88bb-6f5559a03d78'),

       ('6a000000-0000-0000-0000-000000000011', 1, '2025-06-10 09:50:00.000000', '2025-06-10 09:50:00.000000',
        'Senior Go Engineer',
        'Part-time role maintaining our blockchain node software. Must have: 5+ years Go, distributed systems, cryptography basics. 20h/week flexible schedule.',
        'PUBLISHED', 'PART_TIME', 'SENIOR', 'REMOTE',
        'team@blockcore.tech', 'BlockCore', '73000000-0000-0000-0000-000000000001',
        'https://blockcore.tech/hiring', '7de62ad6-e1ca-441e-88bb-6f5559a03d78');

INSERT INTO job_offer_technology (job_offer_id, technology_id)
VALUES ('6a000000-0000-0000-0000-000000000010', '74000000-0000-0000-0000-000000000005'),
       ('6a000000-0000-0000-0000-000000000011', '74000000-0000-0000-0000-000000000005');


INSERT INTO job_offer (id, version, created_at, modified_at, job_title, content, state, employment_type, expertise_area,
                       work_mode, company_email, company_name, specialisation_id, origin_url, location_id)
VALUES ('6a000000-0000-0000-0000-000000000012', 1, '2025-06-10 10:00:00.000000', '2025-06-10 10:00:00.000000',
        'Frontend Developer (React/TypeScript/Vue/Angular)',
        'Join our team to build modern web applications using React, TypeScript, Vue, or Angular. We value expertise in any of these technologies. Responsibilities include developing responsive UIs, state management, and API integration. Fully remote position with quarterly team meetups.',
        'PUBLISHED', 'FULL_TIME', 'MID', 'REMOTE',
        'careers@frontendhub.com', 'FrontendHub', '73000000-0000-0000-0000-000000000002',
        'https://frontendhub.com/jobs/fullstack', '7de62ad6-e1ca-441e-88bb-6f5559a03d78');

INSERT INTO job_offer_technology (job_offer_id, technology_id)
VALUES ('6a000000-0000-0000-0000-000000000012', '74000000-0000-0000-0000-000000000006'),
       ('6a000000-0000-0000-0000-000000000012', '74000000-0000-0000-0000-000000000007'),
       ('6a000000-0000-0000-0000-000000000012', '74000000-0000-0000-0000-000000000008'),
       ('6a000000-0000-0000-0000-000000000012', '74000000-0000-0000-0000-000000000009');

INSERT INTO job_offer (id, version, created_at, modified_at, job_title, content, state, employment_type, expertise_area,
                       work_mode, company_email, company_name, specialisation_id, origin_url, location_id)
VALUES ('6a000000-0000-0000-0000-000000000013', 1, '2025-06-10 11:30:00.000000', '2025-06-10 11:30:00.000000',
        'Frontend Developer (Sass/CSS Architecture)',
        'We are looking for a skilled Frontend Developer with strong expertise in **Sass (SCSS)** to improve our CSS architecture and design systems. Responsibilities include creating maintainable stylesheets, implementing BEM methodology, and optimizing frontend performance. Experience with CSS frameworks (Bootstrap, Tailwind) is a plus. Hybrid work (3 days remote, 2 days in office).',
        'PUBLISHED', 'FULL_TIME', 'MID', 'HYBRID',
        'hr@uistudio.com', 'UI Studio', '73000000-0000-0000-0000-000000000002',
        'https://uistudio.com/careers/sass-developer', '7de62ad6-e1ca-441e-88bb-6f5559a03d78');


INSERT INTO job_offer_technology (job_offer_id, technology_id)
VALUES ('6a000000-0000-0000-0000-000000000013', '74000000-0000-0000-0000-000000000010');

INSERT INTO job_offer (id, version, created_at, modified_at, job_title, content, state, employment_type, expertise_area,
                       work_mode, company_email, company_name, specialisation_id, origin_url, location_id)
VALUES ('6a000000-0000-0000-0000-000000000014', 1, '2025-06-11 08:20:00.000000', '2025-06-11 08:20:00.000000',
        'Senior SQL Database Engineer',
        'Design and optimize complex SQL queries, stored procedures, and database schemas for high-traffic applications. Must have expertise in **PostgreSQL/MySQL**, query tuning, and ETL processes. Familiarity with NoSQL (MongoDB) is a plus. Fully remote with optional quarterly on-site meetings.',
        'PUBLISHED', 'FULL_TIME', 'SENIOR', 'REMOTE',
        'data-jobs@dbtech.io', 'DBTech Solutions', '73000000-0000-0000-0000-000000000004',
        'https://dbtech.io/careers/sql-engineer', '7de62ad6-e1ca-441e-88bb-6f5559a03d78');

INSERT INTO job_offer_technology (job_offer_id, technology_id)
VALUES ('6a000000-0000-0000-0000-000000000014', '74000000-0000-0000-0000-000000000011');

INSERT INTO job_offer (id, version, created_at, modified_at, job_title, content, state, employment_type, expertise_area,
                       work_mode, company_email, company_name, specialisation_id, origin_url, location_id)
VALUES ('6a000000-0000-0000-0000-000000000015', 1, '2025-06-11 09:45:00.000000', '2025-06-11 09:45:00.000000',
        'Data Analyst - Python & Pandas Expert',
        'Analyze large datasets using **Python (Pandas, NumPy)** to generate business insights. Responsibilities include data cleaning, visualization (OpenCV), and automated reporting. Experience with SQL and Jupyter Notebooks required. Hybrid role (3 days remote, 2 days in London office).',
        'PUBLISHED', 'FULL_TIME', 'MID', 'HYBRID',
        'talent@datainsights.co.uk', 'DataInsights Ltd', '73000000-0000-0000-0000-000000000004',
        'https://datainsights.co.uk/jobs/pandas-analyst', '7de62ad6-e1ca-441e-88bb-6f5559a03d78');

INSERT INTO job_offer_technology (job_offer_id, technology_id)
VALUES ('6a000000-0000-0000-0000-000000000015', '74000000-0000-0000-0000-000000000012'),
       ('6a000000-0000-0000-0000-000000000015', '74000000-0000-0000-0000-000000000020');


INSERT INTO job_offer (id, version, created_at, modified_at, job_title, content, state, employment_type, expertise_area,
                       work_mode, company_email, company_name, specialisation_id, origin_url, location_id)
VALUES ('6a000000-0000-0000-0000-000000000016', 1, '2025-06-12 10:00:00.000000', '2025-06-12 10:00:00.000000',
        'Senior ML Engineer - TensorFlow/PyTorch Expert',
        'Develop cutting-edge AI models using **TensorFlow or PyTorch** for computer vision and NLP applications. Required: 5+ years of experience in deep learning, model optimization, and deployment (ONNX, TensorRT). Bonus: Experience with **Keras, scikit-learn, or OpenCV**. Fully remote with flexible hours.',
        'PUBLISHED', 'FULL_TIME', 'SENIOR', 'REMOTE',
        'ml-jobs@ai-innovations.com', 'AI Innovations', '73000000-0000-0000-0000-000000000003',
        'https://ai-innovations.com/careers/ml-engineer', '7de62ad6-e1ca-441e-88bb-6f5559a03d78');

INSERT INTO job_offer_technology (job_offer_id, technology_id)
VALUES ('6a000000-0000-0000-0000-000000000016', '74000000-0000-0000-0000-000000000016'),
       ('6a000000-0000-0000-0000-000000000016', '74000000-0000-0000-0000-000000000017');

INSERT INTO job_offer (id, version, created_at, modified_at, job_title, content, state, employment_type, expertise_area,
                       work_mode, company_email, company_name, specialisation_id, origin_url, location_id)
VALUES ('6a000000-0000-0000-0000-000000000017', 1, '2025-06-12 11:30:00.000000', '2025-06-12 11:30:00.000000',
        'Computer Vision Engineer - OpenCV/PyTorch',
        'Build real-time vision systems using **OpenCV and PyTorch**. Tasks include object detection, image segmentation, and video analytics. Familiarity with **TensorFlow Lite** for edge deployment is a plus. Hybrid role (London office 2 days/week).',
        'PUBLISHED', 'FULL_TIME', 'MID', 'HYBRID',
        'careers@visiontech.ai', 'VisionTech', '73000000-0000-0000-0000-000000000003',
        'https://visiontech.ai/jobs/cv-engineer', '7de62ad6-e1ca-441e-88bb-6f5559a03d78');


INSERT INTO job_offer_technology (job_offer_id, technology_id)
VALUES ('6a000000-0000-0000-0000-000000000017', '74000000-0000-0000-0000-000000000017'),
       ('6a000000-0000-0000-0000-000000000017', '74000000-0000-0000-0000-000000000020');


INSERT INTO job_offer (id, version, created_at, modified_at, job_title, content, state, employment_type, expertise_area,
                       work_mode, company_email, company_name, specialisation_id, origin_url, location_id)
VALUES ('6a000000-0000-0000-0000-000000000018', 1, '2025-06-12 13:15:00.000000', '2025-06-12 13:15:00.000000',
        'Data Scientist - ML Modeling (scikit-learn/Keras)',
        'Design predictive models using **scikit-learn** and **Keras** for tabular and time-series data. Responsibilities include feature engineering, hyperparameter tuning, and A/B testing. Experience with **TensorFlow/PyTorch** is optional but welcomed. Fully on-site in London with relocation support.',
        'PUBLISHED', 'FULL_TIME', 'MID', 'LOCAL',
        'ds-team@thedatalab.co.uk', 'The Data Lab', '73000000-0000-0000-0000-000000000003',
        'https://thedatalab.co.uk/jobs/data-scientist', '7de62ad6-e1ca-441e-88bb-6f5559a03d78');


INSERT INTO job_offer_technology (job_offer_id, technology_id)
VALUES ('6a000000-0000-0000-0000-000000000018', '74000000-0000-0000-0000-000000000018'),
       ('6a000000-0000-0000-0000-000000000018', '74000000-0000-0000-0000-000000000019');

INSERT INTO job_offer (id, version, created_at, modified_at, job_title, content, state, employment_type, expertise_area,
                       work_mode, company_email, company_name, specialisation_id, origin_url, location_id)
VALUES ('6a000000-0000-0000-0000-000000000019', 1, '2025-06-15 09:00:00.000000', '2025-06-15 09:00:00.000000',
        'Senior Cloud Solutions Architect',
        'Design and implement scalable cloud solutions on **AWS, Azure, or GCP**. Key tasks include infrastructure-as-code (Terraform/CDK), Kubernetes orchestration, and cost optimization. Requires certifications (e.g., AWS Solutions Architect Pro) and 5+ years of cloud migration experience. Fully remote with global team collaboration.',
        'PUBLISHED', 'FULL_TIME', 'SENIOR', 'REMOTE',
        'cloud-careers@skyreach.io', 'SkyReach Cloud', '73000000-0000-0000-0000-000000000007',
        'https://skyreach.io/jobs/cloud-architect', '7de62ad6-e1ca-441e-88bb-6f5559a03d78');


INSERT INTO job_offer_technology (job_offer_id, technology_id)
VALUES ('6a000000-0000-0000-0000-000000000019', '74000000-0000-0000-0000-000000000021'),
       ('6a000000-0000-0000-0000-000000000019', '74000000-0000-0000-0000-000000000022'),
       ('6a000000-0000-0000-0000-000000000019', '74000000-0000-0000-0000-000000000023');


INSERT INTO job_offer (id, version, created_at, modified_at, job_title, content, state, employment_type, expertise_area,
                       work_mode, company_email, company_name, specialisation_id, origin_url, location_id)
VALUES ('6a000000-0000-0000-0000-000000000020', 1, '2025-06-15 10:30:00.000000', '2025-06-15 10:30:00.000000',
        'DevOps Engineer (Cloud & Kubernetes Specialist)',
        'Automate CI/CD pipelines and manage cloud-native environments (**AWS EKS/Azure AKS/GKE**). Must have hands-on experience with **Kubernetes, Docker, Helm, and monitoring tools (Prometheus/Grafana)**. Bonus: Python/Bash scripting. Hybrid role (3 days remote, 2 days in London office).',
        'PUBLISHED', 'FULL_TIME', 'MID', 'HYBRID',
        'devops@nimbustech.com', 'Nimbus Technologies', '73000000-0000-0000-0000-000000000007',
        'https://nimbustech.com/jobs/devops-engineer', '7de62ad6-e1ca-441e-88bb-6f5559a03d78');

INSERT INTO job_offer_technology (job_offer_id, technology_id)
VALUES ('6a000000-0000-0000-0000-000000000020', '74000000-0000-0000-0000-000000000021'),
       ('6a000000-0000-0000-0000-000000000020', '74000000-0000-0000-0000-000000000024'),
       ('6a000000-0000-0000-0000-000000000020', '74000000-0000-0000-0000-000000000023');
