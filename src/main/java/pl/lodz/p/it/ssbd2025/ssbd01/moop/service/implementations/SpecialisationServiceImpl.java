package pl.lodz.p.it.ssbd2025.ssbd01.moop.service.implementations;

import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.Specialisation;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.badrequest.moop.SpecialisationEmptyDescriptionException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.badrequest.moop.SpecialisationEmptyNameException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.moop.JobOffersWithSpecialisationExists;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.moop.SpecialisationAlreadyExistException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.moop.DomainNotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.dao.DomainRepository;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.dao.JobOfferRepository;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.dao.SpecialisationRepository;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.service.api.SpecialisationService;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true, transactionManager = "moopTransactionManager")
public class SpecialisationServiceImpl implements SpecialisationService {

    private final SpecialisationRepository specialisationRepository;
    private final DomainRepository domainRepository;
    private final JobOfferRepository jobOfferRepository;

    @Override
    public List<Specialisation> getSpecialisations(String filter) {
        if (filter == null || filter.isEmpty()) {
            return specialisationRepository.findAll();
        }
        return specialisationRepository.findByNameContainingIgnoreCase(filter);
    }

    @Override
    public Specialisation getSpecialisationById(UUID id) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = false, transactionManager = "moopTransactionManager")
    @Override
    public Specialisation createSpecialisation(Specialisation specialisation, UUID domainId) {
        if (specialisation.getName() == null || specialisation.getName().isEmpty()) {
            throw new SpecialisationEmptyNameException();
        }
        if (specialisationRepository.findByNameIgnoreCase(specialisation.getName()).isPresent()) {
            throw new SpecialisationAlreadyExistException();
        }
        if (specialisation.getDescription() == null || specialisation.getDescription().isEmpty()) {
            throw new SpecialisationEmptyDescriptionException();
        }
        specialisation.setDomain(domainRepository.findById(domainId).orElseThrow(DomainNotFoundException::new));
        try {
            return specialisationRepository.saveAndFlush(specialisation);
        } catch (DataIntegrityViolationException e) {
            throw new SpecialisationAlreadyExistException();
        }
    }

    @Override
    public Specialisation updateSpecialisation(Specialisation specialisation) {
        throw new UnsupportedOperationException("Not supported yet.");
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
