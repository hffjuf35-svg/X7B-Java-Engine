package dev.x7b.engine;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

public final class Session {
    private static final boolean SMART = Boolean.getBoolean("x7b.smart");
    private static final boolean OVERLAY = Boolean.getBoolean("x7b.overlay");
    private static final String TELEMETRY_PATH = System.getProperty("x7b.telemetry", "");
    private static final FrameTimes TIMES = new FrameTimes();
    private static final FrameBudget BUDGET = new FrameBudget();
    private static final Runtime JVM = Runtime.getRuntime();
    private static final System.Logger LOG = System.getLogger("X7B Performance Engine");
    private static FrameTimes.Snapshot snapshot = TIMES.snapshot();
    private static long lastSample;
    private static long lastBenchmark;
    private static String status = "";
    private static int thermal = -1;
    private static int cap = 60;
    private static int userLimit = 60;
    private static boolean active;

    private Session() {}

    public static void frame(boolean processingWorld, boolean paused) {
        if (!SMART && !OVERLAY) return;
        if (!processingWorld || paused) {
            active = false;
            TIMES.reset();
            return;
        }
        long now = System.nanoTime();
        active = true;
        TIMES.record(now);
        if (now - lastSample < 1_000_000_000L) return;
        lastSample = now;
        snapshot = TIMES.snapshot();
        thermal = readThermal();
        int nextCap = SMART ? BUDGET.update(now, thermal, snapshot, userLimit) : userLimit;
        if (SMART && nextCap != cap) {
            LOG.log(System.Logger.Level.INFO, "FPS cap {0} -> {1}, thermal={2}, p95={3} ms",
                    cap, nextCap, thermal, snapshot.p95Ms());
        }
        cap = nextCap;
        if (OVERLAY) {
            long heap = (JVM.totalMemory() - JVM.freeMemory()) / 1_048_576;
            status = String.format(Locale.ROOT,
                    "%.0f FPS | 1%% low %.0f | frame %.1f ms | heap %d MiB | thermal %s",
                    snapshot.fps(), snapshot.lowFps(), snapshot.latestMs(), heap,
                    thermal < 0 ? "Unavailable" : Integer.toString(thermal));
            if (snapshot.samples() >= 60 && now - lastBenchmark >= 10_000_000_000L) {
                lastBenchmark = now;
                LOG.log(System.Logger.Level.INFO,
                        String.format(Locale.ROOT, "X7B_SAMPLE fps=%.2f low=%.2f p95_ms=%.2f heap_mib=%d thermal=%d cap=%d",
                                snapshot.fps(), snapshot.lowFps(), snapshot.p95Ms(), heap, thermal, cap));
            }
        }
    }

    public static int cap(int requested) {
        userLimit = requested;
        return SMART && active ? Math.min(cap, requested) : requested;
    }

    public static String overlay() {
        return OVERLAY && active ? status : "";
    }

    private static int readThermal() {
        if (TELEMETRY_PATH.isEmpty()) return -1;
        try {
            int value = Integer.parseInt(Files.readString(Path.of(TELEMETRY_PATH)).trim());
            return value >= 0 && value <= 6 ? value : -1;
        } catch (IOException | IllegalArgumentException e) {
            return -1;
        }
    }
}
