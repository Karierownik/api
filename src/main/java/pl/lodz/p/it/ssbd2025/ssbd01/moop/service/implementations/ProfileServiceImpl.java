package pl.lodz.p.it.ssbd2025.ssbd01.moop.service.implementations;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Profile;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.moop.ProfileAlreadyExistsException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.moop.ProfileAccountNotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.moop.ProfileLocationNotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.moop.ProfileNotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.moop.ProfileTechnologyNotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.dao.MOOPAccountRepository;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.dao.MOOPLocationRepository;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.dao.ProfileRepository;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.dao.TechnologyRepository;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.service.api.ProfileService;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.interceptors.OptimisticLockHandling;

import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@OptimisticLockHandling
@Transactional(propagation = Propagation.REQUIRES_NEW, transactionManager = "moopTransactionManager")
public class ProfileServiceImpl implements ProfileService {
    private final MOOPLocationRepository moopLocationRepository;
    private final TechnologyRepository technologyRepository;
    private final ProfileRepository profileRepository;
    private final MOOPAccountRepository moopAccountRepository;


    @Override
    public Profile createProfile(String login, Profile profile, Set<UUID> locationsIds, Set<UUID> technologiesIds) {
        Account account = moopAccountRepository.findByLogin(login).orElseThrow(ProfileAccountNotFoundException::new);
        if (profileRepository.findProfileByAccountLogin(login).isPresent()) {
            throw new ProfileAlreadyExistsException();
        }
        profile.setAccount(account);
        for (UUID locationId : locationsIds) {
            profile.getPreferredLocations().add(
                    moopLocationRepository.findById(locationId).orElseThrow(ProfileLocationNotFoundException::new)
            );
        }
        for (UUID technologyId : technologiesIds) {
            profile.getTechnologies().add(
                    technologyRepository.findById(technologyId).orElseThrow(ProfileTechnologyNotFoundException::new)
            );
        }
        return profileRepository.saveAndFlush(profile);
    }

    @Override
    public Profile findById(UUID id) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public Profile findByAccountLogin(String login) {
        return profileRepository.findProfileByAccountLogin(login).orElseThrow(ProfileNotFoundException::new);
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
