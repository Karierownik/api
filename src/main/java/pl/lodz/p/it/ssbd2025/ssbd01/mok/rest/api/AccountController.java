package pl.lodz.p.it.ssbd2025.ssbd01.mok.rest.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.ProblemDetailsDto;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.ValidationProblemDetailsDto;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.*;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.RoleName;

import java.util.List;
import java.util.UUID;

import static pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ApplicationConsts.APPLICATION_CONTEXT;

@RequestMapping(APPLICATION_CONTEXT + "/accounts")
public interface AccountController {

    @Operation(
            summary = "Registers account",
            description = "Registers account"
    )
    @ApiResponse(responseCode = "200", description = "Account registered", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = Void.class)), headers = {@Header(name = HttpHeaders.LOCATION, description = "Uri to created account")})
    @ApiResponse(responseCode = "400", description = "Request body failed validation", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ValidationProblemDetailsDto.class)))
    @ApiResponse(responseCode = "401", description = "User is authenticated", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "409", description = "Account with given email already exists", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "409", description = "Account with given email already exists", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @PreAuthorize("isAnonymous()")
    @PostMapping(path = "register", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> createCandidateAccount(@RequestHeader(HttpHeaders.ACCEPT_LANGUAGE) String language,
                                                @RequestBody @Valid AccountCreateCandidateDTO accountCreateCandidateDTO);

    @Operation(
            summary = "Create account",
            description = "Create account"
    )
    @ApiResponse(responseCode = "200", description = "Account created", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = Void.class)), headers = {@Header(name = HttpHeaders.LOCATION, description = "Uri to created account")})
    @ApiResponse(responseCode = "400", description = "Request body failed validation", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ValidationProblemDetailsDto.class)))
    @ApiResponse(responseCode = "401", description = "User is not authenticated", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "403", description = "User does not have roles required to preform this action", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "409", description = "Account with given email already exists", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "409", description = "Account with given email already exists", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @PreAuthorize("hasAnyRole('ADMIN')")
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> createAccountWithRoles(@RequestBody @Valid AccountCreateWithRolesDTO accountCreateWithRolesDTO);


    @Operation(
            summary = "Find all accounts",
            description = "Retrieves list of all accounts"
    )
    @ApiResponse(responseCode = "200", description = "Accounts list", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = AccountOutputDTO[].class)))
    @ApiResponse(responseCode = "401", description = "User is not authenticated", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "403", description = "User does not have roles required to preform this action", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @PreAuthorize("hasAnyRole('ADMIN')")
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<List<AccountOutputDTO>> findAll(@RequestParam(value = "email", required = false) String email,
                                                   @RequestParam(value = "role", required = false) RoleName roleName);


    @Operation(
            summary = "Find account",
            description = "Retrieves account with given id"
    )
    @ApiResponse(responseCode = "200", description = "Account", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = AccountOutputDTO.class)), headers = {@Header(name = HttpHeaders.ETAG, description = "Signature of fields that should not be changed")})
    @ApiResponse(responseCode = "401", description = "User is not authenticated", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "403", description = "User does not have roles required to preform this action", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @PreAuthorize("hasAnyRole('ADMIN')")
    @GetMapping(path = "{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<AccountOutputDTO> findById(@PathVariable UUID id);


    @Operation(
            summary = "Find self account",
            description = "Retrieves account for currently authenticated user"
    )
    @ApiResponse(responseCode = "200", description = "Account", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = AccountOutputDTO.class)), headers = {@Header(name = HttpHeaders.ETAG, description = "Signature of fields that should not be changed")})
    @ApiResponse(responseCode = "401", description = "User is not authenticated", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @PreAuthorize("isAuthenticated()")
    @GetMapping(path = "self", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<AccountOutputSelfDTO> findSelf();

    @Operation(
            summary = "Find self login attempts",
            description = "Retrieves list of login attempts for currently authenticated user"
    )
    @ApiResponse(responseCode = "200", description = "Login attempts", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = LoginAttemptDTO[].class)))
    @ApiResponse(responseCode = "401", description = "User is not authenticated", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "404", description = "Account not found", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @PreAuthorize("isAuthenticated()")
    @GetMapping(path = "/self/login-attempts", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<List<LoginAttemptDTO>> findSelfLoginAttempts();

    @Operation(
            summary = "Find self attributes",
            description = "Retrieves list of attributes for currently authenticated user"
    )
    @ApiResponse(responseCode = "200", description = "Attributes", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = AccountAttributeDTO[].class)))
    @ApiResponse(responseCode = "401", description = "User is not authenticated", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @PreAuthorize("isAuthenticated()")
    @GetMapping(path = "/self/attribute", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<List<AccountAttributeDTO>> findSelfAttributes();

    @Operation(
            summary = "Find login attempts for account",
            description = "Retrieves list of login attempts for account with given id"
    )
    @ApiResponse(responseCode = "200", description = "Login attempts", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = LoginAttemptDTO[].class)))
    @ApiResponse(responseCode = "401", description = "User is not authenticated", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "403", description = "User does not have roles required to preform this action", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @PreAuthorize("hasAnyRole('ADMIN')")
    @GetMapping(path = "/{id}/login-attempts", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<List<LoginAttemptDTO>> findLoginAttempts(@PathVariable UUID id);

    @Operation(
            summary = "Update self account data",
            description = "Updates account data for currently authenticated user"
    )
    @ApiResponse(responseCode = "200", description = "Account", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = AccountOutputSelfDTO.class)))
    @ApiResponse(responseCode = "401", description = "User is not authenticated", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "412", description = "Fields that should not be changed were changed", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "409", description = "Account updated by other request", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "404", description = "Account not found", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @PreAuthorize("isAuthenticated()")
    @PatchMapping(path = "self", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<AccountOutputSelfDTO> updateSelfAccountData(@RequestHeader(HttpHeaders.IF_MATCH) String ifMatch,
                                                           @RequestBody @Valid AccountUpdateSelfInfoDTO accountUpdateSelfInfoDTO);

    @Operation(
            summary = "Update self account language",
            description = "Updates account language for currently authenticated user"
    )
    @ApiResponse(responseCode = "200", description = "Account", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = AccountOutputSelfDTO.class)))
    @ApiResponse(responseCode = "401", description = "User is not authenticated", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @ApiResponse(responseCode = "404", description = "Account not found", content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)))
    @PreAuthorize("isAuthenticated()")
    @PostMapping(path = "self/language")
    ResponseEntity<AccountOutputSelfDTO> changeLanguage(@RequestBody @Valid AccountUpdateLanguageDTO accountUpdateLanguageDTO);

    @Operation(
            summary = "Update any account data by admin",
            description = "Allows an admin to update any account's data. Requires 'ADMIN' role."
    )
    @ApiResponse(responseCode = "200", description = "Account data updated successfully", content = { @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = AccountOutputDTO.class))})
    @ApiResponse(responseCode = "400", description = "Request body failed validation", content = { @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ValidationProblemDetailsDto.class))})
    @ApiResponse(responseCode = "401", description = "Unauthorized, the user is not authenticated or does not have the required role", content = { @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class))})
    @ApiResponse(responseCode = "403", description = "Forbidden, the user does not have permission to perform this action", content = { @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class))})
    @ApiResponse(responseCode = "404", description = "Account not found, the specified account does not exist", content = { @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class))})
    @ApiResponse(responseCode = "409", description = "Optimistic lock exception, the account data in the database has been modified since it was last read", content = { @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class))})
    @ApiResponse(responseCode = "412", description = "Precondition failed, the account request data was modified", content = { @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class))})
    @PreAuthorize("hasAnyRole('ADMIN')")
    @PatchMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<AccountOutputDTO> updateAnyAccountData(@RequestHeader(HttpHeaders.IF_MATCH) String ifMatch,
                                                          @RequestBody @Valid AccountUpdateInfoDTO accountUpdateInfoDTO);

    @Operation(
            summary = "Request email update for authenticated user",
            description = "Allows an authenticated user to request an email update. Generates a token for email verification and sends it to the new email address. Requires authentication."
    )
    @ApiResponse(responseCode = "200", description = "Email update request successful, no content returned")
    @ApiResponse(responseCode = "400", description = "Request body failed validation", content = { @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ValidationProblemDetailsDto.class))})
    @ApiResponse(responseCode = "400", description = "Account is blocked", content = { @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class))})
    @ApiResponse(responseCode = "401", description = "Unauthorized, the user is not authenticated or does not have the required role", content = { @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class))})
    @ApiResponse(responseCode = "404", description = "Account not found, the specified account does not exist", content = { @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class))})
    @ApiResponse(responseCode = "409", description = "Account is not verified", content = { @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class))})
    @ApiResponse(responseCode = "409", description = "Account is inactive", content = { @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)) })
    @ApiResponse(responseCode = "409", description = "Email already exists", content = { @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class))})
    @ApiResponse(responseCode = "409", description = "Optimistic lock exception, the account data in the database has been modified since it was last read", content = { @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class))})
    @PreAuthorize("isAuthenticated()")
    @PostMapping(path = "self/request-email-update", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> requestEmailUpdate(@RequestBody @Valid AccountUpdateEmailDTO accountUpdateEmailDTO);

    @Operation(
            summary = "Update email for authenticated user",
            description = "Allows user to update their email using a token. The token must be valid and not expired. Generates a new token for email reverification and sends it to the old email address. Anyone with a valid token can perform this action"
    )
    @ApiResponse(responseCode = "200", description = "Email updated successfully, no content returned")
    @ApiResponse(responseCode = "400", description = "Account is blocked", content = { @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class))})
    @ApiResponse(responseCode = "400", description = "Token is expired", content = { @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class))})
    @ApiResponse(responseCode = "404", description = "Token not found", content = { @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class))})
    @ApiResponse(responseCode = "409", description = "Account is not verified", content = { @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class))})
    @ApiResponse(responseCode = "409", description = "Account is inactive", content = { @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class)) })
    @ApiResponse(responseCode = "409", description = "Email already exists", content = { @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class))})
    @ApiResponse(responseCode = "409", description = "Optimistic lock exception, the account data in the database has been modified since it was last read", content = { @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class))})
    @PreAuthorize("permitAll()")
    @PatchMapping(path = "update-email", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> updateEmail(@RequestParam(value = "tokenId", required = true) String tokenId);

    @Operation(
            summary = "Revoke email update request",
            description = "Allows user to revoke an email update request using a token. The token must be valid and not expired. Anyone with a valid token can perform this action"
    )
    @ApiResponse(responseCode = "200", description = "Email update request revoked successfully, no content returned")
    @ApiResponse(responseCode = "400", description = "Token is expired", content = { @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class))})
    @ApiResponse(responseCode = "404", description = "Token not found", content = { @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class))})
    @ApiResponse(responseCode = "409", description = "Email already exists", content = { @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class))})
    @ApiResponse(responseCode = "409", description = "Optimistic lock exception, the account data in the database has been modified since it was last read", content = { @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class))})
    @PreAuthorize("permitAll()")
    @PatchMapping(path = "revoke-email-update", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> revokeEmailUpdate(@RequestParam(value = "tokenId", required = true) String tokenId);

    @Operation(
            summary = "Update email by admin",
            description = "Allows an admin to update the email of any account. Requires 'ADMIN' role."
    )
    @ApiResponse(responseCode = "200", description = "Email updated successfully, no content returned")
    @ApiResponse(responseCode = "400", description = "Request body failed validation", content = { @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ValidationProblemDetailsDto.class))})
    @ApiResponse(responseCode = "401", description = "Unauthorized, the user is not authenticated or does not have the required role", content = { @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class))})
    @ApiResponse(responseCode = "403", description = "Forbidden, the user does not have permission to perform this action", content = { @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class))})
    @ApiResponse(responseCode = "404", description = "Account not found, the specified account does not exist", content = { @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class))})
    @ApiResponse(responseCode = "409", description = "Email already exists", content = { @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class))})
    @ApiResponse(responseCode = "409", description = "Optimistic lock exception, the account data in the database has been modified since it was last read", content = { @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class))})
    @PreAuthorize("hasAnyRole('ADMIN')")
    @PatchMapping(path = "{id}/update-email", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> updateEmailByAdmin(@PathVariable UUID id, @RequestBody @Valid AccountUpdateEmailDTO accountUpdateEmailDTO);

    @Operation(
            summary = "Request password reset",
            description = "Allows an anonymous user to request a password reset for an account. Sends a reset token to the account's email address."
    )
    @ApiResponse(responseCode = "200", description = "Password reset request successful, no content returned")
    @ApiResponse(responseCode = "400", description = "Account is blocked", content = { @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class))})
    @ApiResponse(responseCode = "404", description = "Account not found, the specified account does not exist", content = { @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class))})
    @ApiResponse(responseCode = "409", description = "Account is inactive", content = { @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class))})
    @ApiResponse(responseCode = "409", description = "Account is not verified", content = { @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class))})
    @PreAuthorize("isAnonymous()")
    @PostMapping(path = "{login}/reset-password", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> requestPasswordReset(@PathVariable String login);

    @Operation(
            summary = "Block an account",
            description = "Allows an admin to block an account. Requires 'ADMIN' role."
    )
    @ApiResponse(responseCode = "200", description = "Account blocked successfully, no content returned")
    @ApiResponse(responseCode = "401", description = "Unauthorized, the user is not authenticated or does not have the required role", content = { @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class))})
    @ApiResponse(responseCode = "403", description = "Forbidden, the user does not have permission to perform this action", content = { @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class))})
    @ApiResponse(responseCode = "404", description = "Account not found, the specified account does not exist", content = { @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class))})
    @ApiResponse(responseCode = "409", description = "Optimistic lock exception, the account data in the database has been modified since it was last read", content = { @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class))})
    @PreAuthorize("hasAnyRole('ADMIN')")
    @PutMapping(path = "{id}/block", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> blockAccount(@PathVariable UUID id);

    @Operation(
            summary = "Verify email using token",
            description = "Allows an anonymous user to verify their email using a token. The token must be valid and not expired."
    )
    @ApiResponse(responseCode = "200", description = "Email verified successfully, no content returned")
    @ApiResponse(responseCode = "400", description = "Token is already used", content = { @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class))})
    @ApiResponse(responseCode = "400", description = "Token is expired", content = { @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class))})
    @ApiResponse(responseCode = "404", description = "Token not found", content = { @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class))})
    @ApiResponse(responseCode = "409", description = "Optimistic lock exception, the account data in the database has been modified since it was last read", content = { @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class))})
    @PreAuthorize("isAnonymous()")
    @PostMapping(path = "verify-email", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> verifyEmail(@RequestParam(value = "tokenId", required = true) String tokenId);

    @Operation(
            summary = "Enable two-factor authentication for self",
            description = "Allows an authenticated user to enable two-factor authentication for their account. Requires authentication."
    )
    @ApiResponse(responseCode = "200", description = "Two-factor authentication enabled successfully, no content returned")
    @ApiResponse(responseCode = "401", description = "Unauthorized, the user is not authenticated or does not have the required role", content = { @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class))})
    @ApiResponse(responseCode = "404", description = "Account not found, the specified account does not exist", content = { @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class))})
    @ApiResponse(responseCode = "409", description = "Optimistic lock exception, the account data in the database has been modified since it was last read", content = { @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class))})
    @PreAuthorize("isAuthenticated()")
    @PostMapping(path = "self/enable-2fa", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> enable2fa();

    @Operation(
            summary = "Disable two-factor authentication for self",
            description = "Allows an authenticated user to disable two-factor authentication for their account. Requires authentication."
    )
    @ApiResponse(responseCode = "200", description = "Two-factor authentication disabled successfully, no content returned")
    @ApiResponse(responseCode = "401", description = "Unauthorized, the user is not authenticated or does not have the required role", content = { @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class))})
    @ApiResponse(responseCode = "404", description = "Account not found, the specified account does not exist", content = { @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class))})
    @ApiResponse(responseCode = "409", description = "Optimistic lock exception, the account data in the database has been modified since it was last read", content = { @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class))})
    @PreAuthorize("isAuthenticated()")
    @PostMapping(path = "self/disable-2fa", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> disable2fa();

    @PreAuthorize("hasAnyRole('ADMIN')")
    @DeleteMapping(path = "{id}/block", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> unblockAccount(@PathVariable UUID id);

    @PreAuthorize("isAnonymous()")
    @PostMapping(path = "reset-password", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> resetPassword(@RequestBody @Valid AccountUpdatePasswordDTO accountUpdatePasswordDTO);

    @PreAuthorize("hasAnyRole('ADMIN')")
    @PostMapping(path = "{id}/change-password", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> changePassword(@PathVariable UUID id, @RequestBody @Valid AccountChangePasswordByAdminDTO accountUpdatePasswordDTO);

    @PreAuthorize("isAuthenticated()")
    @PostMapping(path = "self/change-password", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> changeSelfPassword(@RequestBody @Valid AccountChangeSelfPasswordDTO accountChangeSelfPasswordDTO);

    @PreAuthorize("hasAnyRole('ADMIN')")
    @PostMapping(path = "{id}/add-role", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<AccountOutputDTO> addRoleToAccount(@PathVariable UUID id, @RequestParam RoleName roleName);

    @PreAuthorize("hasAnyRole('ADMIN')")
    @PostMapping(path = "{id}/remove-role", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<AccountOutputDTO> removeRoleFromAccount(@PathVariable UUID id, @RequestParam RoleName roleName);

    @PreAuthorize("permitAll()")
    @GetMapping(path = "locations", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<List<LocationOutputDTO>> findAllLocations();

    @PreAuthorize("isAuthenticated()")
    @PostMapping(path = "log/role-change/{role}", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> logRoleChange(@PathVariable RoleName role);

    @PreAuthorize("isAuthenticated()")
    @PostMapping(path = "/self/attribute")
    ResponseEntity<Void> updateSelfAttribute(@RequestBody @Valid AccountAttributeDTO accountAttributeDTO);

    @PreAuthorize("isAnonymous()")
    @DeleteMapping(path = "inactivity-block", produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> unblockAfterInactivity(@RequestParam String tokenId);
}
