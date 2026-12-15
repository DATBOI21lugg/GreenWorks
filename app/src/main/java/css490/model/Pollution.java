package css490.model;

import java.util.List;

/**
 * Pollution settings and simulation. Edit the constants below to balance the
 * game.
 */
public final class Pollution {
    // Air quality is measured in points. All rates below are points per second.
    public static final double MAX_POLLUTION = 100;
    public static final double CLEAN_AIR_LIMIT = 35;
    public static final double NATURAL_RECOVERY_PER_SECOND = 0.8;

    // Every placed machine runs continuously in the current building prototype.
    public static final double RECYCLER_EMISSIONS = 1.4;
    public static final double SMELTER_EMISSIONS = 2.2;
    public static final double PULPER_EMISSIONS = 1.2;
    public static final double MILL_EMISSIONS = 1.8;
    public static final double SCRUBBER_CLEANUP = 4.5;

    // Fines are checked every ten simulation seconds, only ABOVE the threshold.
    // Cash uses whole dollars, so each fine is rounded up to a whole dollar.
    public static final double FINE_THRESHOLD = 60;
    public static final int FINE_INTERVAL_SECONDS = 10;
    public static final int BASE_FINE = 25;
    public static final double FINE_PER_EXCESS_POINT = 0.5;

    private double level;
    private double pendingSeconds;
    private int secondsSinceFineCheck;
    private int totalFines;

    public double level() {
        return level;
    }

    public int totalFines() {
        return totalFines;
    }

    public int secondsUntilFineCheck() {
        return FINE_INTERVAL_SECONDS - secondsSinceFineCheck;
    }

    /** Positive values pollute the air. Negative values clean it. */
    public static double rateFor(BuildingType type) {
        switch (type) {
            case RECYCLER:
                return RECYCLER_EMISSIONS;
            case SMELTER:
                return SMELTER_EMISSIONS;
            case PULPER:
                return PULPER_EMISSIONS;
            case MILL:
                return MILL_EMISSIONS;
            case SCRUBBER:
                return -SCRUBBER_CLEANUP;
            default:
                return 0;
        }
    }

    public static double upgradedRateFor(BuildingType type) {
        return rateFor(type) * type.upgradedPollutionMultiplier;
    }

    /** Uses the upgrade state of this particular placed machine. */
    public static double rateFor(Building building) {
        if (building.upgraded()) {
            return upgradedRateFor(building.type);
        }
        return rateFor(building.type);
    }

    public double netRate(List<Building> buildings) {
        double rate = -NATURAL_RECOVERY_PER_SECOND;
        for (Building building : buildings) {
            rate += rateFor(building);
        }
        return rate;
    }

    /**
     * Returns the new fines to deduct from cash. Updates once per simulated second.
     */
    public int update(float seconds, List<Building> buildings) {
        if (!Float.isFinite(seconds) || seconds <= 0) {
            return 0;
        }
        // Keep partial seconds so the simulation does not depend on frame rate.
        pendingSeconds += seconds;
        int newFines = 0;
        double rate = netRate(buildings);
        while (pendingSeconds >= 1) {
            pendingSeconds -= 1;
            level = level + rate;
            if (level < 0) {
                level = 0;
            }
            if (level > MAX_POLLUTION) {
                level = MAX_POLLUTION;
            }
            secondsSinceFineCheck++;
            if (secondsSinceFineCheck >= FINE_INTERVAL_SECONDS) {
                secondsSinceFineCheck = 0;
                if (level > FINE_THRESHOLD) {
                    double excessPollution = level - FINE_THRESHOLD;
                    double extraFine = excessPollution * FINE_PER_EXCESS_POINT;
                    int fine = (int) Math.ceil(BASE_FINE + extraFine);
                    newFines += fine;
                    totalFines += fine;
                }
            }
        }
        return newFines;
    }
}
