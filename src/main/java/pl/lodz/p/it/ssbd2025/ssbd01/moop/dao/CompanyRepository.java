package pl.lodz.p.it.ssbd2025.ssbd01.moop.dao;

import org.springframework.data.repository.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Company;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Transactional(propagation = Propagation.MANDATORY, transactionManager = "moopTransactionManager")
public interface CompanyRepository extends Repository<Company, UUID> {

    Optional<Company> findByNameIgnoreCase(String name);

    List<Company> findByNameContainingIgnoreCase(String name);;

    Optional<Company> findByName(String name);

    Optional<Company> findById(UUID id);

    <S extends Company> List<S> saveAllAndFlush(Iterable<S> entities);

    void deleteAllInBatch();

    Company saveAndFlush(Company company);

    List<Company> findAll();
}
