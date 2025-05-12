package pl.lodz.p.it.ssbd2025.ssbd01.utils.encoders;

import pl.lodz.p.it.ssbd2025.ssbd01.exceptions.badrequest.InvalidBase64UUIDStringException;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.UUID;

public abstract class Base64UUIDencoder {
    private Base64UUIDencoder() {
        throw new IllegalStateException("Utility class");
    }

    public static String encode(UUID uuid) {
        return Base64.getUrlEncoder().encodeToString(uuid.toString().getBytes());
    }

    public static UUID decode(String encodedUUID) {
        try {
            byte[] decodedToken = Base64.getUrlDecoder().decode(encodedUUID.getBytes(StandardCharsets.UTF_8));
            return UUID.fromString(new String(decodedToken));
        } catch (IllegalArgumentException e) {
            throw new InvalidBase64UUIDStringException();
        }
    }
}
