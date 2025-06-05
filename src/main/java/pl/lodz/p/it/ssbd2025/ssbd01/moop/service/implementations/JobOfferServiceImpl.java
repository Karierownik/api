package pl.lodz.p.it.ssbd2025.ssbd01.moop.service.implementations;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.JobOffer;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.JobOfferState;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.moop.JobOfferHaveAlreadyBeenPublishedException;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.moop.JobOfferNotFoundException;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.dao.JobOfferRepository;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.service.api.JobOfferService;

import java.util.List;
import java.util.UUID;

@Service
@AllArgsConstructor
@Transactional(propagation = Propagation.REQUIRES_NEW, transactionManager = "moopTransactionManager", readOnly = false)
public class JobOfferServiceImpl implements JobOfferService {

    private final JobOfferRepository jobOfferRepository;

    @Override
    public void applyForJobOffer(String login, UUID jobOfferId) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public List<JobOffer> getJobOffersMatchingCandidate(String login) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public List<JobOffer> getJobOffers() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public List<JobOffer> findAllPublishedJobOffers(String title) {
        return jobOfferRepository.findAllPublishedByTitle(title);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, transactionManager = "moopTransactionManager", readOnly = true)
    @Override
    public JobOffer findJobOfferById(UUID id) {
        return jobOfferRepository.findById(id).orElseThrow(JobOfferNotFoundException::new);
    }

    @Override
    public JobOffer createJobOffer(JobOffer jobOffer) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public JobOffer updateJobOffer(JobOffer jobOffer) {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    @Transactional(transactionManager = "moopTransactionManager", propagation = Propagation.REQUIRES_NEW)
    public void deleteUnpublishedJobOffer(UUID id) {
        JobOffer jobOffer = jobOfferRepository.findById(id).orElseThrow(JobOfferNotFoundException::new);
        if (jobOffer.getState().equals(JobOfferState.PENDING)) {
            jobOfferRepository.delete(jobOffer);
            return;
        }
        throw new JobOfferHaveAlreadyBeenPublishedException();
    }

    @Override
    public List<JobOffer> getUnverifiedJobOffers() {
        throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void archiveJobOffer(UUID id) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
