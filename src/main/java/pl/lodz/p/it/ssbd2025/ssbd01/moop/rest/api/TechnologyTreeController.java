package pl.lodz.p.it.ssbd2025.ssbd01.moop.rest.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.tree.TreeDomainDTO;

import java.util.List;

import static pl.lodz.p.it.ssbd2025.ssbd01.utils.consts.ApplicationConsts.APPLICATION_CONTEXT;

@RequestMapping(APPLICATION_CONTEXT + "/tree")
public interface TechnologyTreeController {

    @Operation(
            summary = "Get technology tree",
            description = "Retrieves the entire technology tree, showing the hierarchy of domains, specialisations, and technologies. Accessible to all users."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Technology tree retrieved successfully.",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE, array = @ArraySchema(schema = @Schema(implementation = TreeDomainDTO.class)))
    )
    @PreAuthorize("permitAll()")
    @GetMapping()
    ResponseEntity<List<TreeDomainDTO>> getTree();

}
