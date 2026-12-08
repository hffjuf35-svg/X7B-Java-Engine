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
        System.out.println("10 performance checks passed");
    }

    private static void check(boolean condition, String description) {
        if (!condition) throw new AssertionError(description);
    }
}
