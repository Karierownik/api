package pl.lodz.p.it.ssbd2025.ssbd01.moop.service.implementations;

import lombok.AllArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Technology;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.badrequest.moop.NoFileSelectedException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.badrequest.moop.TechnologyNameEmptyException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.AppOptimisticLockException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.moop.JobOffersWithTechnologyExists;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.moop.TechnologyNameAlreadyExistsException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.moop.TechnologyNotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.dao.JobOfferRepository;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.dao.TechnologyRepository;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.service.api.TechnologyService;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.storage.StorageService;

import java.util.List;
import java.util.UUID;

@Service
@AllArgsConstructor
@Transactional(propagation = Propagation.REQUIRES_NEW, transactionManager = "moopTransactionManager")
public class TechnologyServiceImpl implements TechnologyService {
    private final TechnologyRepository technologyRepository;
    private final StorageService storageService;
    private final JobOfferRepository jobOfferRepository;

    @Override
    public List<Technology> getTechnologies(String filter) {
        if (filter == null || filter.isEmpty()) {
            return technologyRepository.findAll();
        }
        return technologyRepository.findByNameContainingIgnoreCase(filter);
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true, transactionManager = "moopTransactionManager")
    public Technology getTechnologyById(UUID id) {
        return technologyRepository.findById(id).orElseThrow(TechnologyNotFoundException::new);
    }

    @Override
    public Technology createTechnology(Technology technology) {
        if (technology == null || technology.getName() == null || technology.getName().isEmpty()) {
            throw new TechnologyNameEmptyException();
        }
        technologyRepository.findByNameIgnoreCase(technology.getName()).ifPresent(t -> {
            throw new TechnologyNameAlreadyExistsException();
        });
        try {
            return technologyRepository.saveAndFlush(technology);
        } catch (DataIntegrityViolationException e) {
            throw new TechnologyNameAlreadyExistsException();
        }
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = false, transactionManager = "moopTransactionManager")
    public Technology updateTechnology(UUID id, Technology technology) {
        Technology technology1 = technologyRepository.findById(id).orElseThrow(TechnologyNotFoundException::new);

        if (!technology1.getVersion().equals(technology.getVersion())) {
            throw new AppOptimisticLockException();
        }

        technology1.setName(technology.getName());
        technology1.setDescription(technology.getDescription());
        try {
            return technologyRepository.saveAndFlush(technology1);
        } catch (DataIntegrityViolationException e) {
            throw new TechnologyNameAlreadyExistsException();
        }
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = false, transactionManager = "moopTransactionManager")
    public void deleteTechnology(UUID id) {
        if (jobOfferRepository.countJobOffersByTechnologies_Id(id) > 0) {
            throw new JobOffersWithTechnologyExists();
        }
        technologyRepository.deleteById(id);
    }

    @Override
    public Technology uploadTechnologyImage(UUID id, MultipartFile file) {
        Technology technology = technologyRepository.findById(id).orElseThrow(TechnologyNotFoundException::new);
        if (file == null || file.isEmpty()) {
            throw new NoFileSelectedException();
        }
        if (technology.getImageUrl() != null) {
            storageService.removeFile(technology.getImageUrl());
        }
        technology.setImageUrl(
                storageService.uploadTechnologyImage(file)
        );
        return technology;
    }

    @Override
    public void removeTechnologyImage(UUID id) {
        Technology technology = technologyRepository.findById(id).orElseThrow(TechnologyNotFoundException::new);
        if (technology.getImageUrl() != null) {
            storageService.removeFile(technology.getImageUrl());
            technology.setImageUrl(null);
            technologyRepository.saveAndFlush(technology);
        }
    }
}
