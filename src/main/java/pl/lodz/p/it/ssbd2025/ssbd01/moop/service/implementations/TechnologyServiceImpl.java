package pl.lodz.p.it.ssbd2025.ssbd01.moop.service.implementations;

import io.github.perplexhub.rsql.RSQLJPASupport;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Technology;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.badrequest.moop.NoFileSelectedException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.AppOptimisticLockException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.moop.JobOffersWithTechnologyExists;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.moop.TechnologyDescriptionAlreadyExistsException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.moop.TechnologyNameAlreadyExistsException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.moop.TechnologyNotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.dao.JobOfferRepository;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.dao.TechnologyRepository;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.service.api.TechnologyService;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.storage.StorageService;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.interceptors.OptimisticLockHandling;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.loggers.MethodCallLogged;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@OptimisticLockHandling
@Transactional(propagation = Propagation.REQUIRES_NEW, transactionManager = "moopTransactionManager")
@MethodCallLogged
public class TechnologyServiceImpl implements TechnologyService {
    private final TechnologyRepository technologyRepository;
    private final StorageService storageService;
    private final JobOfferRepository jobOfferRepository;

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true, transactionManager = "moopTransactionManager")
    @Override
    public List<Technology> getTechnologies(String filter) {
        return technologyRepository.findAll(RSQLJPASupport.toSpecification(filter));
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true, transactionManager = "moopTransactionManager")
    @Override
    public Page<Technology> getAllTechnologiesPageable(String filter, Pageable pageable) {

        return technologyRepository.findTechnologiesGroupedBySpecialisations(filter, pageable);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true, transactionManager = "moopTransactionManager")
    @Override
    public Technology getTechnologyById(UUID id) {
        return technologyRepository.findById(id).orElseThrow(TechnologyNotFoundException::new);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = false, transactionManager = "moopTransactionManager")
    @Override
    public Technology createTechnology(Technology technology) {
        if (technologyRepository.findByNameIgnoreCase(technology.getName()).isPresent()) {
            throw new TechnologyNameAlreadyExistsException();
        }
        try {
            return technologyRepository.saveAndFlush(technology);
        } catch (DataIntegrityViolationException e) {
            if (e.getMessage().contains("technology_name_key")) {
                throw new TechnologyNameAlreadyExistsException();
            } else if (e.getMessage().contains("technology_description_key")) {
                throw new TechnologyDescriptionAlreadyExistsException();
            } else {
                throw e;
            }
        }
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = false, transactionManager = "moopTransactionManager")
    @Override
    public Technology updateTechnology(UUID id, Technology newTechnology) {
        Technology technology = technologyRepository.findById(id).orElseThrow(TechnologyNotFoundException::new);

        if (!technology.getVersion().equals(newTechnology.getVersion())) {
            throw new AppOptimisticLockException();
        }

        technology.setName(newTechnology.getName());
        technology.setDescription(newTechnology.getDescription());
        try {
            return technologyRepository.saveAndFlush(technology);
        } catch (DataIntegrityViolationException e) {
            if (e.getMessage().contains("technology_name_key")) {
                throw new TechnologyNameAlreadyExistsException();
            } else if (e.getMessage().contains("technology_description_key")) {
                throw new TechnologyDescriptionAlreadyExistsException();
            } else {
                throw e;
            }
        }
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = false, transactionManager = "moopTransactionManager")
    @Override
    public void deleteTechnology(UUID id) {
        if (jobOfferRepository.countJobOffersByTechnologies_Id(id) > 0) {
            throw new JobOffersWithTechnologyExists();
        }
        technologyRepository.deleteById(id);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = false, transactionManager = "moopTransactionManager")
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

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = false, transactionManager = "moopTransactionManager")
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
