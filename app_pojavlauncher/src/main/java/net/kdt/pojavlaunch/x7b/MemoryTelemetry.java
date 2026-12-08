package net.kdt.pojavlaunch.x7b;

import android.app.ActivityManager;
import android.content.Context;
import android.os.Debug;
import android.os.Handler;
import android.os.HandlerThread;
import android.util.AtomicFile;
import android.util.Log;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

public final class MemoryTelemetry implements AutoCloseable {
    private final File file;
    private final HandlerThread worker;
    private final Handler handler;
    private final ActivityManager manager;
    private final ActivityManager.MemoryInfo memory = new ActivityManager.MemoryInfo();
    private volatile boolean closed;

    public MemoryTelemetry(Context context) {
        file = new File(context.getCacheDir(), "x7b-process-memory");
        manager = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        worker = new HandlerThread("X7B process memory");
        worker.start();
        handler = new Handler(worker.getLooper());
        handler.post(this::sample);
    }

    public String jvmArgument() {
        return "-Dx7b.memory=" + file.getAbsolutePath();
    }

    private void sample() {
        if (closed) return;
        AtomicFile store = new AtomicFile(file);
        FileOutputStream stream = null;
        try {
            manager.getMemoryInfo(memory);
            String result = Debug.getPss() + " " + Debug.getNativeHeapAllocatedSize()
                    + " " + (memory.lowMemory ? 1 : 0);
            stream = store.startWrite();
            stream.write(result.getBytes(StandardCharsets.US_ASCII));
            store.finishWrite(stream);
        } catch (IOException | RuntimeException e) {
            if (stream != null) store.failWrite(stream);
            Log.w("X7BMemory", "Process memory data unavailable", e);
        }
        if (!closed) handler.postDelayed(this::sample, 5000);
    }

    @Override
    public void close() {
        closed = true;
        handler.removeCallbacksAndMessages(null);
        worker.quitSafely();
    }
}
