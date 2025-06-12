package pl.lodz.p.it.ssbd2025.ssbd01.moop.service.matching.model;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.NotNull;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.mok.Location;
import pl.lodz.p.it.ssbd2025.ssbd01.entities.moop.*;

import java.util.Set;

@Setter
@Getter
@EqualsAndHashCode
public class JobOfferWithMatchScore implements Comparable<JobOfferWithMatchScore> {
    private JobOffer jobOffer;
    private int matchScore;

    public JobOfferWithMatchScore(JobOffer jobOffer, Profile profile) {
        this.jobOffer = jobOffer;
        matchScore = calculateMatchScore(jobOffer, profile);
    }

    public int calculateMatchScore(JobOffer jobOffer, Profile profile) {
        int criteriaMatchScore = calculateCriteriaMatchScore(profile, jobOffer);
        int technologyMatchScore = calculateTechnologyMatchScore(
                jobOffer.getTechnologies(),
                profile.getTechnologies()
        );

        return (criteriaMatchScore + technologyMatchScore) / 2;
    }

    private int calculateCriteriaMatchScore(Profile profile, JobOffer jobOffer) {
        int matchingCriteria =
                calculateLocationMatchScore(jobOffer.getLocation(), profile.getPreferredLocations())
                        + calculateEmploymentTypeMatchScore(jobOffer.getEmploymentType(), profile.getEmploymentType())
                        + calculateWorkModeMatchScore(jobOffer.getWorkMode(), profile.getPreferredWorkMode());
        return matchingCriteria / 3;
    }

    private int calculateTechnologyMatchScore(Set<Technology> requiredTech, Set<Technology> candidateTech) {
        if (requiredTech.isEmpty()) {
            return 0;
        }

        int matchingTech = 0;
        for (Technology tech : requiredTech) {
            if (candidateTech.contains(tech)) {
                matchingTech += 100;
            }
        }

        return matchingTech / requiredTech.size();
    }

    private int calculateWorkModeMatchScore(WorkMode requiredWorkMode, WorkMode candidateWorkMode) {
        if (candidateWorkMode == WorkMode.NO_PREFERENCE) {
            return 90;
        }
        if (requiredWorkMode == WorkMode.NO_PREFERENCE) {
            return 50;
        }
        if (requiredWorkMode == candidateWorkMode) {
            return 100;
        }
        return 0;
    }

    private int calculateEmploymentTypeMatchScore(EmploymentType requiredEmployment, EmploymentType candidateEmployment) {
        if (candidateEmployment == EmploymentType.NO_PREFERENCE) {
            return 90;
        }
        if (requiredEmployment == EmploymentType.NO_PREFERENCE) {
            return 50;
        }
        if (requiredEmployment == candidateEmployment) {
            return 100;
        }
        return 0;
    }

    private int calculateLocationMatchScore(Location requiredLocation, Set<Location> candidateLocations) {
        if (candidateLocations.isEmpty()) {
            return 90;
        }
        if (requiredLocation == null) {
            return 50;
        }
        if (candidateLocations.contains(requiredLocation)) {
            return 100;
        }
        return 0;
    }

    @Override
    public int compareTo(@NotNull JobOfferWithMatchScore o) {
        return Float.compare(this.matchScore, o.matchScore);
    }
}
