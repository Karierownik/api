package pl.lodz.p.it.ssbd2025.ssbd01.integration.moop.rest.tree;

import io.restassured.RestAssured;
import io.restassured.common.mapper.TypeRef;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.moop.tree.TreeDomainDTO;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class TreeFetchTest extends TreeIntegrationTestBase {

    @Test
    void shouldGetTree() {
        List<TreeDomainDTO> outputDTOList = RestAssured.given()
                .contentType(ContentType.JSON)
                .get(BASE_URI)
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .body().as(new TypeRef<>() {
                });
        assertEquals(domainList.size(), outputDTOList.size());
        TreeDomainDTO firstTreeDomainDTO = outputDTOList.stream()
                .filter(dto -> dto.id().equals(domainList.getFirst().getId()))
                .findFirst()
                .orElse(null);

        assertNotNull(firstTreeDomainDTO);
        assertEquals(domainList.getFirst().getName(), firstTreeDomainDTO.name());
        assertEquals(1, firstTreeDomainDTO.specialisations().size());
        assertEquals(technologyList.size(), firstTreeDomainDTO.specialisations().getFirst().technologies().size());
    }
}
