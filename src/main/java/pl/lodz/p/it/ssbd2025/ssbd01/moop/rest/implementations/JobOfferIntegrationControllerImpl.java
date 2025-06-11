package pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.implementations;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RestController;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.joboffer.JobOfferHashDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.joboffer.JobOfferSystemCreateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.conflict.moop.DuplicatedJobOfferException;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.api.JobOfferIntegrationController;
import pl.lodz.p.it.ssbd2025.ssbd01.moop.service.api.JobOfferService;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.loggers.MethodCallLogged;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.mappers.JobOfferMapper;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@Transactional(propagation = Propagation.NEVER, transactionManager = "moopTransactionManager")
@MethodCallLogged
public class JobOfferIntegrationControllerImpl implements JobOfferIntegrationController {
    private final JobOfferService jobOfferService;

    @Override
    public ResponseEntity<Void> createJobOffers(List<JobOfferSystemCreateDTO> dtoList) {
        dtoList.stream().map(JobOfferMapper.INSTANCE::toJobOffer).forEach((jobOffer)->{
           try{
               jobOfferService.createUnverifiedJobOffer(jobOffer);
           }catch (DuplicatedJobOfferException _){
               //let the loop continue
           }
        });
        return ResponseEntity.ok().build();
    }

    @Override
    public ResponseEntity<List<JobOfferHashDTO>> findJobOffersHashes() {
        return ResponseEntity.ok(
                jobOfferService.findAllJobOffersWithHash().stream().map(
                        JobOfferMapper.INSTANCE::toJobOfferHashDTO
                ).toList()
        );
    }

    @Override
    public ResponseEntity<Void> archiveJobOffers(List<UUID> jobOffers) {
        jobOffers.forEach(id -> {
            try {
                jobOfferService.archiveJobOfferBySystem(id);
            } catch (Exception e) {
                // let the loop continue
            }
        });
        return ResponseEntity.ok().build();
    }
}
