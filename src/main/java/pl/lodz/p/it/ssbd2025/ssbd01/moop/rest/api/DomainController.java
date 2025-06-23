package pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.extensions.Extension;
import io.swagger.v3.oas.annotations.extensions.ExtensionProperty;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.ProblemDetailsDto;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.domain.DomainOutputDTO;

import java.util.List;

import static pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ApplicationConsts.APPLICATION_CONTEXT;

@RequestMapping(APPLICATION_CONTEXT + "/domains")
public interface DomainController {

    //MOOP-19
    @Operation(
            summary = "MOOP.19 - Get all domains. Allowed roles: ANONYMOUS, CANDIDATE, MODERATOR, ADMIN"
    )
    @ApiResponse(
            responseCode = "200",
            description = "List of domains",
            content = @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = DomainOutputDTO[].class)
            )
    )
    @ApiResponse(
            responseCode = "204",
            description = "No domains found",
            content = @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema()
            )
    )
    @ApiResponse(
            responseCode = "400",
            description = "Invalid RSQL syntax",
            extensions = @Extension(
                    name = "i18n",
                    properties = @ExtensionProperty(
                            name = "key",
                            value = "rsql.invalid.request.exception"
                    )
            ),
            content = @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = ProblemDetailsDto.class)
            )
    )
    @ApiResponse(
            responseCode = "400",
            description = "Failed to parse RSQL query",
            extensions = @Extension(
                    name = "i18n",
                    properties = @ExtensionProperty(
                            name = "key",
                            value = "rsql.parse.exception"
                    )
            ),
            content = @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = ProblemDetailsDto.class)
            )
    )
    @ApiResponse(
            responseCode = "400",
            description = "Invalid property specified in RSQL condition",
            extensions = @Extension(
                    name = "i18n",
                    properties = @ExtensionProperty(
                            name = "key",
                            value = "rsql.invalid.property.specified.for.condition.exception"
                    )
            ),
            content = @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = ProblemDetailsDto.class)
            )
    )
    @PreAuthorize("permitAll()")
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<List<DomainOutputDTO>> getAllDomains(@RequestParam(required = false) String filter);
}
