package pl.lodz.p.it.ssbd2025.ssbd01.unit.utils;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.formatters.LocationFormatter;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LocationFormatterTest {

    @ParameterizedTest
    @CsvSource({
            "test, Test",
            "test test, Test Test",
            "TEST, Test",
            "TEST TEST, Test Test",
            "test-test, Test-Test",
            "'',''"
    })
    void locationFormatterTest(String input, String expected) {
        String result = LocationFormatter.unifyLocationName(input);
        assertEquals(expected, result);
    }
}
