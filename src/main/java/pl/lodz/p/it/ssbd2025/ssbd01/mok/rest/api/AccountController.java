package pl.lodz.p.it.ssbd2025.ssbd01.mok.rest.api;

import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.AccountCreateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.AccountOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.AccountUpdateInfoDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.RoleName;

import java.util.List;
import java.util.UUID;

@RequestMapping("/api/accounts")
public interface AccountController {

    /* create methods */
    @PostMapping(path = "/candidate", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> createCandidate(@RequestHeader(HttpHeaders.ACCEPT_LANGUAGE) String language, // nagłówek dołączany domyślnie przez przeglądarkę
                                         @RequestBody @Valid AccountCreateDTO accountCreateDTO);

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> createAccount(@RequestParam RoleName roleName,
                                         @RequestBody @Valid AccountCreateDTO accountCreateDTO);


    /* read methods */
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<List<AccountOutputDTO>> getAll();

    @GetMapping(path = "/username/{username}", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<AccountOutputDTO> getByUsername(@PathVariable String username);

    @GetMapping(path = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<AccountOutputDTO> getById(@PathVariable UUID id);

    @GetMapping(path = "/role/{roleName}", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<List<AccountOutputDTO>> getByRole(@PathVariable RoleName roleName);

    /* update methods */
    @PatchMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<AccountOutputDTO> updateAccountData(@RequestBody @Valid AccountUpdateInfoDTO accountUpdateInfoDTO);



}
