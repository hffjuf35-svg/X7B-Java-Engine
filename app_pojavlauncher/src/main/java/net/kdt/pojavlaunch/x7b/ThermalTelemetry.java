package net.kdt.pojavlaunch.x7b;

import android.content.Context;
import android.os.Build;
import android.os.PowerManager;
import android.util.AtomicFile;
import android.util.Log;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

public final class ThermalTelemetry implements AutoCloseable {
    private final File file;
    private AutoCloseable listener;

    public ThermalTelemetry(Context context) {
        file = new File(context.getCacheDir(), "x7b-thermal-status");
        if (Build.VERSION.SDK_INT >= 29) {
            PowerManager manager = (PowerManager) context.getSystemService(Context.POWER_SERVICE);
            if (manager != null) {
                PowerManager.OnThermalStatusChangedListener callback = this::write;
                try {
                    write(manager.getCurrentThermalStatus());
                    manager.addThermalStatusListener(context.getMainExecutor(), callback);
                    listener = () -> manager.removeThermalStatusListener(callback);
                    return;
                } catch (RuntimeException e) {
                    Log.w("X7BThermal", "Thermal callback unavailable", e);
                }
            }
        }
        write(-1);
    }

    public String jvmArgument() {
        return "-Dx7b.telemetry=" + file.getAbsolutePath();
    }

    private void write(int value) {
        AtomicFile store = new AtomicFile(file);
        FileOutputStream stream = null;
        try {
            stream = store.startWrite();
            stream.write(Integer.toString(value).getBytes(StandardCharsets.US_ASCII));
            store.finishWrite(stream);
        } catch (IOException e) {
            if (stream != null) store.failWrite(stream);
            Log.w("X7BThermal", "Could not write thermal status", e);
        }
    }

    @Override
    public void close() {
        if (listener == null) return;
        try {
            listener.close();
        } catch (Exception e) {
            Log.w("X7BThermal", "Could not unregister callback", e);
        }
    }
}
