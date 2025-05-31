package pl.lodz.p.it.ssbd2025.ssbd01.moop.dao;

import org.springframework.data.repository.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Profile;

import java.util.Optional;
import java.util.UUID;

@Transactional(propagation = Propagation.MANDATORY, transactionManager = "moopTransactionManager")
public interface ProfileRepository extends Repository<Profile, UUID> {
    Optional<Profile> findProfileByAccountLogin(String login);

    Profile saveAndFlush(Profile profile);

    Optional<Profile> findById(UUID id);

    void deleteAllInBatch();
}
