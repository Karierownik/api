package pl.lodz.p.it.ssbd2025.ssbd01.moop.dao;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Domain;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.TechnologyTreeProjection;

import java.util.List;
import java.util.UUID;

@Transactional(propagation = Propagation.MANDATORY, readOnly = true, transactionManager = "moopTransactionManager")
public interface TechnologyTreeRepository extends Repository<Domain, UUID> {

    @Query("""
             SELECT d.id as domainId, d.name as domainName, d.description as domainDescription,
             s.id as specializationId, s.name as specializationName,
             s.description as specializationDescription,
             t.id as technologyId, t.name as technologyName,
             t.jobOfferCount as technologyJobOfferCount,
             t.description as technologyDescription,t.imageUrl as technologyImageUrl
             FROM Domain d
             LEFT JOIN Specialisation s ON s.domain.id = d.id
             LEFT JOIN JobOffer jo ON jo.specialisation.id = s.id
             LEFT JOIN jo.technologies t
             WHERE jo.state='PUBLISHED'
            """)
    List<TechnologyTreeProjection> findDomainHierarchy();

}
