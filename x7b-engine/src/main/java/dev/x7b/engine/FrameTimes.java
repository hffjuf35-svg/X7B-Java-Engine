package dev.x7b.engine;

import java.util.Arrays;

public final class FrameTimes {
    private final long[] frames = new long[512];
    private final long[] sorted = new long[frames.length];
    private int count;
    private int next;
    private long previous;

    public void record(long now) {
        if (previous != 0 && now > previous) {
            frames[next] = now - previous;
            next = (next + 1) % frames.length;
            count = Math.min(count + 1, frames.length);
        }
        previous = now;
    }

    public void reset() {
        previous = 0;
        next = 0;
        count = 0;
    }

    public Snapshot snapshot() {
        if (count == 0) return new Snapshot(0, 0, 0, 0, 0);
        long sum = 0;
        for (int i = 0; i < count; i++) sum += frames[i];
        System.arraycopy(frames, 0, sorted, 0, count);
        Arrays.sort(sorted, 0, count);
        int slowCount = (count + 99) / 100;
        long slowSum = 0;
        for (int i = count - slowCount; i < count; i++) slowSum += sorted[i];
        long latest = frames[(next + frames.length - 1) % frames.length];
        return new Snapshot(count, count * 1e9 / sum, slowCount * 1e9 / slowSum,
                latest / 1e6, sorted[(count * 95 + 99) / 100 - 1] / 1e6);
    }

    public record Snapshot(int samples, double fps, double lowFps, double latestMs, double p95Ms) {}
}
