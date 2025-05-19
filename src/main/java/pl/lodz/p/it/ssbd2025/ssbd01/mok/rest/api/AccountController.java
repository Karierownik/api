package pl.lodz.p.it.ssbd2025.ssbd01.mok.rest.api;

import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.*;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.RoleName;

import java.util.List;
import java.util.UUID;

import static pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ApplicationConsts.APPLICATION_CONTEXT;

@RequestMapping(APPLICATION_CONTEXT + "/accounts")
public interface AccountController {

    @PostMapping(path = "register", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> createCandidateAccount(@RequestHeader(HttpHeaders.ACCEPT_LANGUAGE) String language,
                                                @RequestBody @Valid AccountCreateCandidateDTO accountCreateCandidateDTO);

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> createAccountWithRoles(@RequestBody @Valid AccountCreateWithRolesDTO accountCreateWithRolesDTO);

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<List<AccountOutputDTO>> findAll(@RequestParam(value = "email", required = false) String email,
                                                   @RequestParam(value = "role", required = false) RoleName roleName);

    @GetMapping(path = "{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<AccountOutputDTO> findById(@PathVariable UUID id);

    @GetMapping(path = "self", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<AccountOutputSelfDTO> findSelf();

    @GetMapping(path = "/self/login-attempts", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<List<LoginAttemptDTO>> findSelfLoginAttempts();

    @GetMapping(path = "/self/attribute", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<List<AccountAttributeDTO>> findSelfAttributes();

    @GetMapping(path = "/{id}/login-attempts", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<List<LoginAttemptDTO>> findLoginAttempts(@PathVariable UUID id);

    @PatchMapping(path = "self", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<AccountOutputSelfDTO> updateSelfAccountData(@RequestHeader(HttpHeaders.IF_MATCH) String ifMatch,
                                                           @RequestBody @Valid AccountUpdateSelfInfoDTO accountUpdateSelfInfoDTO);

    @PostMapping(path = "self/language")
    ResponseEntity<AccountOutputSelfDTO> changeLanguage(@RequestBody @Valid AccountUpdateLanguageDTO accountUpdateLanguageDTO);

    @PatchMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<AccountOutputDTO> updateAnyAccountData(@RequestHeader(HttpHeaders.IF_MATCH) String ifMatch,
                                                          @RequestBody @Valid AccountUpdateInfoDTO accountUpdateInfoDTO);

    @PostMapping(path = "self/request-email-update", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> requestEmailUpdate(@RequestBody @Valid AccountUpdateEmailDTO accountUpdateEmailDTO);

    @PatchMapping(path = "update-email", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> updateEmail(@RequestParam(value = "tokenId", required = true) String tokenId);

    @PatchMapping(path = "revoke-email-update", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> revokeEmailUpdate(@RequestParam(value = "tokenId", required = true) String tokenId);

    @PatchMapping(path = "{id}/update-email", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> updateEmailByAdmin(@PathVariable UUID id, @RequestBody @Valid AccountUpdateEmailDTO accountUpdateEmailDTO);

    @PostMapping(path = "{login}/reset-password", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> requestPasswordReset(@PathVariable String login);

    @PutMapping(path = "{id}/block", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> blockAccount(@PathVariable UUID id);

    @PostMapping(path = "verify-email", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> verifyEmail(@RequestParam(value = "tokenId", required = true) String tokenId);

    @PostMapping(path = "self/enable-2fa", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> enable2fa();

    @PostMapping(path = "self/disable-2fa", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> disable2fa();

    @DeleteMapping(path = "{id}/block", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> unblockAccount(@PathVariable UUID id);

    @PostMapping(path = "reset-password", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> resetPassword(@RequestBody @Valid AccountUpdatePasswordDTO accountUpdatePasswordDTO);

    @PostMapping(path = "{id}/change-password", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> changePassword(@PathVariable UUID id, @RequestBody @Valid AccountChangePasswordByAdminDTO accountUpdatePasswordDTO);

    @PostMapping(path = "self/change-password", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> changeSelfPassword(@RequestBody @Valid AccountChangeSelfPasswordDTO accountChangeSelfPasswordDTO);

    @PostMapping(path = "{id}/add-role", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<AccountOutputDTO> addRoleToAccount(@PathVariable UUID id, @RequestParam RoleName roleName);

    @PostMapping(path = "{id}/remove-role", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<AccountOutputDTO> removeRoleFromAccount(@PathVariable UUID id, @RequestParam RoleName roleName);

    @GetMapping(path = "locations", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<List<LocationOutputDTO>> findAllLocations();

    @PostMapping(path = "/self/attribute")
    ResponseEntity<Void> updateSelfAttribute(@RequestBody @Valid AccountAttributeDTO accountAttributeDTO);

    @DeleteMapping(path = "inactivity-block", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> unblockAfterInactivity(@RequestParam String tokenId);
}
