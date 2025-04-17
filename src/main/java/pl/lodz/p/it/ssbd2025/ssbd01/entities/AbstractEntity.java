package pl.lodz.p.it.ssbd2025.ssbd01.entities;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.DatabaseConsts;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.UUID;

@MappedSuperclass
@Getter
@ToString
@NoArgsConstructor
@AllArgsConstructor
public abstract class AbstractEntity implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = DatabaseConsts.ID, updatable = false)
    private UUID id;

    @Version
    @Column(name = DatabaseConsts.ABSTRACT_ENTITY_VERSION, nullable = false)
    private Long version;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = DatabaseConsts.ABSTRACT_ENTITY_CREATED_BY, referencedColumnName = DatabaseConsts.ID, updatable = false)
    private Account createdBy;

    @Column(name = DatabaseConsts.ABSTRACT_ENTITY_CREATED_AT, nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = DatabaseConsts.ABSTRACT_ENTITY_MODIFIED_AT)
    private LocalDateTime modifiedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = DatabaseConsts.ABSTRACT_ENTITY_MODIFIED_BY, referencedColumnName = DatabaseConsts.ID)
    private Account modifiedBy;
}
