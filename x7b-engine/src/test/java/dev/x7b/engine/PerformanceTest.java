package dev.x7b.engine;

public final class PerformanceTest {
    public static void main(String[] args) {
        FrameTimes timer = new FrameTimes();
        long start = 10;
        timer.record(start);
        for (int i = 1; i <= 99; i++) timer.record(start + i * 20_000_000L);
        timer.record(start + 2_080_000_000L);
        FrameTimes.Snapshot frames = timer.snapshot();
        check(frames.samples() == 100 && Math.abs(frames.lowFps() - 10) < 0.001, "1% low");
        check(frames.fps() < 50 && frames.p95Ms() == 20, "frame statistics");
        for (int i = 105; i < 800; i++) timer.record(start + i * 20_000_000L);
        check(timer.snapshot().samples() == 512 && timer.snapshot().lowFps() == 50, "window rollover");
        timer.reset();
        check(timer.snapshot().samples() == 0, "reset");

        FrameBudget policy = new FrameBudget();
        FrameTimes.Snapshot slow = new FrameTimes.Snapshot(80, 27, 22, 37, 38);
        check(policy.update(0, 0, slow, 60) == 60, "transient load");
        check(policy.update(8_000_000_000L, 0, slow, 60) == 45, "sustained load");
        check(policy.update(9_000_000_000L, 3, slow, 60) == 30, "severe thermal response");
        FrameTimes.Snapshot cool = new FrameTimes.Snapshot(200, 30, 30, 33.3, 33.4);
        check(policy.update(10_000_000_000L, 1, cool, 60) == 30, "thermal hysteresis");
        check(policy.update(55_000_000_000L, 1, cool, 60) == 45, "gradual recovery");
        check(policy.update(56_000_000_000L, -1, cool, 20) == 20, "preserve user limit");
        check(policy.update(100_000_000_000L, 3, cool, 20) == 20, "thermal and user limit");
        FrameBudget paused = new FrameBudget();
        paused.update(1_000_000_000L, 0, slow, 60);
        paused.suspend();
        check(paused.update(15_000_000_000L, 0, slow, 60) == 60, "pause cannot age load threshold");
        check(paused.update(23_000_000_000L, 0, slow, 60) == 45, "load lowers limit after play resumes");
        paused.update(24_000_000_000L, 3, slow, 60);
        paused.update(25_000_000_000L, 1, cool, 60);
        paused.suspend();
        check(paused.update(75_000_000_000L, 1, cool, 60) == 30, "pause cannot age thermal recovery");
        check(paused.update(120_000_000_000L, 1, cool, 60) == 45, "gradual recovery after resume");
        FrameBudget portable = new FrameBudget();
        FrameTimes.Snapshot overloaded = new FrameTimes.Snapshot(100, 22, 17, 45, 52);
        check(portable.update(1_000_000_000L, -1, overloaded, 30) == 30
                && portable.entityDistanceScale() == 1.0, "portable warm-up");
        check(portable.update(9_000_000_000L, -1, overloaded, 30) == 30
                && portable.entityDistanceScale() == 0.85, "entity scaling at a fixed FPS cap");
        portable.update(10_000_000_000L, -1, overloaded, 30);
        check(portable.update(18_000_000_000L, -1, overloaded, 30) == 30
                && portable.entityDistanceScale() == 0.70, "staged entity scaling");
        portable.update(19_000_000_000L, -1, cool, 30);
        check(portable.update(64_000_000_000L, -1, cool, 30) == 30
                && portable.entityDistanceScale() == 0.70, "conservative recovery without thermals");
        check(portable.update(94_000_000_000L, -1, cool, 30) == 30
                && portable.entityDistanceScale() == 0.85, "portable recovery step");
        check(portable.update(95_000_000_000L, 3, cool, 30) == 30
                && portable.entityDistanceScale() == 0.70, "thermal override");
        System.out.println("20 performance checks passed");
    }

    private static void check(boolean condition, String description) {
        if (!condition) throw new AssertionError(description);
    }
}
