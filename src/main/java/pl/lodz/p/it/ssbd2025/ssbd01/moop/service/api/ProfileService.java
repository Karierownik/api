package pl.lodz.p.it.ssbd2025.ssbd01.moop.service.api;

import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Profile;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.moop.ProfileAlreadyExistsException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.moop.ProfileLocationAlreadyExistsException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.moop.ProfileTechnologyAlreadyExistsException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.not_found.moop.ProfileAccountNotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.not_found.moop.ProfileLocationNotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.not_found.moop.ProfileNotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.not_found.moop.ProfileTechnologyNotFoundException;

import java.util.UUID;

// todo: Loginy są tymczasowe do czasu powstania modułu autoryzacji
public interface ProfileService {

    Profile createProfile(String login) throws
            ProfileAccountNotFoundException,
            ProfileAlreadyExistsException;

    Profile findById(UUID id) throws
            ProfileNotFoundException;

    Profile findByAccountLogin(String login) throws
            ProfileNotFoundException;

    Profile updateProfile(Profile profile) throws
            ProfileNotFoundException,
            ProfileTechnologyNotFoundException,
            ProfileLocationNotFoundException;

    Profile addTechnology(String login, UUID technologyUuid) throws
            ProfileTechnologyNotFoundException,
            ProfileTechnologyAlreadyExistsException,
            ProfileNotFoundException;

    Profile addLocation(String login, UUID locationUuid) throws
            ProfileLocationNotFoundException,
            ProfileLocationAlreadyExistsException,
            ProfileNotFoundException;

    void deleteTechnology(String login, UUID technologyUuid) throws
            ProfileNotFoundException;

    void deleteLocation(String login, UUID locationUuid) throws
            ProfileNotFoundException;
}
