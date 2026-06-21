package com.serds.util;

import com.serds.model.Incident;
import com.serds.model.ResponderUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * Smart dispatch advisor.
 * Suggests which units to send based on incident type, location,
 * and optional description keyword analysis.
 * 
 */
public class DispatchAdvisor {

    /**
     * Returns a list of suggested units for an incident,
     * sorted by score (agency match + distance).
     */
    public static List<Suggestion> suggest(Incident incident, List<ResponderUnit> allUnits) {

        // Step 1: determine which agency types are needed
        List<String> needed = neededAgencies(incident);

        // Step 2: score each available unit
        List<Suggestion> suggestions = new ArrayList<>();
        for (ResponderUnit unit : allUnits) {
            if (!"AVAILABLE".equals(unit.getStatus())) continue;

            int score = 0;

            // Agency match gives highest score
            if (needed.contains(unit.getAgencyType())) {
                score += 60;
            }

            // Distance: closer = better (subtract up to 30 points)
            double km = unit.distanceTo(incident.getLatitude(), incident.getLongitude());
            int distPenalty = Math.min(30, (int) Math.round(km));
            score += (30 - distPenalty);

            // Same sub-city bonus
            if (unit.getSubCity() != null &&
                unit.getSubCity().equalsIgnoreCase(incident.getSubCity())) {
                score += 10;
            }

            suggestions.add(new Suggestion(unit, score, km,
                    needed.contains(unit.getAgencyType())));
        }

        // Step 3: sort by score descending
        suggestions.sort((a, b) -> b.score - a.score);
        return suggestions;
    }

    /**
     * Determines which agency types are needed for a given incident.
     * Uses incident type + description keyword analysis.
     */
    public static List<String> neededAgencies(Incident incident) {
        List<String> needed = new ArrayList<>();
        String type = incident.getIncidentType();
        String desc = incident.getDescription() != null
                      ? incident.getDescription().toLowerCase() : "";

        if ("MEDICAL".equals(type)) {
            needed.add("AMBULANCE");

        } else if ("FIRE".equals(type)) {
            needed.add("FIRE");
            // If description mentions injury, also send ambulance
            if (desc.contains("injur") || desc.contains("burn") || desc.contains("wound")) {
                needed.add("AMBULANCE");
            }

        } else if ("ACCIDENT".equals(type)) {
            needed.add("AMBULANCE");
            needed.add("POLICE");
            // If description mentions fire or explosion
            if (desc.contains("fire") || desc.contains("explo") || desc.contains("gas")) {
                needed.add("FIRE");
            }

        } else if ("FLOOD".equals(type) || "EARTHQUAKE".equals(type)) {
            needed.add("FIRE");
            needed.add("AMBULANCE");

        } else if ("CRIME".equals(type)) {
            needed.add("POLICE");
            if (desc.contains("injur") || desc.contains("shot") || desc.contains("stab")) {
                needed.add("AMBULANCE");
            }

        } else if ("GAS_LEAK".equals(type) || "CHEMICAL".equals(type)) {
            needed.add("FIRE");
            needed.add("AMBULANCE");

        } else {
            // OTHER — use description keywords
            if (desc.contains("fire") || desc.contains("smoke")) needed.add("FIRE");
            if (desc.contains("injur") || desc.contains("blood") ||
                desc.contains("medical") || desc.contains("sick")) needed.add("AMBULANCE");
            if (desc.contains("crime") || desc.contains("theft") ||
                desc.contains("attack")) needed.add("POLICE");
            if (needed.isEmpty()) needed.add("AMBULANCE"); // default
        }

        return needed;
    }

    /** Holds one suggestion result */
    public static class Suggestion {
        public final ResponderUnit unit;
        public final int           score;
        public final double        distanceKm;
        public final boolean       agencyMatch;

        public Suggestion(ResponderUnit unit, int score,
                          double distanceKm, boolean agencyMatch) {
            this.unit        = unit;
            this.score       = score;
            this.distanceKm  = distanceKm;
            this.agencyMatch = agencyMatch;
        }

        @Override
        public String toString() {
            return String.format("[%s] %s — %.1f km (score: %d)",
                    unit.getAgencyType(), unit.getUnitName(), distanceKm, score);
        }
    }
}
