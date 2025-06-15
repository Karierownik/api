package pl.lodz.p.it.ssbd2025.ssbd01.entities.mok;


import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.AbstractEntity;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.DatabaseConsts;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.DatabaseIndexConsts;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ValidationConsts;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.validators.Language;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;


@Entity
@Table(name = DatabaseConsts.ACCOUNT_TABLE,
        indexes = {
                @Index(name = DatabaseIndexConsts.ACCOUNT_LOCATION_ID_INDEX, columnList = DatabaseConsts.ACCOUNT_LOCATION_ID),
                @Index(name = DatabaseIndexConsts.ACCOUNT_CREATED_BY_INDEX, columnList = DatabaseConsts.ABSTRACT_ENTITY_CREATED_BY),
                @Index(name = DatabaseIndexConsts.ACCOUNT_MODIFIED_BY_INDEX, columnList = DatabaseConsts.ABSTRACT_ENTITY_MODIFIED_BY)
        })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Account extends AbstractEntity {

    @NotBlank(message = ValidationConsts.ACCOUNT_LOGIN_BLANK)
    @Size(min = ValidationConsts.ACCOUNT_LOGIN_MIN_LENGTH, message = ValidationConsts.ACCOUNT_LOGIN_TOO_SHORT)
    @Size(max = ValidationConsts.ACCOUNT_LOGIN_MAX_LENGTH, message = ValidationConsts.ACCOUNT_LOGIN_TOO_LONG)
    @Column(name = DatabaseConsts.ACCOUNT_LOGIN, unique = true, nullable = false, length = ValidationConsts.ACCOUNT_LOGIN_MAX_LENGTH, updatable = false)
    private String login;

    @NotBlank(message = ValidationConsts.ACCOUNT_PASSWORD_HASH_BLANK)
    @Column(name = DatabaseConsts.ACCOUNT_PASSWORD_HASH, nullable = false)
    private String passwordHash;

    @NotBlank(message = ValidationConsts.ACCOUNT_FIRST_NAME_BLANK)
    @Size(min = ValidationConsts.ACCOUNT_FIRST_NAME_MIN_LENGTH, message = ValidationConsts.ACCOUNT_FIRST_NAME_TOO_SHORT)
    @Size(max = ValidationConsts.ACCOUNT_FIRST_NAME_MAX_LENGTH, message = ValidationConsts.ACCOUNT_FIRST_NAME_TOO_LONG)
    @Column(name = DatabaseConsts.ACCOUNT_FIRST_NAME, nullable = false, length = ValidationConsts.ACCOUNT_FIRST_NAME_MAX_LENGTH)
    private String firstName;

    @NotBlank(message = ValidationConsts.ACCOUNT_LAST_NAME_BLANK)
    @Size(min = ValidationConsts.ACCOUNT_LAST_NAME_MIN_LENGTH, message = ValidationConsts.ACCOUNT_LAST_NAME_TOO_SHORT)
    @Size(max = ValidationConsts.ACCOUNT_LAST_NAME_MAX_LENGTH, message = ValidationConsts.ACCOUNT_LAST_NAME_TOO_LONG)
    @Column(name = DatabaseConsts.ACCOUNT_LAST_NAME, nullable = false, length = ValidationConsts.ACCOUNT_LAST_NAME_MAX_LENGTH)
    private String lastName;

    @NotBlank(message = ValidationConsts.ACCOUNT_EMAIL_BLANK)
    @Email(message = ValidationConsts.ACCOUNT_EMAIL_INVALID_FORMAT)
    @Column(name = DatabaseConsts.ACCOUNT_EMAIL, unique = true, nullable = false, length = ValidationConsts.EMAIL_MAX_LENGTH)
    private String email;

    @NotBlank(message = ValidationConsts.ACCOUNT_LANGUAGE_BLANK)
    @Size(min = ValidationConsts.ACCOUNT_LANGUAGE_LENGTH_INT, max = ValidationConsts.ACCOUNT_LANGUAGE_LENGTH_INT)
    @Column(name = DatabaseConsts.ACCOUNT_LANGUAGE, nullable = false, length = ValidationConsts.ACCOUNT_LANGUAGE_LENGTH_INT)
    @Language(message = ValidationConsts.ACCOUNT_INVALID_LANGUAGE)
    private String language;

    @Column(name = DatabaseConsts.ACCOUNT_TWO_FACTOR_ENABLED, nullable = false, columnDefinition = "boolean default false")
    private boolean twoFactorEnabled = false;

    @Column(name = DatabaseConsts.ACCOUNT_ACTIVE, nullable = false, columnDefinition = "boolean default true")
    private boolean active = true;

    @Column(name = DatabaseConsts.ACCOUNT_VERIFIED, nullable = false, columnDefinition = "boolean default false")
    private boolean verified = false;

    @Column(name = DatabaseConsts.ACCOUNT_IS_PASSWORD_CHANGE_REQUIRED, nullable = false, columnDefinition = "boolean default false")
    private boolean isPasswordChangeRequired = false;

    @Column(name = DatabaseConsts.ACCOUNT_BLOCKED_FOR_INACTIVITY, nullable = false, columnDefinition = "boolean default false")
    private boolean blockedForInactivity = false;

    @Valid
    @ManyToOne(fetch = FetchType.LAZY, cascade = CascadeType.PERSIST)
    @JoinColumn(name = DatabaseConsts.ACCOUNT_LOCATION_ID,
            referencedColumnName = DatabaseConsts.ID,
            foreignKey = @ForeignKey(name = DatabaseConsts.ACCOUNT_LOCATION_ID_FK)
    )
    private Location location;

    @Future(message = ValidationConsts.ACCOUNT_BLOCKED_TILL_FUTURE)
    @Column(name = DatabaseConsts.ACCOUNT_BLOCKED_TILL)
    private LocalDateTime blockedTill;

    @PastOrPresent(message = ValidationConsts.ACCOUNT_LAST_BLOCKED_PAST_OR_PRESENT)
    @Column(name = DatabaseConsts.ACCOUNT_LAST_BLOCKED)
    private LocalDateTime lastBlocked;

    @NotEmpty(message = ValidationConsts.ROLE_NAMES_IS_EMPTY)
    @Size(min = ValidationConsts.ACCOUNT_MIN_SIZE_ROLES, max = ValidationConsts.ACCOUNT_MAX_SIZE_ROLES, message = ValidationConsts.ACCOUNT_ROLES_SIZE)
    @Valid
    @ManyToMany(fetch = FetchType.EAGER, cascade = CascadeType.PERSIST)
    @JoinTable(
            indexes = {
                    @Index(name = DatabaseIndexConsts.ACCOUNT_ROLE_ACCOUNT_ID_INDEX, columnList = DatabaseConsts.ACCOUNT_ID),
                    @Index(name = DatabaseIndexConsts.ACCOUNT_ROLE_ROLE_ID_INDEX, columnList = DatabaseConsts.ACCOUNT_ROLE_ID)
            },
            name = DatabaseConsts.ACCOUNT_ROLE_TABLE,
            inverseJoinColumns = @JoinColumn(
                    name = DatabaseConsts.ACCOUNT_ROLE_ID,
                    referencedColumnName = DatabaseConsts.ID,
                    foreignKey = @ForeignKey(name = DatabaseConsts.ACCOUNT_ROLE_ID_FK)
            ),
            joinColumns = @JoinColumn(
                    name = DatabaseConsts.ACCOUNT_ID,
                    referencedColumnName = DatabaseConsts.ID,
                    foreignKey = @ForeignKey(name = DatabaseConsts.USER_ROLE_ACCOUNT_ID_FK)
            )
    )

    private Set<Role> roles = new HashSet<>();

    @NotNull(message = ValidationConsts.ACCOUNT_OLD_PASSWORD_HASHES_NULL)
    @Column(nullable = false)
    @ElementCollection
    @CollectionTable(
            name = DatabaseConsts.ACCOUNT_PASSWORD_HASHES,
            joinColumns = @JoinColumn(
                    name = DatabaseConsts.ACCOUNT_ID,
                    referencedColumnName = DatabaseConsts.ID,
                    foreignKey = @ForeignKey(name = DatabaseConsts.ACCOUNT_PASSWORD_HASHES_FK)
            ),
            indexes = {
                    @Index(name = DatabaseIndexConsts.ACCOUNT_PASSWORD_HASHES_ACCOUNT_ID_INDEX, columnList = DatabaseConsts.ACCOUNT_ID)
            }
    )
    private Set<String> oldPasswordHashes = new HashSet<>();


    public Account(String login, String passwordHash, String email, String firstName, String lastName, String language) {
        this.login = login;
        this.passwordHash = passwordHash;
        this.email = email;
        this.firstName = firstName;
        this.lastName = lastName;
        this.language = language;
        this.twoFactorEnabled = false;
        this.verified = false;
        this.active = true;
        this.isPasswordChangeRequired = false;
    }
}
