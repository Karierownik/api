package pl.lodz.p.it.ssbd2025.ssbd01.utils.consts;

public class ValidationConsts {




    private ValidationConsts() {
        throw new IllegalStateException("Utility class");
    }


    /* account */

    public static final int ACCOUNT_LOGIN_MIN_LENGTH = 2;
    public static final int ACCOUNT_LOGIN_MAX_LENGTH = 50;
    public static final String ACCOUNT_LOGIN_TOO_SHORT = "account.login.too.short";
    public static final String ACCOUNT_LOGIN_TOO_LONG = "account.login.too.long";
    public static final String ACCOUNT_LOGIN_BLANK = "account.login.blank";

    public static final int ACCOUNT_PASSWORD_MIN_LENGTH = 8;
    public static final int ACCOUNT_PASSWORD_MAX_LENGTH = 50;
    public static final String ACCOUNT_PASSWORD_BLANK = "account.password.blank";
    public static final String ACCOUNT_PASSWORD_HASH_BLANK = "account.password.hash.blank";
    public static final String ACCOUNT_PASSWORD_TOO_SHORT = "account.password.too.short";
    public static final String ACCOUNT_PASSWORD_TOO_LONG = "account.password.too.long";
    public static final int ACCOUNT_FIRST_NAME_MIN_LENGTH = 2;
    public static final int ACCOUNT_FIRST_NAME_MAX_LENGTH = 50;
    public static final String ACCOUNT_FIRST_NAME_BLANK = "account.first.name.blank";
    public static final String ACCOUNT_FIRST_NAME_TOO_SHORT = "account.first.name.too.short";
    public static final String ACCOUNT_FIRST_NAME_TOO_LONG = "account.first.name.too.long";

    public static final int ACCOUNT_LAST_NAME_MIN_LENGTH = 2;
    public static final int ACCOUNT_LAST_NAME_MAX_LENGTH = 50;
    public static final String ACCOUNT_LAST_NAME_BLANK = "account.last.name.blank";
    public static final String ACCOUNT_LAST_NAME_TOO_SHORT = "account.last.name.too.short";
    public static final String ACCOUNT_LAST_NAME_TOO_LONG = "account.last.name.too.long";

    public static final String ACCOUNT_EMAIL_BLANK = "account.email.blank";
    public static final String ACCOUNT_EMAIL_INVALID_FORMAT = "account.email.invalid.format";

    public static final String ACCOUNT_BLOCKED_TILL_FUTURE = "account.blocked.till.must.be.future";
    public static final String ACCOUNT_LAST_BLOCKED_PAST_OR_PRESENT = "account.last.blocked.must.be.past.or.present";

    public static final int ACCOUNT_MIN_SIZE_ROLES = 1;
    public static final int ACCOUNT_MAX_SIZE_ROLES = 3;
    public static final String ACCOUNT_ROLES_SIZE = "account.roles.size.must.be.between." + ACCOUNT_MIN_SIZE_ROLES + " and " + ACCOUNT_MAX_SIZE_ROLES;

    public static final int EMAIL_MAX_LENGTH = 50;
    public static final int ACCOUNT_LANGUAGE_MAX_LENGTH = 25;

    public static final int PASSWORD_HASH_MAX_LENGTH = 255;
    public static final String ACCOUNT_OLD_PASSWORD_HASHES_NULL = "account.old.password.hashes.null";

    public static final String ACCOUNT_TOKEN_BLANK = "account.token.blank";


    public static final String TOKEN_TOKEN_TYPE_NULL = "token.token.type.null";
    public static final String TOKEN_EXPIRES_AT_NULL = "token.expires.at.null";
    public static final String TOKEN_ACCOUNT_NULL = "token.account.null";
    public static final String TOKEN_CONTENT_TOO_LONG = "token.content.too.long";

    public static final int TWO_FACTOR_CODE_MIN_LENGTH = 8;
    public static final int TWO_FACTOR_CODE_MAX_LENGTH = 8;
    public static final String TWO_FACTOR_CODE_BLANK = "two.factor.code.blank";
    public static final String TWO_FACTOR_CODE_TOO_SHORT = "two.factor.code.too.short";
    public static final String TWO_FACTOR_CODE_TOO_LONG = "two.factor.code.too.long";

    public static final int ACCOUNT_LANGUAGE_LENGTH_INT = 2;
    public static final String ACCOUNT_LANGUAGE_BLANK = "account.language.blank";
    public static final String ACCOUNT_LANGUAGE_LENGTH = "account.language.length";

    public static final String ACCOUNT_LOCATION_INVALID_FORMAT = "account.location.invalid.format";
    public static final String LOCATION_NAME_BLANK = "location.name.blank";

    public static final String[] LANGUAGE_NAME_ARRAY = {"pl", "en"};
    public static final String ACCOUNT_INVALID_LANGUAGE = "account.invalid.language";
    /* domain*/

    public static final int DOMAIN_NAME_MIN_LENGTH = 2;
    public static final int DOMAIN_NAME_MAX_LENGTH = 50;
    public static final String DOMAIN_NAME_BLANK = "domain.name.blank";
    public static final String DOMAIN_DESCRIPTION_BLANK = "domain.description.blank";
    public static final String DOMAIN_NAME_INVALID_FORMAT = "domain.name.invalid.format";
    public static final String DOMAIN_DESCRIPTION_TOO_LONG = "domain.description.too.long";

    public static final int DOMAIN_DESCRIPTION_MAX_LENGTH = 128;

    public static final String DOMAIN_NAME_TOO_SHORT = "domain.name.too.short";
    public static final String DOMAIN_NAME_TOO_LONG = "domain.name.too.long";


    /* company */
    public static final int COMPANY_NAME_MIN_LENGTH = 2;
    public static final int COMPANY_NAME_MAX_LENGTH = 80;
    public static final int COMPANY_IMGURL_MAX_LENGTH = 128;
    public static final String COMPANY_EMAIL_BLANK = "company.email.blank";
    public static final String COMPANY_EMAIL_INVALID_FORMAT = "company.email.invalid.format";
    public static final String COMPANY_NAME_BLANK = "company.name.blank";
    public static final String COMPANY_NAME_TOO_SHORT = "company.name.too.short";
    public static final String COMPANY_NAME_TOO_LONG = "company.name.too.long";

    /* specialisation */


    public static final int SPECIALISATION_NAME_MIN_LENGTH = 3;
    public static final int SPECIALISATION_NAME_MAX_LENGTH = 50;
    public static final int SPECIALISATION_DESCRIPTION_MIN_LENGTH = 10;
    public static final int SPECIALISATION_DESCRIPTION_MAX_LENGTH = 400;
    public static final String SPECIALISATION_ID_NULL = "specialisation.id.null";
    public static final String SPECIALISATION_NAME_BLANK = "specialisation.name.blank";
    public static final String SPECIALISATION_NAME_TOO_SHORT = "specialisation.name.too.short";
    public static final String SPECIALISATION_NAME_TOO_LONG = "specialisation.name.too.long";
    public static final String SPECIALISATION_NAME_INVALID_FORMAT = "specialisation.name.invalid.format";
    public static final String SPECIALISATION_DESCRIPTION_BLANK = "specialisation.description.blank";
    public static final String SPECIALISATION_DESCRIPTION_TOO_SHORT = "specialisation.description.too.short";
    public static final String SPECIALISATION_DESCRIPTION_TOO_LONG = "specialisation.description.too.long";
    public static final String SPECIALISATION_DOMAIN_ID_NULL = "specialisation.domain.id.null";



    /* Attribute */
    public static final int ATTRIBUTE_NAME_MIN_LENGTH = 2;
    public static final int ATTRIBUTE_NAME_MAX_LENGTH = 50;
    public static final int ATTRIBUTE_VALUE_MIN_LENGTH = 1;
    public static final int ATTRIBUTE_VALUE_MAX_LENGTH = 50;

    public static final String ATTRIBUTE_NAME_BLANK = "attribute.name.blank";
    public static final String ATTRIBUTE_VALUE_BLANK = "attribute.value.blank";
    public static final String ATTRIBUTE_NAME_TOO_SHORT = "attribute.name.too.short";
    public static final String ATTRIBUTE_VALUE_TOO_SHORT = "attribute.value.too.short";
    public static final String ATTRIBUTE_NAME_TOO_LONG = "attribute.name.too.long";
    public static final String ATTRIBUTE_VALUE_TOO_LONG = "attribute.value.too.long";
    public static final String ATTRIBUTE_VALUE_NULL = "attribute.value.null";
    public static final String ACCOUNT_ATTRIBUTE_ID_ACCOUNT_ID_NULL = "account.attribute.id.account.id.null";
    public static final String ACCOUNT_ATTRIBUTE_ID_ATTRIBUTE_ID_NULL = "account.attribute.id.attribute.id.null";



    /* technology */

    public static final int TECHNOLOGY_NAME_MIN_LENGTH = 1;
    public static final int TECHNOLOGY_DESCRIPTION_MIN_LENGTH = 10;
    public static final int TECHNOLOGY_NAME_MAX_LENGTH = 50;
    public static final int TECHNOLOGY_DESCRIPTION_MAX_LENGTH = 400;
    public static final int TECHNOLOGY_IMAGE_URL_MAX_LENGTH = 300;
    public static final String TECHNOLOGY_NAME_BLANK = "technology.name.blank";
    public static final String TECHNOLOGY_DESCRIPTION_BLANK = "technology.description.blank";
    public static final String TECHNOLOGY_NAME_TOO_SHORT = "technology.name.too.short";
    public static final String TECHNOLOGY_DESCRIPTION_TOO_SHORT = "technology.description.too.short";
    public static final String TECHNOLOGY_NAME_TOO_LONG = "technology.name.too.long";
    public static final String TECHNOLOGY_DESCRIPTION_TOO_LONG = "technology.description.too.long";


    /* employment type*/

    public static final int EMPLOYMENT_TYPE_NAME_MIN_LENGTH = 2;
    public static final int EMPLOYMENT_TYPE_NAME_MAX_LENGTH = 20;


    /* work mode */
    public static final int WORK_MODE_NAME_MIN_LENGTH = 2;
    public static final int WORK_MODE_NAME_MAX_LENGTH = 20;

    /* profile */
    public static final String PROFILE_ID_IS_NULL = "profile.id.is.null";
    public static final String PROFILE_VERSION_IS_NULL = "profile.version.is.null";
    public static final String PROFILE_TECHNOLOGIES_IS_NULL = "profile.technologies.is.null";
    public static final String PROFILE_LOCATIONS_IS_NULL = "profile.locations.is.null";
    public static final String PROFILE_EMPLOYMENT_TYPE_IS_NULL = "profile.employment.type.is.null";
    public static final String PROFILE_PREFERRED_WORK_MODE_IS_NULL = "profile.preferred.work.mode.is.null";

    public static final String PROFILE_ACCOUNT_NULL = "profile.account.null";
    public static final String PROFILE_PREFERRED_WORK_MODE_NULL = "profile.preferred.work.mode.null";
    public static final String PROFILE_EMPLOYMENT_TYPE_NULL = "profile.employment.type.null";

    /* job offer */
    public static final String JOB_OFFER_TITLE_BLANK = "job.offer.title.blank";
    public static final String JOB_OFFER_CONTENT_BLANK = "job.offer.content.blank";
    public static final int JOB_OFFER_TITLE_MIN_LENGTH = 2;
    public static final String JOB_OFFER_TITLE_TOO_SHORT = "job.offer.title.too.short";
    public static final int JOB_OFFER_TITLE_MAX_LENGTH = 400;
    public static final String JOB_OFFER_TITLE_TOO_LONG = "job.offer.title.too.long";
    public static final int JOB_OFFER_CONTENT_MIN_LENGTH = 20;
    public static final String JOB_OFFER_CONTENT_TOO_SHORT = "job.offer.content.too.short";
    public static final int JOB_OFFER_CONTENT_MAX_LENGTH = 20480;
    public static final String JOB_OFFER_CONTENT_TOO_LONG = "job.offer.content.too.long";
    public static final String JOB_OFFER_COMPANY_NULL = "job.offer.company.null";
    public static final int LOCATION_MAX_LENGTH = 70;
    public static final String JOB_OFFER_ORIGIN_URL_INVALID = "job.offer.origin.url.invalid";
    public static final int JOB_OFFER_EXPERTISE_AREA_MAX_LENGTH = 50;
    public static final String JOB_OFFER_EXPERTISE_AREA_TOO_LONG = "job.offer.expertise.area.too.long";
    public static final String JOB_OFFER_SPECIALISATION_NULL = "job.offer.specialisation.null";
    public static final String JOB_OFFER_TECHNOLOGIES_NULL = "job.offer.technologies.null";
    public static final String JOB_OFFER_TECHNOLOGIES_EMPTY = "job.offer.technologies.empty";
    public static final int JOB_OFFER_STATE_MAX_LENGTH = 20;
    public static final String JOB_OFFER_EXPIRATION_DATE_PAST = "job.offer.expiration.date.past";
    public static final String JOB_OFFER_JOB_OFFER_HASH_NULL = "job.offer.job.offer.hash.null";
    public static final String JOB_OFFER_STATE_NULL = "job.offer.state.null";
    public static final String JOB_OFFER_EMPLOYMENT_TYPE_NULL = "job.offer.employment.type.null";
    public static final String JOB_OFFER_WORK_MODE_NULL = "job.offer.work.mode.null";

    /* job offer hash*/
    public static final String JOB_OFFER_HASH_CONTENT_BLANK = "job.offer.hash.content.blank";

    /* job offer application */
    public static final String JOB_OFFER_APPLICATION_CV_FILE_BLANK = "job.offer.application.cv.file.blank";

    /* login attempt */

    public static final int LOGIN_ATTEMPT_IP_ADDRESS_MIN_LENGTH = 7;
    public static final int LOGIN_ATTEMPT_IP_ADDRESS_MAX_LENGTH = 15;


    /* role */

    public static final int ROLE_ROLE_NAME_MAX_LENGTH = 25;
    public static final String ROLE_NAMES_IS_EMPTY = "role.names.is.empty";
    public static final String ROLE_NAMES_IS_NULL = "role.names.is.null";

    /* token */

    public static final int TOKEN_CONTENT_MAX_LENGTH = 128;
    public static final int TOKEN_TOKEN_TYPE_MAX_LENGTH = 20;

    /* one time code */
    public static final int ONE_TIME_CODE_MIN_LENGTH = 10;
    public static final int ONE_TIME_CODE_MAX_LENGTH = 10;
    public static final String ONE_TIME_CODE_BLANK = "one.time.code.blank";
    public static final String ONE_TIME_CODE_TOO_SHORT = "one.time.code.too.short";
    public static final String ONE_TIME_CODE_TOO_LONG = "one.time.code.too.long";

    /* job application */
    public static final String JOB_APPLICATION_PROFILE_NOT_NULL = "job.application.profile.not.null";
    public static final String JOB_APPLICATION_JOB_OFFER_NOT_NULL = "job.application.job.offer.not.null";
    public static final String JOB_APPLICATION_CV_FILE_PATH_NOT_BLANK = "job.application.cv.file.path.not.blank";

}
