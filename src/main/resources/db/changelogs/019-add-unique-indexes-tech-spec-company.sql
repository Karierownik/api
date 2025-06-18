CREATE UNIQUE INDEX unique_specialisation_name_lower ON specialisation (LOWER(name));
CREATE UNIQUE INDEX unique_company_name_lower ON company (LOWER(name));
CREATE UNIQUE INDEX unique_technology_name_lower ON technology (LOWER(name));