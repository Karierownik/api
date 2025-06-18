package pl.lodz.p.it.ssbd2025.ssbd01.unit.utils.location;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.formatters.LocationFormatter;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class LocationFormatterSteps {

    private String inputLocationName;
    private String actualResult;

    @Given("the input location name {string}")
    public void the_input_location_name(String input) {
        this.inputLocationName = input;
    }

    @When("the location name is unified")
    public void the_location_name_is_unified() {
        this.actualResult = LocationFormatter.unifyLocationName(this.inputLocationName);
    }

    @Then("the result should be {string}")
    public void the_result_should_be(String expectedResult) {
        assertEquals(expectedResult, this.actualResult);
    }
}
