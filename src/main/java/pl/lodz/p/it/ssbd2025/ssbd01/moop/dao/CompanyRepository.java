package pl.lodz.p.it.ssbd2025.ssbd01.moop.dao;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.company.CompanySignedOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.company.CompanyOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Company;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Transactional(propagation = Propagation.MANDATORY, transactionManager = "moopTransactionManager")
public interface CompanyRepository extends Repository<Company, UUID> {

    Optional<Company> findByNameIgnoreCase(String name);

    @Query(value = """
            SELECT new pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.company.CompanyOutputDTO(c.id, c.name, c.email, c.imageUrl, c.modifiedAt, c.createdAt)
            FROM Company c WHERE c.name ILIKE %:name%""")
    List<CompanyOutputDTO> findByNameContainingIgnoreCase(String name);

    Page<Company> findByNameContainingIgnoreCase(String name, Pageable pageable);

    Optional<Company> findByName(String name);

    Optional<Company> findById(UUID id);

    @Query("""
        SELECT new pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.company.CompanySignedOutputDTO(c.id,  c.version, c.name, c.email, c.imageUrl)
            FROM Company c WHERE c.id = :id""")
    Optional<CompanySignedOutputDTO> findByIdProjection(UUID id);

    <S extends Company> List<S> saveAllAndFlush(Iterable<S> entities);

    void deleteAllInBatch();

    Company saveAndFlush(Company company);

    @Query(value = """
            SELECT new pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.company.CompanyOutputDTO(c.id, c.name, c.email, c.imageUrl, c.modifiedAt, c.createdAt)
            FROM Company c""")
    List<CompanyOutputDTO> findAll();

    Page<Company> findAll(Pageable pageable);

    @Query("SELECT DISTINCT c FROM Company c JOIN JobOffer jo ON jo.company.id=c.id  WHERE jo.company.name ILIKE %:name% AND jo.state='PUBLISHED'")
    Page<Company> findAllWithOffersByNameContainingIgnoreCase(String name, Pageable pageable);

    @Query("SELECT DISTINCT c FROM Company c JOIN JobOffer jo ON jo.company.id=c.id WHERE jo.state='PUBLISHED'")
    Page<Company> findAllWithOffers(Pageable pageable);

    Page<Company> findAll(Specification<Company> specification, Pageable pageable);
}
