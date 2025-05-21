package pl.lodz.p.it.ssbd2025.ssbd01.moop.service.implementations;

import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.JobOffer;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.service.api.JobOfferService;

import java.util.List;
import java.util.UUID;

public class JobOfferServiceImpl implements JobOfferService {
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
    public JobOffer getJobOffer(UUID id) {
        throw new UnsupportedOperationException("Not supported yet.");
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
    public void deleteJobOffer(UUID id) {
        throw new UnsupportedOperationException("Not supported yet.");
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
