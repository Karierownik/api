package pl.lodz.p.it.ssbd2025.ssbd01.moop.service.implementations;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Location;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.EmploymentType;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Profile;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Technology;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.WorkMode;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.moop.ProfileAlreadyExistsException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.moop.ProfileLocationAlreadyExistsException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.moop.ProfileTechnologyAlreadyExistsException;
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
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@OptimisticLockHandling
@Transactional(propagation = Propagation.REQUIRED, transactionManager = "moopTransactionManager")
public class ProfileServiceImpl implements ProfileService {

    private final ProfileRepository profileRepository;
    private final MOOPAccountRepository MOOPAccountRepository;
    private final TechnologyRepository technologyRepository;
    private final MOOPLocationRepository MOOPLocationRepository;

    // todo: Loginy są tymczasowe do czasu powstania modułu autoryzacji

    @Override
    public Profile createProfile(String login) throws
            ProfileAccountNotFoundException,
            ProfileAlreadyExistsException {
        if (profileRepository.findProfileByAccountLogin(login).isPresent()) {
            throw new ProfileAlreadyExistsException();
        }
        Account account = MOOPAccountRepository.findByLogin(login)
                .orElseThrow(ProfileAccountNotFoundException::new);
        Profile profile = new Profile();
        profile.setAccount(account);
        profile.setEmploymentType(EmploymentType.NO_PREFERENCE);
        profile.setPreferredWorkMode(WorkMode.NO_PREFERENCE);
        return profileRepository.saveAndFlush(profile);
    }

    @Override
    public Profile findById(UUID id) throws
            ProfileNotFoundException {
        return profileRepository.findById(id)
                .orElseThrow(ProfileNotFoundException::new);
    }

    @Override
    public Profile findByAccountLogin(String login) throws
            ProfileNotFoundException {
        return profileRepository.findProfileByAccountLogin(login)
                .orElseThrow(ProfileNotFoundException::new);
    }

    @Override
    public Profile updateProfile(Profile profile) throws
            ProfileNotFoundException,
            ProfileTechnologyNotFoundException,
            ProfileLocationNotFoundException {
        Profile profileToUpdate =  profileRepository.findProfileByAccountLogin(profile.getAccount().getLogin())
                .orElseThrow(ProfileNotFoundException::new);

        if (profile.getEmploymentType() != null) {
            profileToUpdate.setEmploymentType(profile.getEmploymentType());
        }

        if (profile.getPreferredWorkMode() != null) {
            profileToUpdate.setPreferredWorkMode(profile.getPreferredWorkMode());
        }

        if (profile.getTechnologies() != null) {
            Set<Technology> updatedTechnologies = profile.getTechnologies().stream()
                    .filter(technology -> technology.getName() != null)
                    .map(technology -> technologyRepository.findByName(technology.getName())
                            .orElseThrow(ProfileTechnologyNotFoundException::new))
                    .collect(Collectors.toSet());
            profileToUpdate.setTechnologies(updatedTechnologies);
        }

        if (profile.getPreferredLocations() != null) {
            Set<Location> updatedLocations = profile.getPreferredLocations().stream()
                    .filter(location -> location.getName() != null)
                    .map(location -> MOOPLocationRepository.findByName(location.getName())
                            .orElseThrow(ProfileLocationNotFoundException::new))
                    .collect(Collectors.toSet());
            profileToUpdate.setPreferredLocations(updatedLocations);
        }

        return profileRepository.saveAndFlush(profileToUpdate);
    }

    @Override
    public Profile addTechnology(String login, UUID technologyUuid) throws
            ProfileTechnologyNotFoundException,
            ProfileTechnologyAlreadyExistsException,
            ProfileNotFoundException {
        Technology technology = technologyRepository.findById(technologyUuid)
                .orElseThrow(ProfileTechnologyNotFoundException::new);
        Profile profile = profileRepository.findProfileByAccountLogin(login)       // tez
                .orElseThrow(ProfileNotFoundException::new);
        if (profile.getTechnologies().contains(technology)) {
            throw new ProfileTechnologyAlreadyExistsException();
        }
        profile.getTechnologies().add(technology);
        return profileRepository.saveAndFlush(profile);
    }

    @Override
    public Profile addLocation(String login, UUID locationUuid) throws
            ProfileLocationNotFoundException,
            ProfileLocationAlreadyExistsException,
            ProfileNotFoundException {
        Location location = MOOPLocationRepository.findById(locationUuid)
                .orElseThrow(ProfileLocationNotFoundException::new);
        Profile profile = profileRepository.findProfileByAccountLogin(login)
                .orElseThrow(ProfileNotFoundException::new);
        if (profile.getPreferredLocations().contains(location)) {
            throw new ProfileLocationAlreadyExistsException();
        }
        profile.getPreferredLocations().add(location);
        return profileRepository.saveAndFlush(profile);
    }

    @Override
    public void deleteTechnology(String login, UUID technologyUuid) throws
            ProfileNotFoundException {
        Profile profile = profileRepository.findProfileByAccountLogin(login)
                .orElseThrow(ProfileNotFoundException::new);
        profile.getTechnologies().removeIf(t -> t.getId().equals(technologyUuid));
        profileRepository.saveAndFlush(profile);
    }

    @Override
    public void deleteLocation(String login, UUID locationUuid) throws
            ProfileNotFoundException {
        Profile profile = profileRepository.findProfileByAccountLogin(login)
                .orElseThrow(ProfileNotFoundException::new);
        profile.getPreferredLocations().removeIf(l -> l.getId().equals(locationUuid));
        profileRepository.saveAndFlush(profile);
    }
}
