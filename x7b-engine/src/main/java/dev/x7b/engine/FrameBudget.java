package dev.x7b.engine;

public final class FrameBudget {
    private static final long LOWER_WAIT = 8_000_000_000L;
    private static final long RAISE_WAIT = 45_000_000_000L;
    private static final long TIMING_ONLY_RAISE_WAIT = 75_000_000_000L;
    private long lowerSince = -1;
    private long raiseSince = -1;
    private int limitedFps = 60;
    private int entityTier;

    public double entityDistanceScale() {
        switch (entityTier) {
            case 1: return 0.85;
            case 2: return 0.70;
            default: return 1.0;
        }
    }

    public void suspend() {
        lowerSince = -1;
        raiseSince = -1;
    }

    public int update(long now, int thermal, FrameTimes.Snapshot frames, int userLimit) {
        int requested = Math.max(10, userLimit);
        int maximum = Math.min(60, requested);
        if (thermal >= 3) {
            limitedFps = Math.min(limitedFps, 30);
            entityTier = 2;
            suspend();
            return Math.min(requested, limitedFps);
        }
        if (thermal == 2) {
            limitedFps = Math.min(limitedFps, 45);
            entityTier = Math.max(1, entityTier);
        }

        int current = Math.min(maximum, limitedFps);
        boolean sampleReady = frames.samples() >= 60;
        boolean overloaded = sampleReady && frames.p95Ms() > 1_300.0 / current;
        if (overloaded && (current > 30 || entityTier < 2)) {
            if (lowerSince < 0) lowerSince = now;
            if (now - lowerSince >= LOWER_WAIT) {
                if (current > 30) limitedFps = current > 45 ? 45 : 30;
                entityTier = Math.min(2, entityTier + 1);
                lowerSince = -1;
            }
        } else {
            lowerSince = -1;
        }

        boolean stable = sampleReady && thermal <= 1
                && (current < maximum || entityTier > 0) && frames.p95Ms() <= 1_120.0 / current;
        if (stable) {
            if (raiseSince < 0) raiseSince = now;
            long wait = thermal < 0 ? TIMING_ONLY_RAISE_WAIT : RAISE_WAIT;
            if (now - raiseSince >= wait) {
                if (current < maximum) limitedFps = current >= 45 ? 60 : 45;
                entityTier = Math.max(0, entityTier - 1);
                raiseSince = -1;
            }
        } else {
            raiseSince = -1;
        }
        return Math.min(maximum, limitedFps);
    }
}
