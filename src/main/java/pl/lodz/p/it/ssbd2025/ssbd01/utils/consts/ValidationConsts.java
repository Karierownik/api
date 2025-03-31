package pl.lodz.p.it.ssbd2025.ssbd01.utils.consts;

public class ValidationConsts {

    private ValidationConsts() {
        throw new IllegalStateException("Utility class");
    }

    /* domain*/

    public static final int DOMAIN_NAME_MIN_LENGTH = 2;
    public static final int DOMAIN_NAME_MAX_LENGTH = 50;

    public static final int DOMAIN_DESCRIPTION_MAX_LENGTH = 128;

    public static final String DOMAIN_NAME_TOO_SHORT = "validation.domain.name.too.short";
    public static final String DOMAIN_NAME_TOO_LONG = "validation.domain.name.too.long";

    /* specialisation */

    public static final int SPECIALISATION_NAME_MIN_LENGTH = 2;
    public static final int SPECIALISATION_NAME_MAX_LENGTH = 50;

    public static final int SPECIALISATION_DESCRIPTION_MAX_LENGTH = 128;

    /* technology */

    public static final int TECHNOLOGY_NAME_MIN_LENGTH = 2;
    public static final int TECHNOLOGY_NAME_MAX_LENGTH = 50;

    public static final int TECHNOLOGY_DESCRIPTION_MAX_LENGTH = 128;

    /* employment type*/

    public static final int EMPLOYMENT_TYPE_NAME_MIN_LENGTH = 2;
    public static final int EMPLOYMENT_TYPE_NAME_MAX_LENGTH = 20;


    /* work mode */
    public static final int WORK_MODE_NAME_MIN_LENGTH = 2;
    public static final int WORK_MODE_NAME_MAX_LENGTH = 20;

    /* job offer */

    public static final int JOB_OFFER_TITLE_MIN_LENGTH = 2;
    public static final int JOB_OFFER_TITLE_MAX_LENGTH = 50;
    public static final int JOB_OFFER_COMPANY_NAME_MIN_LENGTH = 2;
    public static final int JOB_OFFER_COMPANY_NAME_MAX_LENGTH = 50;

    public static final int JOB_OFFER_LOCATION_MIN_LENGTH = 2;
    public static final int JOB_OFFER_LOCATION_MAX_LENGTH = 20;

    public static final int JOB_OFFER_EXPERTISE_AREA_MIN_LENGTH = 2;
    public static final int JOB_OFFER_EXPERTISE_AREA_MAX_LENGTH = 20;

}
