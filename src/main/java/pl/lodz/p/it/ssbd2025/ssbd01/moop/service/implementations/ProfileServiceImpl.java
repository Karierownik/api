package pl.lodz.p.it.ssbd2025.ssbd01.moop.service.implementations;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Profile;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.service.api.ProfileService;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.interceptors.OptimisticLockHandling;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@OptimisticLockHandling
@Transactional(propagation = Propagation.REQUIRES_NEW, transactionManager = "moopTransactionManager")
public class ProfileServiceImpl implements ProfileService {

    @Override
    public Profile createProfile(String login) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public Profile findById(UUID id) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public Profile findByAccountLogin(String login) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public Profile updateProfile(Profile profile) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public Profile addTechnology(String login, UUID technologyUuid) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public Profile addLocation(String login, UUID locationUuid) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void deleteTechnology(String login, UUID technologyUuid) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void deleteLocation(String login, UUID locationUuid) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
