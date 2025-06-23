package pl.lodz.p.it.ssbd2025.ssbd01.moop.service.implementations;

import io.github.perplexhub.rsql.RSQLJPASupport;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.specialisation.SpecialisationOutputForUpdateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Domain;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Specialisation;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.AppOptimisticLockException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.moop.JobOffersWithSpecialisationExists;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.moop.SpecialisationAlreadyExistException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.moop.DomainNotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.moop.SpecialisationNotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.dao.DomainRepository;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.dao.JobOfferRepository;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.dao.SpecialisationRepository;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.service.api.SpecialisationService;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.interceptors.OptimisticLockHandling;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.loggers.MethodCallLogged;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@OptimisticLockHandling
@Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true, transactionManager = "moopTransactionManager")
@MethodCallLogged
public class SpecialisationServiceImpl implements SpecialisationService {

    private final SpecialisationRepository specialisationRepository;
    private final DomainRepository domainRepository;
    private final JobOfferRepository jobOfferRepository;

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true, transactionManager = "moopTransactionManager")
    @Override
    public List<Specialisation> getSpecialisations(String filter) {
        return specialisationRepository.findAll(RSQLJPASupport.toSpecification(filter));
    }

    @Override
    public Page<Specialisation> getSpecialisations(String filter, Pageable pageable) {
        return specialisationRepository.findAll(RSQLJPASupport.toSpecification(filter), pageable);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true, transactionManager = "moopTransactionManager")
    @Override
    public SpecialisationOutputForUpdateDTO findSpecialisationById(UUID id) {
        return specialisationRepository.findByIdProjection(id).orElseThrow(SpecialisationNotFoundException::new);
    }

    @Override
    public Specialisation findSpecialisationByName(String name) {
        return specialisationRepository.findByNameIgnoreCase(name)
                .orElseThrow(SpecialisationNotFoundException::new);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = false, transactionManager = "moopTransactionManager")
    @Override
    public Specialisation createSpecialisation(Specialisation specialisation, UUID domainId) {
        if (specialisationRepository.findByNameIgnoreCase(specialisation.getName()).isPresent()) {
            throw new SpecialisationAlreadyExistException();
        }
        specialisation.setDomain(domainRepository.findById(domainId).orElseThrow(DomainNotFoundException::new));
        try {
            return specialisationRepository.saveAndFlush(specialisation);
        } catch (DataIntegrityViolationException e) {
            throw new SpecialisationAlreadyExistException();
        }
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = false, transactionManager = "moopTransactionManager")
    @Override
    public Specialisation updateSpecialisation(Specialisation specialisation, UUID specialisationId, UUID domainId) {
        Specialisation specialisationToUpdate = specialisationRepository.findById(specialisationId)
                .orElseThrow(SpecialisationNotFoundException::new);

        if (!specialisationToUpdate.getVersion().equals(specialisation.getVersion())) {
            throw new AppOptimisticLockException();
        }

        Domain domain = domainRepository.findById(domainId).orElseThrow(DomainNotFoundException::new);
        specialisation.setDomain(domain);

        specialisationToUpdate.setName(specialisation.getName());
        specialisationToUpdate.setDescription(specialisation.getDescription());
        specialisationToUpdate.setDomain(specialisation.getDomain());

        try {
            return specialisationRepository.saveAndFlush(specialisationToUpdate);
        } catch (DataIntegrityViolationException e) {
            throw new SpecialisationAlreadyExistException();
        }
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = false, transactionManager = "moopTransactionManager")
    @Override
    public void deleteSpecialisation(UUID id) {
        if (jobOfferRepository.countJobOffersBySpecialisation_Id(id) > 0) {
            throw new JobOffersWithSpecialisationExists();
        }
        specialisationRepository.deleteById(id);
    }
}
