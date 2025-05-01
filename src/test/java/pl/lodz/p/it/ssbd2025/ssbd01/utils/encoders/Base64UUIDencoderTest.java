package pl.lodz.p.it.ssbd2025.ssbd01.utils.encoders;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class Base64UUIDencoderTest {

    Base64UUIDencoder encoder = new Base64UUIDencoder();

    @Test
    void encode() {
        UUID uuid = UUID.fromString("00000000-0000-0000-0000-000000000001");
        assertEquals("AAAAAAAAAAAAAAAAAAAAAQ", encoder.encode(uuid));
    }

    @Test
    void decode() {
        String encodedUUID = "AAAAAAAAAAAAAAAAAAAAAQ";
        UUID expectedUUID = UUID.fromString("00000000-0000-0000-0000-000000000001");
        assertEquals(expectedUUID, encoder.decode(encodedUUID));
    }
}