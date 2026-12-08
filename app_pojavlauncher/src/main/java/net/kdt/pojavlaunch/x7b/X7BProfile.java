package net.kdt.pojavlaunch.x7b;

import android.content.Context;
import android.util.AtomicFile;

import net.kdt.pojavlaunch.PojavProfile;
import net.kdt.pojavlaunch.Tools;
import net.kdt.pojavlaunch.value.MinecraftAccount;
import net.kdt.pojavlaunch.prefs.LauncherPreferences;
import net.kdt.pojavlaunch.value.launcherprofiles.LauncherProfiles;
import net.kdt.pojavlaunch.value.launcherprofiles.MinecraftProfile;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.DigestInputStream;
import java.security.MessageDigest;
import java.util.Locale;

public final class X7BProfile {
    public static final String VERSION = "fabric-loader-0.16.14-1.20.1";
    public static final String PROFILE_ID = "b4958507-53a6-449a-ab77-220ccf84a90e";
    public static final String DIRECTORY = "x7b-1.20.1";
    private static final String ENGINE = "x7b-performance-engine-0.1.0.jar";
    private static final long MIN_SPACE = 1_500_000_000L;
    private X7BProfile() {}

    public enum Mode {
        ULTRA_LITE(50, 4, 5, 30, 0, 2, false),
        BALANCED(65, 6, 5, 45, 2, 1, false),
        QUALITY(80, 8, 6, 60, 2, 0, true),
        SMART(65, 6, 5, 45, 2, 1, false);

        final int scale;
        final int distance;
        final int simulation;
        final int fps;
        final int mipmap;
        final int particles;
        final boolean shadows;

        Mode(int scale, int distance, int simulation, int fps, int mipmap, int particles, boolean shadows) {
            this.scale = scale;
            this.distance = distance;
            this.simulation = simulation;
            this.fps = fps;
            this.mipmap = mipmap;
            this.particles = particles;
            this.shadows = shadows;
        }
    }

    public static boolean matches(MinecraftProfile profile) {
        return profile != null && VERSION.equals(profile.lastVersionId) && DIRECTORY.equals(profile.gameDir);
    }

    public static boolean isVerifiedOwner(MinecraftAccount account) {
        return account != null && account.isMicrosoft && !account.isDemo()
                && account.accessToken != null && !account.accessToken.isEmpty() && !account.isLocal()
                && account.profileId != null && account.profileId.matches("[0-9a-fA-F]{8}(?:-[0-9a-fA-F]{4}){3}-[0-9a-fA-F]{12}")
                && !"00000000-0000-0000-0000-000000000000".equals(account.profileId);
    }

    public static boolean hasVerifiedOwner() {
        for (MinecraftAccount account : PojavProfile.getAllProfiles()) {
            if (isVerifiedOwner(account)) return true;
        }
        return false;
    }

    public static boolean isHonorX7b() {
        String model = android.os.Build.MODEL.toUpperCase(Locale.ROOT);
        return "HONOR".equalsIgnoreCase(android.os.Build.MANUFACTURER) && model.startsWith("CLK-LX");
    }

    public static int defaultHeap(Context context) {
        int total = Tools.getTotalDeviceMemory(context);
        if (total < 2048) return 656;
        if (total < 4700) return 1024;
        if (total < 6600) return 1280;
        if (total < 9500) return 1536;
        return 2048;
    }

    public static synchronized void install(Context context, Mode mode, boolean engineEnabled,
                                            boolean optionalMods, boolean benchmark,
                                            boolean applyPreset) throws Exception {
        MinecraftProfile profile = new MinecraftProfile();
        profile.name = "X7B Fabric 1.20.1";
        profile.lastVersionId = VERSION;
        profile.gameDir = DIRECTORY;
        profile.icon = "Fabric";
        profile.pojavRendererName = "opengles_mobileglues";

        File directory = Tools.getGameDirPath(profile);
        ensureDirectory(directory);
        LauncherProfiles.load();
        MinecraftProfile existing = LauncherProfiles.mainProfileJson.profiles.get(PROFILE_ID);
        if (existing == null && directory.getUsableSpace() < MIN_SPACE) {
            throw new IOException(context.getString(net.kdt.pojavlaunch.R.string.x7b_storage));
        }
        File mods = new File(directory, "mods");
        ensureDirectory(mods);
        File versionDirectory = new File(Tools.DIR_HOME_VERSION, VERSION);
        ensureDirectory(versionDirectory);
        installAsset(context, "fabric-profile.json", new File(versionDirectory, VERSION + ".json"),
                "fabric-profile.sha256");

        File engine = new File(mods, ENGINE);
        if (engineEnabled) installAsset(context, ENGINE, engine, ENGINE + ".sha256");
        else disableManaged(engine);

        JSONArray locked = new JSONArray(readAssetText(context, "mods.lock.json"));
        for (int i = 0; i < locked.length(); i++) {
            JSONObject mod = locked.getJSONObject(i);
            File jar = new File(mods, mod.getString("file"));
            if (optionalMods) installDownload(mod, jar);
            else disableManaged(jar);
        }

        File options = new File(directory, "options.txt");
        if (applyPreset || !options.isFile() || options.length() == 0) applyOptions(options, mode);

        if (existing != null) {
            profile.name = existing.name;
            profile.controlFile = existing.controlFile;
            profile.pojavRendererName = existing.pojavRendererName;
        }
        profile.javaDir = Tools.LAUNCHERPROFILES_RTPREFIX + "External-17";
        LauncherProfiles.mainProfileJson.profiles.put(PROFILE_ID, profile);
        LauncherProfiles.write();
        android.content.SharedPreferences.Editor settings = LauncherPreferences.DEFAULT_PREF.edit()
                .putString(LauncherPreferences.PREF_KEY_CURRENT_PROFILE, PROFILE_ID)
                .putBoolean("x7b_smart", engineEnabled && mode == Mode.SMART)
                .putBoolean("x7b_benchmark", engineEnabled && benchmark);
        if (applyPreset || existing == null) settings.putInt("resolutionRatio", mode.scale);
        settings.apply();
    }

    private static void applyOptions(File options, Mode mode) throws IOException {
        java.util.Map<String, String> values = new java.util.LinkedHashMap<>();
        if (options.isFile()) {
            try (java.io.BufferedReader input = new java.io.BufferedReader(new java.io.InputStreamReader(
                    new FileInputStream(options), StandardCharsets.UTF_8))) {
                String line;
                while ((line = input.readLine()) != null) {
                    int separator = line.indexOf(':');
                    if (separator > 0) values.put(line.substring(0, separator), line.substring(separator + 1));
                }
            }
        }
        values.put("renderDistance", Integer.toString(mode.distance));
        values.put("simulationDistance", Integer.toString(mode.simulation));
        values.put("maxFps", Integer.toString(mode.fps));
        values.put("graphicsMode", "0");
        values.put("renderClouds", "\"false\"");
        values.put("entityShadows", Boolean.toString(mode.shadows));
        values.put("particles", Integer.toString(mode.particles));
        values.put("biomeBlendRadius", "0");
        values.put("mipmapLevels", Integer.toString(mode.mipmap));
        StringBuilder output = new StringBuilder();
        for (java.util.Map.Entry<String, String> option : values.entrySet()) {
            output.append(option.getKey()).append(':').append(option.getValue()).append('\n');
        }
        AtomicFile atomic = new AtomicFile(options);
        FileOutputStream stream = atomic.startWrite();
        try {
            stream.write(output.toString().getBytes(StandardCharsets.UTF_8));
            atomic.finishWrite(stream);
        } catch (IOException e) {
            atomic.failWrite(stream);
            throw e;
        }
    }

    private static void installAsset(Context context, String asset, File output, String digestAsset) throws Exception {
        String digest = readAssetText(context, digestAsset).trim();
        if (reuseVerified(output, digest)) return;
        try (InputStream stream = context.getAssets().open("x7b/" + asset)) {
            writeVerified(stream, output, digest);
        }
    }

    private static void installDownload(JSONObject file, File output) throws Exception {
        String digest = file.getString("sha256");
        if (reuseVerified(output, digest)) return;
        URL url = new URL(file.getString("url"));
        if (!"https".equals(url.getProtocol()) || !"cdn.modrinth.com".equals(url.getHost())) {
            throw new IOException("Unexpected mod download host");
        }
        javax.net.ssl.HttpsURLConnection connection = (javax.net.ssl.HttpsURLConnection) url.openConnection();
        connection.setInstanceFollowRedirects(false);
        connection.setConnectTimeout(20_000);
        connection.setReadTimeout(30_000);
        try (InputStream stream = connection.getInputStream()) {
            writeVerified(stream, output, digest);
        } finally {
            connection.disconnect();
        }
    }

    private static String readAssetText(Context context, String asset) throws IOException {
        try (InputStream stream = context.getAssets().open("x7b/" + asset)) {
            return Tools.read(stream);
        }
    }

    private static boolean reuseVerified(File file, String expected) throws Exception {
        if (matchesDigest(file, expected)) return true;
        File disabled = new File(file.getParentFile(), file.getName() + ".disabled");
        if (!matchesDigest(disabled, expected)) return false;
        if (!disabled.renameTo(file)) throw new IOException("Cannot re-enable " + file.getName());
        return true;
    }

    private static boolean matchesDigest(File file, String expected) throws Exception {
        if (!file.isFile()) return false;
        try (InputStream stream = new FileInputStream(file)) {
            return expected.equals(copyAndHash(stream, null));
        }
    }

    private static void writeVerified(InputStream stream, File output, String expected) throws Exception {
        AtomicFile atomic = new AtomicFile(output);
        FileOutputStream target = atomic.startWrite();
        try {
            if (!expected.equals(copyAndHash(stream, target))) throw new IOException("Checksum mismatch: " + output.getName());
            atomic.finishWrite(target);
        } catch (Exception e) {
            atomic.failWrite(target);
            throw e;
        }
    }

    private static String copyAndHash(InputStream input, FileOutputStream target) throws Exception {
        MessageDigest sha = MessageDigest.getInstance("SHA-256");
        DigestInputStream stream = new DigestInputStream(input, sha);
        byte[] buffer = new byte[32 * 1024];
        int count;
        while ((count = stream.read(buffer)) != -1) {
            if (target != null) target.write(buffer, 0, count);
        }
        StringBuilder hex = new StringBuilder(64);
        for (byte value : sha.digest()) hex.append(String.format(Locale.ROOT, "%02x", value & 255));
        return hex.toString();
    }

    private static void disableManaged(File file) throws IOException {
        if (!file.isFile()) return;
        File backup = new File(file.getParentFile(), file.getName() + ".disabled");
        if (!file.renameTo(backup)) throw new IOException("Cannot disable " + file.getName());
    }

    private static void ensureDirectory(File file) throws IOException {
        if (!file.isDirectory() && !file.mkdirs()) throw new IOException("Cannot create " + file.getName());
    }
}
