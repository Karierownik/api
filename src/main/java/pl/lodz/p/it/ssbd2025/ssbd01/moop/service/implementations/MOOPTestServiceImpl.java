package pl.lodz.p.it.ssbd2025.ssbd01.moop.service.implementations;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import jakarta.servlet.http.Cookie;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Account;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Location;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.*;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.notfound.moop.*;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.dao.*;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.AuthConsts;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.hash.JobOfferHashGenerator;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;


@Transactional(transactionManager = "moopTransactionManager", propagation = Propagation.REQUIRES_NEW, readOnly = false)
@Service
@org.springframework.context.annotation.Profile("test")
@RequiredArgsConstructor
public class MOOPTestServiceImpl {

    @Value("${secret.key}")
    private String secret;

    private final ProfileRepository profileRepository;
    private final MOOPLocationRepository moopLocationRepository;
    private final TechnologyRepository technologyRepository;
    private final SpecialisationRepository specialisationRepository;
    private final JobOfferRepository jobOfferRepository;
    private final DomainRepository domainRepository;
    private final CompanyRepository companyRepository;
    private final JobOfferHashRepository jobOfferHashRepository;
    private final JobApplicationRepository jobApplicationRepository;
    private final MOOPAccountRepository mOOPAccountRepository;


    public Profile findByAccountLogin(String login) {
        return profileRepository.findProfileByAccountLogin(login).orElseThrow(ProfileNotFoundException::new);
    }

    public Cookie createAuthCookie(String subject, List<String> roles, Instant expiration) {
        String token = JWT.create()
                .withSubject(subject)
                .withClaim(AuthConsts.JWT_ROLES, roles.stream().map(String::toUpperCase).toList())
                .withIssuedAt(Instant.now())
                .withExpiresAt(expiration)
                .withIssuer(AuthConsts.JWT_ISSUER)
                .sign(Algorithm.HMAC256(secret));
        return new Cookie(AuthConsts.AUTH_COOKIE_NAME, token);
    }

    public List<Technology> findAllTechnologies() {
        return technologyRepository.findAll();
    }

    public Optional<Technology> findTechnologyByName(String name) {
        return technologyRepository.findByName(name);
    }

    public Optional<Company> findCompanyByName(String name) {
        return companyRepository.findByName(name);
    }

    public Optional<Company> findCompanyById(UUID id) {
        return companyRepository.findById(id);
    }

    public List<Location> findAllLocations() {
        return moopLocationRepository.findAll();
    }

    public Specialisation findSpecialisationByName(String name) {
        return specialisationRepository.findByNameIgnoreCase(name).orElseThrow(SpecialisationNotFoundException::new);
    }

    public Specialisation findSpecialisationById(UUID id) {
        return specialisationRepository.findById(id).orElseThrow(SpecialisationNotFoundException::new);
    }

    public JobOffer findJobOfferByTitle(String title) {
        return jobOfferRepository.findByTitleWithTechnologiesAndJobOfferHash(title)
                .orElseThrow(JobOfferNotFoundException::new);
    }

    public JobOffer findJobOfferById(UUID id) {
        return jobOfferRepository.findById(id)
                .orElseThrow(JobOfferNotFoundException::new);
    }

    public boolean existsJobOfferHashByContent(String content) {
        return jobOfferHashRepository.existsJobOfferHashByContent(content);
    }

    public void deleteAllInBatch() {
        companyRepository.deleteAllInBatch();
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

    public void deleteCompanyInBatch() {
        companyRepository.deleteAllInBatch();
    }

    public void deleteProfileInBatch() {
        profileRepository.deleteAllInBatch();
    }

    public void deleteJobOfferHashInBatch() {
        jobOfferHashRepository.deleteAllInBatch();
    }

    public Profile saveAndFlush(Profile profile) {
        return profileRepository.saveAndFlush(profile);
    }

    public Technology saveAndFlush(Technology technology) {
        return technologyRepository.saveAndFlush(technology);
    }

    public Company saveAndFlush(Company company) {
        return companyRepository.saveAndFlush(company);
    }

    public JobOffer saveAndFlush(JobOffer jobOffer) {
        return jobOfferRepository.saveAndFlush(jobOffer);
    }

    public List<Technology> saveAllTechnologies(List<Technology> technologies) {
        return technologyRepository.saveAllAndFlush(technologies);
    }

    public List<Location> saveAllLocations(List<Location> locations) {
        return moopLocationRepository.saveAllAndFlush(locations);
    }

    public List<Company> saveAllCompanies(List<Company> companies) {
        return companyRepository.saveAllAndFlush(companies);
    }

    public List<Domain> saveAllDomains(List<Domain> domains) {
        return domainRepository.saveAllAndFlush(domains);
    }

    public Location saveAndFlush(Location location) {
        return moopLocationRepository.saveAndFlush(location);
    }

    public List<Specialisation> saveAllSpecialisations(List<Specialisation> specialisations) {
        return specialisationRepository.saveAllAndFlush(specialisations);
    }

    public List<JobOffer> saveAllJobOffers(List<JobOffer> jobOffers) {
        return jobOfferRepository.saveAllAndFlush(jobOffers);
    }

    public List<JobOffer> saveAllJobOffersWithHashes(List<JobOffer> jobOffers) {
        jobOffers.forEach(jobOffer -> {
            String hashContent = JobOfferHashGenerator.generateHash(jobOffer.getTitle(),jobOffer.getContent());
            JobOfferHash jobOfferHash = jobOfferHashRepository.saveAndFlush(new JobOfferHash(hashContent));
            jobOffer.setJobOfferHash(jobOfferHash);
        });
        return jobOfferRepository.saveAllAndFlush(jobOffers);
    }

    public List<JobOffer> findAllJobOffers() {
        return jobOfferRepository.findAll();
    }

    public void deleteJobOffersInBatch() {
        jobOfferRepository.deleteAllInBatch();
    }

    public void deleteDomainsInBatch() {
        domainRepository.deleteAllInBatch();
    }

    public void deleteSpecialisationsInBatch() {
        specialisationRepository.deleteAllInBatch();
    }

    public Technology findTechnologyById(UUID id) {
        return technologyRepository.findById(id).orElseThrow(TechnologyNotFoundException::new);
    }

    public List<Specialisation> findAllSpecialisations() {
        return specialisationRepository.findAll();
    }

    public JobApplication createJobOfferApplicationForCandidate(JobOffer jobOffer, Account account) {
        return jobApplicationRepository.saveAndFlush(new JobApplication(
                profileRepository.findProfileByAccountLogin(account.getLogin()).orElseThrow(ProfileNotFoundException::new),
                jobOfferRepository.findById(jobOffer.getId()).orElseThrow(JobOfferNotFoundException::new),
                "cvPath"));
    }

    public Profile createProfileForAccount(Account account, Set<Technology> technologies, WorkMode workMode, EmploymentType employmentType, Set<Location> locations, int applicationLimit) {
        return profileRepository.saveAndFlush(new Profile(account, technologies, workMode, employmentType, locations, applicationLimit));
    }

    public JobApplication findJobApplicationById(UUID id) {
        return jobApplicationRepository.findById(id).orElseThrow(JobApplicationNotFoundException::new);
    }

    public void deleteJobApplicationsInBatch() {
        jobApplicationRepository.deleteAllInBatch();
    }
}
