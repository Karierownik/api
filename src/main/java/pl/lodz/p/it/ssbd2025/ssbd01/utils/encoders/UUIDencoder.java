package pl.lodz.p.it.ssbd2025.ssbd01.utils.encoders;

import java.util.UUID;

public interface UUIDencoder {
    String encode(UUID uuid);

    UUID decode(String uuid);
}
