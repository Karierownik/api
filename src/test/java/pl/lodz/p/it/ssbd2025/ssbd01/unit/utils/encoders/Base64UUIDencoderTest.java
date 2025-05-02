package pl.lodz.p.it.ssbd2025.ssbd01.unit.utils.encoders;

import org.junit.jupiter.api.Test;
import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.badrequest.InvalidBase64UUIDStringException;
import pl.lodz.p.it.ssbd2025.ssbd01.utils.encoders.Base64UUIDencoder;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class Base64UUIDencoderTest {


    @Test
    void shouldEncodeToBase64StringTest() {
        UUID uuid = UUID.fromString("00000000-0000-0000-0000-000000000001");
        assertEquals("MDAwMDAwMDAtMDAwMC0wMDAwLTAwMDAtMDAwMDAwMDAwMDAx", Base64UUIDencoder.encode(uuid));
    }

    @Test
    void shouldDecodeFromBase64StringTest() {
        String encodedUUID = "MDAwMDAwMDAtMDAwMC0wMDAwLTAwMDAtMDAwMDAwMDAwMDAx";
        UUID expectedUUID = UUID.fromString("00000000-0000-0000-0000-000000000001");
        assertEquals(expectedUUID, Base64UUIDencoder.decode(encodedUUID));
    }

    @Test
    void shouldThrowWhenEncodedUUIDTooShortTest() {
        assertThrows(InvalidBase64UUIDStringException.class, () -> Base64UUIDencoder.decode("MDAwMDAwMDAtMDAwLTAwMDAtMDAwMDAwMDAwMDAx"));
    }

    @Test
    void shouldThrowWhenEncodedUUIDTooLongTest() {
        assertThrows(InvalidBase64UUIDStringException.class, () -> Base64UUIDencoder.decode("MDAwMDAwMDAtMDAwMC0wMsdfsdfDAwLTAwMDAtMDAwMDAwMDAwMDAx"));
    }

}