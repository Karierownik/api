package pl.lodz.p.it.ssbd2025.ssbd01.entities.moop;

import java.util.UUID;

public interface TechnologyTreeProjection {
    UUID getDomainId();

    String getDomainName();

    String getDomainDescription();

    UUID getSpecializationId();

    String getSpecializationName();

    String getSpecializationDescription();

    UUID getTechnologyId();

    String getTechnologyDescription();

    Integer getTechnologyJobOfferCount();

    String getTechnologyImageUrl();

    String getTechnologyName();
}
