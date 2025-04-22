package pl.lodz.p.it.ssbd2025.ssbd01.mok.rest.api;

import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.AccountCreateAnyDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.AccountCreateCandidateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.AccountOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.AccountUpdateInfoDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.RoleName;

import java.util.List;
import java.util.UUID;

import static pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ApplicationConsts.APPLICATION_CONTEXT;

@RequestMapping(APPLICATION_CONTEXT + "/accounts")
public interface AccountController {

    /* create methods */
    @PostMapping(path = "/register", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> createCandidateAccount(@RequestHeader(HttpHeaders.ACCEPT_LANGUAGE) String language, // nagłówek dołączany domyślnie przez przeglądarkę
                                                @RequestBody @Valid AccountCreateCandidateDTO accountCreateCandidateDTO);

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> createAnyAccount(@RequestBody @Valid AccountCreateAnyDTO accountCreateAnyDTO);


    /* read methods */
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<List<AccountOutputDTO>> findAll(@RequestParam(value = "email", required = false) String email,
                                                   @RequestParam(value = "role", required = false) RoleName roleName);


    @GetMapping(path = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<AccountOutputDTO> findById(@PathVariable UUID id);

    /* update methods */
    @PatchMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<AccountOutputDTO> updateAnyAccountData(@RequestBody @Valid AccountUpdateInfoDTO accountUpdateInfoDTO);



}
