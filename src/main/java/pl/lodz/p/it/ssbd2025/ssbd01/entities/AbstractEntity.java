package pl.lodz.p.it.ssbd2025.ssbd01.entities;


import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.DatabaseConsts;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

@MappedSuperclass
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public abstract class AbstractEntity implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Setter(AccessLevel.NONE)
    @Column(name = DatabaseConsts.ID, updatable = false)
    private UUID id;

    @Version
    @Column(name = DatabaseConsts.ABSTRACT_ENTITY_VERSION, nullable = false)
    private Long version;

    @CreatedBy
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = DatabaseConsts.ABSTRACT_ENTITY_CREATED_BY, referencedColumnName = DatabaseConsts.ID, updatable = false)
    @ToString.Exclude
    private Account createdBy;

    @CreatedDate
    @Column(name = DatabaseConsts.ABSTRACT_ENTITY_CREATED_AT, nullable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = DatabaseConsts.ABSTRACT_ENTITY_MODIFIED_AT)
    private LocalDateTime modifiedAt;

    @LastModifiedBy
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = DatabaseConsts.ABSTRACT_ENTITY_MODIFIED_BY, referencedColumnName = DatabaseConsts.ID)
    @ToString.Exclude
    private Account modifiedBy;

    public boolean equalsVersion(AbstractEntity other) {
        if (this == other) return true;
        if (other == null || getClass() != other.getClass()) return false;
        return Objects.equals(version, other.version);
    }

}
