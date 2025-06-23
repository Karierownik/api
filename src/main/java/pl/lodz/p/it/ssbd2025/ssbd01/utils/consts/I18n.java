package pl.lodz.p.it.ssbd2025.ssbd01.utils.consts;

public class I18n {



    private I18n() {
    }

    /* auth exceptions*/
    public static final String AUTH_TOKEN_EXPIRED_EXCEPTION = "auth.token.expired.exception";
    public static final String REFRESH_TOKEN_NOT_FOUND = "refresh.token.not.found";
    public static final String ACCESS_DENIED_EXCEPTION = "access.denied.exception";
    public static final String LOGIN_TOKEN_NOT_FOUND_EXCEPTION = "login.token.not.found.exception";
    public static final String TWO_FACTOR_ENABLED = "two.factor.enabled";
    public static final String PASSWORD_CHANGE_REQUIRED = "password.change.required";
    public static final String LOGIN_SUCCESS = "login.success";


    /* general exceptions */
    public static final String INVALID_BASE64UUID_STRING_EXCEPTION = "invalid.base64uuid.string.exception";
    public static final String PRECONDITION_FAILED_EXCEPTION = "exception.precondition.failed";
    public static final String OPTIMISTIC_LOCK_EXCEPTION = "optimistic.lock.exception";
    public static final String RSQL_INVALID_REQUEST_EXCEPTION = "rsql.invalid.request.exception";
    public static final String RSQL_PARSE_EXCEPTION = "rsql.parse.exception";
    public static final String RSQL_INVALID_PROPERTY_SPECIFIED_FOR_CONDITION_EXCEPTION = "rsql.invalid.property.specified.for.condition.exception";
    public static final String ARGUMENT_TYPE_MISMATCH_EXCEPTION = "argument.type.mismatch.exception";

    /* mok exceptions*/
    public static final String INVALID_LOGIN_OR_PASSWORD = "invalid.login.or.password";
    public static final String INVALID_PASSWORD = "invalid.password";
    public static final String ACCOUNT_BLOCKED_EXCEPTION = "account.blocked.exception";
    public static final String ACCOUNT_NOT_FOUND_EXCEPTION = "account.not.found.exception";
    public static final String ACCOUNT_INACTIVE_EXCEPTION = "account.inactive.exception";
    public static final String ACCOUNT_NOT_VERIFIED_EXCEPTION = "account.not.verified.exception";
    public static final String ROLE_NOT_FOUND_EXCEPTION = "role.not.found.exception";
    public static final String EMAIL_ALREADY_EXISTS_EXCEPTION = "email.already.exist.exception";
    public static final String LOGIN_ALREADY_EXISTS_EXCEPTION = "login.already.exist.exception";
    public static final String PASSWORD_HAVE_BEEN_USED_BEFORE_EXCEPTION = "password.have.been.used.before.exception";
    public static final String TOKEN_ALREADY_USED_EXCEPTION = "token.already.used.exception";
    public static final String TOKEN_EXPIRED_EXCEPTION = "token.expired.exception";
    public static final String TOKEN_WRONG_TYPE_EXCEPTION = "token.wrong.type.exception";
    public static final String TOKEN_INVALID_EXCEPTION = "token.invalid.exception";
    public static final String TOKEN_NOT_FOUND_EXCEPTION = "token.not.found.exception";
    public static final String ROLE_ALREADY_ASSIGNED_EXCEPTION = "role.already.assigned.exception";
    public static final String ACCOUNT_ROLE_NOT_FOUND_EXCEPTION = "account.role.not.found.exception";
    public static final String ATTRIBUTE_NOT_FOUND_EXCEPTION = "attribute.not.found.exception";
    public static final String LAST_ROLE_REMOVAL_EXCEPTION = "last.role.removal.exception";
    public static final String ACCOUNT_TEMPORARILY_LOCKED_EXCEPTION = "account.temporarily.locked.exception";
    public static final String INVALID_2FA_CODE = "invalid.2fa.code";
    public static final String INVALID_ONE_TIME_PASSWORD = "invalid.one.time.password";
    public static final String UNAUTHORIZED = "unauthorized";
    public static final String ACCOUNT_BLOCKED_DUE_TO_INACTIVITY_CHECK_EMAIL_TO_ACTIVATE = "account.blocked.due.to.inactivity.check.email.to.activate";

    public static final String LOGIN_ATTEMPT_ACCOUNT_NULL = "login.attempt.account.null";
    public static final String LOGIN_ATTEMPT_IP_ADDRESS_EMPTY = "login.attempt.ip.address.empty";
    public static final String LOGIN_ATTEMPT_IP_ADDRESS_TOO_LONG = "login.attempt.ip.address.invalid.length";
    public static final String LOGIN_ATTEMPT_DATE_NULL = "login.attempt.date.null";
    public static final String LOGIN_ATTEMPT_IP_ADDRESS_TOO_SHORT = "login.attempt.ip.address.too.short" ;


    /* moop exceptions*/
    public static final String PROFILE_ACCOUNT_NOT_FOUND_EXCEPTION = "profile.account.not.found.exception";
    public static final String PROFILE_NOT_FOUND_EXCEPTION = "profile.not.found.exception";
    public static final String PROFILE_ALREADY_EXIST_EXCEPTION = "profile.already.exist.exception";
    public static final String PROFILE_TECHNOLOGY_ALREADY_EXISTS_EXCEPTION = "profile.technology.already.exists.exception";
    public static final String PROFILE_LOCATION_ALREADY_EXIST_EXCEPTION = "profile.location.already.exist.exception";
    public static final String JOB_OFFER_NOT_FOUND_EXCEPTION = "job.offer.not.found.exception";
    public static final String JOB_OFFER_HAVE_ALREADY_BEEN_PUBLISHED_EXCEPTION = "job.offer.have.already.been.published";
    public static final String JOB_OFFER_PENDING_STATE_EXCEPTION = "job.offer.pending.state.exception";
    public static final String JOB_OFFER_PUBLISHED_STATE_EXCEPTION = "job.offer.published.state.exception";
    public static final String JOB_OFFER_ARCHIVED_STATE_EXCEPTION = "job.offer.archived.state.exception";
    public static final String NO_TECHNOLOGY_IN_JOB_OFFER_EXCEPTION = "job.offer.no.technology.exception";
    public static final String TECHNOLOGY_NAME_ALREADY_EXISTS_EXCEPTION = "technology.name.already.exists.exception";
    public static final String TECHNOLOGY_NAME_EMPTY_EXCEPTION = "technology.name.empty.exception";
    public static final String TECHNOLOGY_NOT_FOUND_EXCEPTION = "technology.not.found.exception";

    public static final String BAD_FILETYPE = "bad.filetype.exception";
    public static final String NO_FILE_SELECTED_EXCEPTION = "no.file.selected.exception";
    public static final String IMAGE_UPLOAD_EXCEPTION = "image.upload.exception";
    public static final String IMAGE_DELETE_EXCEPTION = "image.delete.exception";

    public static final String APPLICATION_LIMIT_EXCEEDED_EXCEPTION = "application.limit.exceeded.exception";
    public static final String JOB_APPLICATION_ALREADY_EXISTS_EXCEPTION = "job.application.already.exists.exception";


    /* moop domain */
    public static final String DOMAIN_NOT_FOUND_EXCEPTION = "domain.not.found.exception";

    public static final String COMPANY_ALREADY_EXISTS_EXCEPTION = "company.already.exists.exception";

    /* moop specialisation */
    public static final String SPECIALISATION_ALREADY_EXISTS_EXCEPTION = "specialisation.already.exists.exception";
    public static final String SPECIALISATION_NOT_FOUND_EXCEPTION = "specialisation.not.found.exception";

    /* moop location */
    public static final String LOCATION_NOT_FOUND_EXCEPTION = "location.not.found.exception";

    /* moop job offer*/
    public static final String JOB_OFFER_WITH_SPECIALISATION_EXISTS_EXCEPTION = "job.offer.with.specialisation.exists.exception";
    public static final String JOB_OFFER_WITH_TECHNOLOGY_EXISTS_EXCEPTION = "job.offer.with.technology.exists.exception";
    public static final String DUPLICATED_JOB_OFFER_EXCEPTION = "duplicated.job.offer.exception";

    /* moop company */
    public static final String COMPANY_NOT_FOUND_EXCEPTION = "company.not.found.exception";

    /* moop job application */
    public static final String JOB_APPLICATION_NOT_FOUND_EXCEPTION = "job.application.not.found.exception";

}
