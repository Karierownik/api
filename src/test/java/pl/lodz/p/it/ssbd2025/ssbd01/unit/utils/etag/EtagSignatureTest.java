package pl.lodz.p.it.ssbd2025.ssbd01.unit.utils.etag;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import pl.lodz.p.it.ssbd2025.ssbd01.mok.rest.integration.PostgresContainer;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.etag.EtagSignature;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.etag.Etaggable;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
public class EtagSignatureTest extends PostgresContainer {

    public record ExampleDTO(

            @Etaggable String stringValue,
            @Etaggable int numberValue,
            @Etaggable boolean booleanValue

    ) implements EtagSignature {
    }

    public record ExampleDTO2(

            @Etaggable boolean booleanValue,
            @Etaggable String stringValue,
            @Etaggable int numberValue


    ) implements EtagSignature {
    }

    @Test
    void shouldSignEtagTest() {
        ExampleDTO example = new ExampleDTO(
                "example",
                42,
                true
        );

        ExampleDTO2 example2 = new ExampleDTO2(
                true,
                "example",
                42

        );

        assertEquals(example.obtainEtag(), example2.obtainEtag());


    }

}
