package pl.lodz.p.it.ssbd2025.ssbd01.entities.mok;


import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.AbstractEntity;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.DatabaseConsts;

import java.time.LocalDateTime;
import java.util.Set;


@Entity
@Table(name = DatabaseConsts.ACCOUNT_TABLE)
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
public class Account extends AbstractEntity {

    @Column(name = DatabaseConsts.ACCOUNT_LOGIN, unique = true, nullable = false)
    private String login;

    @Column(name = DatabaseConsts.ACCOUNT_PASSWORD_HASH, nullable = false)
    private String passwordHash;

    @Column(name = DatabaseConsts.ACCOUNT_FIRST_NAME, nullable = false)
    private String firstName;

    @Column(name = DatabaseConsts.ACCOUNT_LAST_NAME, nullable = false)
    private String lastName;

    @Column(name=DatabaseConsts.ACCOUNT_EMAIL, nullable = false)
    private String email;

    @Column(name=DatabaseConsts.ACCOUNT_LANGUAGE, nullable = false)
    private String language;

    @Column(name=DatabaseConsts.ACCOUNT_TWO_FACTOR_ENABLED, nullable = false)
    private boolean twoFactorEnabled;

    @Column(name = DatabaseConsts.ACCOUNT_ACTIVE, nullable = false)
    private boolean active;

    @Column(name = DatabaseConsts.ACCOUNT_VERIFIED,nullable = false)
    private boolean verified;

    @Column(name=DatabaseConsts.ACCOUNT_IS_PASSWORD_CHANGE_REQUIRED, nullable = false)
    private boolean isPasswordChangeRequired;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = DatabaseConsts.ACCOUNT_LOCATION_ID,
                nullable = false, referencedColumnName = DatabaseConsts.ID,
                foreignKey = @ForeignKey(name = DatabaseConsts.ACCOUNT_LOCATION_ID_FK)
    )
    private Location location;

    @Column(name = DatabaseConsts.ACCOUNT_BLOCKED_TILL)
    private LocalDateTime blockedTill;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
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
            ),
            uniqueConstraints = @UniqueConstraint(columnNames = {DatabaseConsts.ACCOUNT_ID, DatabaseConsts.ACCOUNT_ROLE_ID})
    )
    private Set<Role> roles;

    @NotNull
    @Column(nullable = false)
    @ElementCollection
    @CollectionTable(
            name = DatabaseConsts.ACCOUNT_PASSWORD_HASHES,
            joinColumns = @JoinColumn(
                    name = DatabaseConsts.ACCOUNT_ID,
                    referencedColumnName = DatabaseConsts.ID,
                    foreignKey = @ForeignKey(name = DatabaseConsts.ACCOUNT_PASSWORD_HASHES_FK)
            )
    )
    private Set<String> oldPasswordHashes;

}
