package pl.lodz.p.it.ssbd2025.ssbd01.moop.service.implementations;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Profile;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.AppOptimisticLockException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.moop.ProfileAlreadyExistsException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.moop.LocationNotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.moop.ProfileAccountNotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.moop.ProfileNotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.moop.TechnologyNotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.dao.MOOPAccountRepository;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.dao.MOOPLocationRepository;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.dao.ProfileRepository;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.dao.TechnologyRepository;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.service.api.ProfileService;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.interceptors.OptimisticLockHandling;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.loggers.MethodCallLogged;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@OptimisticLockHandling
@Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true, transactionManager = "moopTransactionManager")
@MethodCallLogged
public class ProfileServiceImpl implements ProfileService {
    private final MOOPLocationRepository moopLocationRepository;
    private final TechnologyRepository technologyRepository;
    private final ProfileRepository profileRepository;
    private final MOOPAccountRepository moopAccountRepository;


    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = false, transactionManager = "moopTransactionManager")
    @Override
    public Profile createProfile(String login, Profile profile, Set<UUID> locationsIds, Set<UUID> technologiesIds) {
        Account account = moopAccountRepository.findByLogin(login).orElseThrow(ProfileAccountNotFoundException::new);
        if (profileRepository.findProfileByAccountLogin(login).isPresent()) {
            throw new ProfileAlreadyExistsException();
        }
        profile.setAccount(account);
        for (UUID locationId : locationsIds) {
            profile.getPreferredLocations().add(
                    moopLocationRepository.findById(locationId).orElseThrow(LocationNotFoundException::new)
            );
        }
        for (UUID technologyId : technologiesIds) {
            profile.getTechnologies().add(
                    technologyRepository.findById(technologyId).orElseThrow(TechnologyNotFoundException::new)
            );
        }
        return profileRepository.saveAndFlush(profile);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true, transactionManager = "moopTransactionManager")
    @Override
    public Profile findByAccountLogin(String login) {
        return profileRepository.findProfileByAccountLogin(login).orElseThrow(ProfileNotFoundException::new);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = false, transactionManager = "moopTransactionManager")
    @Override
    public Profile updateProfile(String login, Profile profile, Set<UUID> locationsIds, Set<UUID> technologiesIds) {
        Profile profileToUpdate = profileRepository.findProfileByAccountLogin(login)
                .orElseThrow(ProfileNotFoundException::new);
        if (!profileToUpdate.equalsVersion(profile)) {
            throw new AppOptimisticLockException();
        }
        if (profile.getPreferredWorkMode() != null) {
            profileToUpdate.setPreferredWorkMode(profile.getPreferredWorkMode());
        }
        if (profile.getEmploymentType() != null) {
            profileToUpdate.setEmploymentType(profile.getEmploymentType());
        }
        profileToUpdate.setTechnologies(
                technologiesIds.stream()
                        .map(id -> technologyRepository.findById(id)
                                .orElseThrow(TechnologyNotFoundException::new))
                        .collect(Collectors.toSet())
        );
        profileToUpdate.setPreferredLocations(
                locationsIds.stream()
                        .map(id -> moopLocationRepository.findById(id)
                                .orElseThrow(LocationNotFoundException::new))
                        .collect(Collectors.toSet())
        );
        return profileRepository.saveAndFlush(profileToUpdate);
    }
}
