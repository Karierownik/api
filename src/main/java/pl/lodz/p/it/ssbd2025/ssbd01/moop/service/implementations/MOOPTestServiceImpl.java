package pl.lodz.p.it.ssbd2025.ssbd01.moop.service.implementations;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Location;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Profile;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Technology;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.moop.ProfileAccountNotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.dao.MOOPLocationRepository;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.dao.ProfileRepository;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.dao.TechnologyRepository;

import java.util.List;
import java.util.Optional;


@Transactional(transactionManager = "moopTransactionManager", propagation = Propagation.REQUIRES_NEW, readOnly = false)
@Service
@org.springframework.context.annotation.Profile("test")
@AllArgsConstructor
public class MOOPTestServiceImpl {

    private final ProfileRepository profileRepository;
    private final MOOPLocationRepository moopLocationRepository;
    private final TechnologyRepository technologyRepository;

    public Profile findByAccountLogin(String login) {
        return profileRepository.findProfileByAccountLogin(login).orElseThrow(ProfileAccountNotFoundException::new);
    }

    public List<Technology> findAllTechnologies() {
        return technologyRepository.findAll();
    }

    public Optional<Technology> findTechnologyByName(String name) {
        return technologyRepository.findByName(name);
    }

    public List<Location> findAllLocations() {
        return moopLocationRepository.findAll();
    }

    public void deleteAllInBatch() {
        moopLocationRepository.deleteAllInBatch();
        technologyRepository.deleteAllInBatch();
        profileRepository.deleteAllInBatch();
    }

    public void deleteLocationsInBatch() {
        moopLocationRepository.deleteAllInBatch();
    }

    public void deleteTechnologyInBatch() {
        technologyRepository.deleteAllInBatch();
    }

    public void deleteProfileInBatch() {
        profileRepository.deleteAllInBatch();
    }


    public Profile saveAndFlush(Profile profile) {
        return profileRepository.saveAndFlush(profile);
    }

    public Technology saveAndFlush(Technology technology) {
        return technologyRepository.saveAndFlush(technology);
    }

    public List<Technology> saveAllTechnologies(List<Technology> technologies) {
        return technologyRepository.saveAllAndFlush(technologies);
    }

    public List<Location> saveAllLocations(List<Location> locations) {
        return moopLocationRepository.saveAllAndFlush(locations);
    }

    public Location saveAndFlush(Location location) {
        return moopLocationRepository.saveAndFlush(location);
    }

}
