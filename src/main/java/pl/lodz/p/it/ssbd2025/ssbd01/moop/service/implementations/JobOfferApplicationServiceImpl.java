package pl.lodz.p.it.ssbd2025.ssbd01.moop.service.implementations;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.JobApplication;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.dao.JobApplicationRepository;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.service.api.JobOfferApplicationService;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.loggers.MethodCallLogged;

import java.util.List;

@Service
@MethodCallLogged
@RequiredArgsConstructor
public class JobOfferApplicationServiceImpl implements JobOfferApplicationService {

    private final JobApplicationRepository jobApplicationRepository;

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true, transactionManager = "moopTransactionManager")
    public List<JobApplication> getJobOffersForUser(String login) {
        return jobApplicationRepository.findAllJobApplicationsByAccountLogin(login);
    }
}
