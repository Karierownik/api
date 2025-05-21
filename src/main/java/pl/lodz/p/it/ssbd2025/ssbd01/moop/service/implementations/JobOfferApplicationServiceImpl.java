package pl.lodz.p.it.ssbd2025.ssbd01.moop.service.implementations;

import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.JobOffer;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.service.api.JobOfferApplicationService;

import java.util.List;

public class JobOfferApplicationServiceImpl implements JobOfferApplicationService {
    @Override
    public List<JobOffer> getJobOffersForUser(String login) {
        throw new UnsupportedOperationException("Not supported yet.");
    }
}
