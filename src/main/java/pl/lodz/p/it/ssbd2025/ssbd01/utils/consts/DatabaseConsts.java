package pl.lodz.p.it.ssbd2025.ssbd01.utils.consts;

public class DatabaseConsts {

    private DatabaseConsts() {
    }

    /* abstract entity */
    public static final String ID = "id";
    public static final String ABSTRACT_ENTITY_CREATED_BY = "created_by";
    public static final String ABSTRACT_ENTITY_MODIFIED_BY = "modified_by";
    public static final String ABSTRACT_ENTITY_CREATED_AT = "created_at";
    public static final String ABSTRACT_ENTITY_MODIFIED_AT = "modified_at";
    public static final String ABSTRACT_ENTITY_VERSION = "version";


    /* account */
    public static final String ACCOUNT_TABLE = "account";
    public static final String ACCOUNT_LOGIN = "login";
    public static final String ACCOUNT_PASSWORD_HASH = "password_hash";
    public static final String ACCOUNT_FIRST_NAME = "first_name";
    public static final String ACCOUNT_LAST_NAME = "last_name";
    public static final String ACCOUNT_EMAIL = "email";
    public static final String ACCOUNT_LANGUAGE = "language";
    public static final String ACCOUNT_TWO_FACTOR_ENABLED = "two_factor_enabled";
    public static final String ACCOUNT_ACTIVE = "active";
    public static final String ACCOUNT_VERIFIED = "verified";
    public static final String ACCOUNT_IS_PASSWORD_CHANGE_REQUIRED = "is_password_change_required";
    public static final String ACCOUNT_LOCATION_ID = "location_id";
    public static final String ACCOUNT_LOCATION_ID_FK = "location_id_fk";
    public static final String ACCOUNT_BLOCKED_TILL = "blocked_till";
    public static final String ACCOUNT_ROLE_TABLE = "account_role";
    public static final String ACCOUNT_ROLE_ID = "account_role_id";
    public static final String ACCOUNT_ROLE_ID_FK = "account_role_id_fk";
    public static final String USER_ROLE_ACCOUNT_ID_FK = "user_role_account_id_fk";
    public static final String ACCOUNT_PASSWORD_HASHES = "password_hash";
    public static final String ACCOUNT_PASSWORD_HASHES_FK = "password_hash_fk";
    public static final String ACCOUNT_ID = "account_id";
    public static final String ACCOUNT_LAST_BLOCKED = "account_last_blocked";
    public static final String ACCOUNT_BLOCKED_FOR_INACTIVITY = "blocked_for_inactivity";

    /* location */
    public static final String LOCATION_TABLE = "location";
    public static final String LOCATION_NAME = "name";

    /* role */
    public static final String ROLE_TABLE = "role";
    public static final String ROLE_NAME = "name";

    /* login attempt */
    public static final String LOGIN_ATTEMPT_TABLE = "login_attempt";
    public static final String LOGIN_ATTEMPT_TIME = "time";
    public static final String LOGIN_ATTEMPT_IP_ADDRESS = "ip_address";
    public static final String LOGIN_ATTEMPT_SUCCESS = "success";
    public static final String LOGIN_ATTEMPT_ACCOUNT_ID_FK = "login_attempt_account_id_fk";

    /* token table */
    public static final String TOKEN_TABLE = "token";
    public static final String TOKEN_ACCOUNT_ID_FK = "token_account_id_fk";
    public static final String TOKEN_CONTENT = "content";
    public static final String TOKEN_EXPIRES_AT = "expires_at";
    public static final String TOKEN_TYPE = "type";

    /* job offer */
    public static final String JOB_OFFER_TABLE = "job_offer";
    public static final String JOB_OFFER_JOB_TITLE = "job_title";
    public static final String JOB_OFFER_COMPANY_NAME = "company_name";
    public static final String JOB_OFFER_CONTENT = "content";
    public static final String JOB_OFFER_WORK_MODE = "work_mode";
    public static final String JOB_OFFER_ORIGIN_URL = "origin_url";
    public static final String JOB_OFFER_EMPLOYMENT_TYPE = "employment_type";
    public static final String JOB_OFFER_EXPERTISE_AREA = "expertise_area";
    public static final String JOB_OFFER_STATE = "state";
    public static final String JOB_OFFER_EXPIRATION_DATE = "expiration_date";
    public static final String JOB_OFFER_LOCATION_ID = "location_id";
    public static final String JOB_OFFER_LOCATION_ID_FK = "location_id_fk";

    public static final String JOB_OFFER_COMPANY_ID = "company_id";
    public static final String JOB_OFFER_COMPANY_ID_FK = "company_id_fk";


    public static final String JOB_OFFER_TECHNOLOGY_TABLE = "job_offer_technology";
    public static final String JOB_OFFER_TECHNOLOGY_TECHNOLOGY_ID = "technology_id";
    public static final String JOB_OFFER_TECHNOLOGY_TECHNOLOGY_ID_FK = "technology_id_fk";
    public static final String JOB_OFFER_TECHNOLOGY_JOB_OFFER_ID = "job_offer_id";
    public static final String JOB_OFFER_TECHNOLOGY_JOB_OFFER_ID_FK = "job_offer_id_fk";
    public static final String JOB_OFFER_SPECIALISATION_SPECIALISATION_ID = "specialisation_id";
    public static final String JOB_OFFER_SPECIALISATION_SPECIALISATION_ID_FK = "specialisation_id_fk";

    public static final String JOB_OFFER_IS_EXTERNAL_OFFER = "is_external_offer";

    public static final String JOB_OFFER_JOB_OFFER_HASH_ID = "job_offer_hash_id";
    public static final String JOB_OFFER_JOB_OFFER_HASH_ID_FK = "job_offer_hash_id_fk";

    /* profile */
    public static final String PROFILE_TABLE = "profile";
    public static final String PROFILE_TECHNOLOGY_TABLE = "profile_technology";
    public static final String PROFILE_PREFERRED_WORK_MODE = "preferred_work_mode";
    public static final String PROFILE_TECHNOLOGY_TECHNOLOGY_ID = "technology_id";
    public static final String PROFILE_TECHNOLOGY_TECHNOLOGY_ID_FK = "profile_technology_id_fk";
    public static final String PROFILE_TECHNOLOGY_PROFILE_ID = "profile_id";
    public static final String PROFILE_TECHNOLOGY_PROFILE_ID_FK = "profile_id_fk";
    public static final String PROFILE_ACCOUNT_ID = "account_id";
    public static final String PROFILE_ACCOUNT_ID_FK = "profile_account_id_fk";
    public static final String PROFILE_APPLICATION_LIMIT = "application_limit";
    public static final String PROFILE_LOCATION_TABLE = "profile_location";
    public static final String PROFILE_LOCATION_PROFILE_ID = "profile_id";
    public static final String PROFILE_LOCATION_PROFILE_ID_FK = "profile_id_fk";
    public static final String PROFILE_LOCATION_LOCATION_ID = "location_id";
    public static final String PROFILE_LOCATION_LOCATION_ID_FK = "location_id_fk";
    public static final String PROFILE_EMPLOYMENT_TYPE_NAME = "preferred_employment_type_name";

    /* attributes */
    public static final String ATTRIBUTE_TABLE = "attribute";
    public static final String ATTRIBUTE_NAME = "name";

    /* attributes - accounts  */
    public static final String ACCOUNT_ATTRIBUTE_TABLE = "account_attribute";
    public static final String ACCOUNT_ATTRIBUTE_ATTRIBUTE_ID = "attribute_id";
    public static final String ACCOUNT_ATTRIBUTE_ACCOUNT_ID = "account_id";
    public static final String ACCOUNT_ATTRIBUTE_ATTRIBUTE_ID_FK = "account_attribute_attribute_id_fk";
    public static final String ACCOUNT_ATTRIBUTE_ACCOUNT_ID_FK = "account_attribute_account_id_fk";
    public static final String ACCOUNT_ATTRIBUTE_VALUE = "value";

    /* technology */

    public static final String TECHNOLOGY_TABLE = "technology";
    public static final String TECHNOLOGY_NAME = "name";
    public static final String TECHNOLOGY_DESCRIPTION = "description";
    public static final String TECHNOLOGY_JOB_OFFER_COUNT = "job_offer_count";
    public static final String TECHNOLOGY_IMAGE_URL = "image_url";


    /* specialisation */

    public static final String SPECIALISATION_TABLE = "specialisation";
    public static final String SPECIALISATION_NAME = "name";
    public static final String SPECIALISATION_DESCRIPTION = "description";
    public static final String SPECIALISATION_DOMAIN_DOMAIN_ID = "domain_id";
    public static final String SPECIALISATION_DOMAIN_DOMAIN_ID_FK = "domain_id_fk";

    /* domain*/

    public static final String DOMAIN_TABLE = "domain";
    public static final String DOMAIN_NAME = "name";
    public static final String DOMAIN_DESCRIPTION = "description";


    /* company */
    public static final String COMPANY_TABLE = "company";
    public static final String COMPANY_NAME = "name";
    public static final String COMPANY_IMGURL = "img_url";
    public static final String COMPANY_EMAIL = "email";

    /* employment type*/

    public static final String EMPLOYMENT_TYPE_NAME = "name";

    /* job application */
    public static final String JOB_APPLICATION_TABLE = "job_application";
    public static final String JOB_APPLICATION_JOB_OFFER_ID = "job_offer_id";
    public static final String JOB_APPLICATION_JOB_OFFER_ID_FK = "job_application_job_offer_id_fk";
    public static final String JOB_APPLICATION_CV_FILE_PATH = "cv_file_path";
    public static final String JOB_APPLICATION_EMAIL_TO_SEND_TO = "email_to_send_to";
    public static final String JOB_APPLICATION_ACCOUNT_ID = "job_application_account_id";
    public static final String JOB_APPLICATION_ACCOUNT_ID_FK = "job_application_account_id_fk";

    /* job offer hash */
    public static final String HASH_TABLE = "job_offer_hash";
    public static final String HASH_CONTENT = "content";


}
