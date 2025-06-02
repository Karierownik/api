package pl.lodz.p.it.ssbd2025.ssbd01.integration.mok.rest.account;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import pl.lodz.p.it.ssbd2025.ssbd01.dto.mok.AccountAttributeDTO;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.AccountAttribute;

import java.util.List;

class AccountAttributeTest extends AccountIntegrationTestBase {

    @Test
    void shouldSetAttributeTest() {
        AccountAttributeDTO dto = new AccountAttributeDTO("page_size", "4");
        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .body(dto)
                .post(BASE_URI + "/self/attribute")
                .then()
                .statusCode(HttpStatus.NO_CONTENT.value());

        AccountAttribute setAttribute = testService.findByAttributeName(admin.getLogin(), "page_size");
        Assertions.assertNotNull(setAttribute);
        Assertions.assertEquals("4", setAttribute.getValue());
    }

    @Test
    void shouldNotSetAttribute_NoAttributeFoundTest() {
        AccountAttributeDTO dto = new AccountAttributeDTO("wasder", "4");
        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .body(dto)
                .post(BASE_URI + "/self/attribute")
                .then()
                .statusCode(HttpStatus.NOT_FOUND.value());
    }

    @Test
    void shouldNotSetAttribute_NoAuthTest() {
        AccountAttributeDTO dto = new AccountAttributeDTO("page_size", "4");
        RestAssured.given()
                .contentType(ContentType.JSON)
                .body(dto)
                .post(BASE_URI + "/self/attribute")
                .then()
                .statusCode(HttpStatus.UNAUTHORIZED.value());

    }

    @Test
    void shouldNotSetAttribute_BlankNameTest() {
        AccountAttributeDTO dto = new AccountAttributeDTO("              ", "4");
        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .body(dto)
                .post(BASE_URI + "/self/attribute")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value());

    }

    @Test
    void shouldNotSetAttribute_BlankValueTest() {
        AccountAttributeDTO dto = new AccountAttributeDTO("page_size", "                  ");
        RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .contentType(ContentType.JSON)
                .body(dto)
                .post(BASE_URI + "/self/attribute")
                .then()
                .statusCode(HttpStatus.BAD_REQUEST.value());

    }

    @Test
    void shouldFindAllSelfAttributesTest() {
        String attributeName1 = "page_size";
        String attributeValue1 = "4";
        String attributeName2 = "sort_by";
        String attributeValue2 = "someField";


        AccountAttributeDTO dto = new AccountAttributeDTO(attributeName1, attributeValue1);
        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .body(dto)
                .post(BASE_URI + "/self/attribute")
                .then()
                .statusCode(HttpStatus.NO_CONTENT.value());

        dto = new AccountAttributeDTO(attributeName2, attributeValue2);
        RestAssured.given()
                .contentType(ContentType.JSON)
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .body(dto)
                .post(BASE_URI + "/self/attribute")
                .then()
                .statusCode(HttpStatus.NO_CONTENT.value());


        List<AccountAttributeDTO> attributes = RestAssured.given()
                .cookie(adminAuthCookie.getName(), adminAuthCookie.getValue())
                .get(BASE_URI + "/self/attribute")
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .body()
                .jsonPath()
                .getList(".", AccountAttributeDTO.class);


        Assertions.assertEquals(2, attributes.size());
        Assertions.assertTrue(attributes.stream().anyMatch(attr -> attr.value().equals(attributeValue1)));
        Assertions.assertTrue(attributes.stream().anyMatch(attr -> attr.value().equals(attributeValue2)));

    }

    @Test
    void shouldNotFindAllSelfAttributes_NoAuthTest() {
        RestAssured.given()
                .get(BASE_URI + "/self/attribute")
                .then()
                .statusCode(HttpStatus.UNAUTHORIZED.value());
    }


}