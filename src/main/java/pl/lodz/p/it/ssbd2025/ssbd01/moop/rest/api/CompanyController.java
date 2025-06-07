package pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.api;

import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.company.CompanyCreateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.company.CompanyOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.company.CompanySignedOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.company.CompanyUpdateDTO;

import java.util.List;
import java.util.UUID;

import static pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ApplicationConsts.APPLICATION_CONTEXT;

@RequestMapping(APPLICATION_CONTEXT + "/companies")
public interface CompanyController {

    @PreAuthorize("hasAnyRole('MODERATOR')")
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> createCompany(@Valid @RequestBody CompanyCreateDTO companyCreateDTO);

    @PreAuthorize("hasAnyRole('MODERATOR')")
    @GetMapping(path = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<CompanySignedOutputDTO> findSignedCompany(@PathVariable UUID id);

    @PreAuthorize("permitAll()")
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<List<CompanyOutputDTO>> findAll(@RequestParam(required = false) String filter);

    @PreAuthorize("hasAnyRole('MODERATOR')")
    @PutMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> updateCompany(
            @PathVariable UUID id,
            @RequestHeader(HttpHeaders.IF_MATCH) String ifMatch,
            @Valid @RequestBody CompanyUpdateDTO companyUpdateDTO);

    @PreAuthorize("hasAnyRole('MODERATOR')")
    @PostMapping(value = "/{id}/upload")
    ResponseEntity<CompanyOutputDTO> uploadCompanyImage(@PathVariable UUID id, @RequestParam("file") MultipartFile file);

    @PreAuthorize("hasAnyRole('MODERATOR')")
    @DeleteMapping(value = "/{id}/image")
    ResponseEntity<Void> removeCompanyImage(@PathVariable UUID id);
}
