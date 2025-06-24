package pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.extensions.Extension;
import io.swagger.v3.oas.annotations.extensions.ExtensionProperty;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.ProblemDetailsDto;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.ValidationProblemDetailsDto;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.profile.ProfileCreateDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.profile.ProfileOutputDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.profile.ProfileUpdateDTO;

import static pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ApplicationConsts.APPLICATION_CONTEXT;

@RequestMapping(APPLICATION_CONTEXT + "/profiles")
public interface ProfileController {

    //MOOP-1
    @Operation(
            summary = "MOOP.1 - Create new profile. Allowed roles: CANDIDATE"
    )
    @ApiResponse(
            responseCode = "201",
            description = "Profile created successfully",
            content = {
                    @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema()
                    )
            },
            headers = @Header(
                    name = HttpHeaders.LOCATION,
                    description = "Location of the created profile",
                    schema = @Schema(type = "string", format = "uri")
            )
    )
    @ApiResponse(
            responseCode = "401",
            description = "Unauthorized the user is not authenticated",
            content = {
                    @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetailsDto.class),
                            extensions = {
                                    @Extension(
                                            name = "i18n",
                                            properties = {
                                                    @ExtensionProperty(name = "key", value = "unauthorized")
                                            }
                                    )
                            }
                    )
            }
    )
    @ApiResponse(
            responseCode = "403",
            description = "Unauthorized the user does not have the required role",
            content = {
                    @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetailsDto.class),
                            extensions = {
                                    @Extension(
                                            name = "i18n",
                                            properties = {
                                                    @ExtensionProperty(name = "key", value = "access.denied.exception")
                                            }
                                    )
                            }
                    )
            }
    )
    @ApiResponse(
            responseCode = "400",
            description = "Request body failed validation",
            content = {
                    @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ValidationProblemDetailsDto.class)
                    )
            }
    )
    @ApiResponse(
            responseCode = "404",
            description = "Account for which the profile was the be created does not exist",
            content = {
                    @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetailsDto.class),
                            extensions = {
                                    @Extension(
                                            name = "i18n",
                                            properties = {
                                                    @ExtensionProperty(name = "key", value = "profile.account.not.found.exception")
                                            }
                                    )
                            }
                    )
            }
    )
    @ApiResponse(
            responseCode = "404",
            description = "Specified location does not exist",
            content = {
                    @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetailsDto.class),
                            extensions = {
                                    @Extension(
                                            name = "i18n",
                                            properties = {
                                                    @ExtensionProperty(name = "key", value = "location.not.found.exception")
                                            }
                                    )
                            }
                    )
            }
    )
    @ApiResponse(
            responseCode = "404",
            description = "Specified technology does not exist",
            content = {
                    @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetailsDto.class),
                            extensions = {
                                    @Extension(
                                            name = "i18n",
                                            properties = {
                                                    @ExtensionProperty(name = "key", value = "technology.not.found.exception")
                                            }
                                    )
                            }
                    )
            }
    )
    @ApiResponse(
            responseCode = "409",
            description = "Profile is already created",
            content = {
                    @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetailsDto.class),
                            extensions = {
                                    @Extension(
                                            name = "i18n",
                                            properties = {
                                                    @ExtensionProperty(name = "key", value = "profile.already.exist.exception")
                                            }
                                    )
                            }
                    )
            }
    )
    @PreAuthorize("hasAnyRole('CANDIDATE')")
    @PostMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Void> createProfile(@AuthenticationPrincipal String login, @RequestBody ProfileCreateDTO profileCreateDTO);

    //MOOP-2
    @Operation(
            summary = "MOOP.2 - Find self profile. Allowed roles: CANDIDATE"
    )
    @ApiResponse(responseCode = "200", description = "Profile found successfully", content = {@Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProfileOutputDTO.class))})
    @ApiResponse(responseCode = "401", description = "Unauthorized, the user is not authenticated", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "unauthorized")), content = {@Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class))})
    @ApiResponse(responseCode = "403", description = "Forbidden, the user does not have the required role to perform this action", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "access.denied.exception")), content = {@Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class))})
    @ApiResponse(responseCode = "404", description = "Profile not found", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "profile.not.found.exception")), content = {@Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class))})
    @PreAuthorize("hasAnyRole('CANDIDATE')")
    @GetMapping(path = "/self",produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<ProfileOutputDTO> findSelfProfile(@AuthenticationPrincipal String login);


    //MOOP-3
    @Operation(
            summary = "MOOP.3 - Update profile. Allowed roles: CANDIDATE"
    )
    @ApiResponse(responseCode = "200", description = "Profile updated successfully", content = { @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProfileOutputDTO.class))})
    @ApiResponse(responseCode = "400", description = "Request body failed validation", content = { @Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ValidationProblemDetailsDto.class))})
    @ApiResponse(responseCode = "401", description = "Unauthorized, the user is not authenticated", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "unauthorized")), content = {@Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class))})
    @ApiResponse(responseCode = "403", description = "Forbidden, the user does not have the required role to perform this action", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "access.denied.exception")), content = {@Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class))})
    @ApiResponse(responseCode = "404", description = "Profile not found", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "profile.not.found.exception")), content = {@Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class))})
    @ApiResponse(responseCode = "404", description = "Technology not found", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "technology.not.found.exception")), content = {@Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class))})
    @ApiResponse(responseCode = "404", description = "Location not found", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "location.not.found.exception")), content = {@Content(mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class))})
    @ApiResponse(responseCode = "409", description = "Optimistic lock exception, the profile data in the database has been modified since it was last read", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "optimistic.lock.exception")), content = {@Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class))})
    @ApiResponse(responseCode = "412", description = "Precondition failed, the profile request data was modified", extensions = @Extension(name = "i18n", properties = @ExtensionProperty(name = "key", value = "exception.precondition.failed")), content = {@Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = @Schema(implementation = ProblemDetailsDto.class))})
    @PreAuthorize("hasAnyRole('CANDIDATE')")
    @PutMapping(produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<ProfileOutputDTO> updateProfile(
            @AuthenticationPrincipal String login,
            @RequestHeader(HttpHeaders.IF_MATCH) String ifMatch,
            @RequestBody @Valid ProfileUpdateDTO profileUpdateDTO
    );
}
