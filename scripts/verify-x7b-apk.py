"""Check install payload and architecture in a signed X7B APK."""
import pathlib
import sys
import zipfile

with zipfile.ZipFile(sys.argv[1]) as apk:
    entries = set(apk.namelist())
    libraries = {pathlib.PurePosixPath(p).parts[1] for p in entries if p.startswith("lib/") and p.endswith(".so")}
    if libraries != {"arm64-v8a"}:
        raise SystemExit(f"Wrong ABI set: {libraries}")
    required = {
        "classes.dex",
        "AndroidManifest.xml",
        "lib/arm64-v8a/libpojavexec.so",
        "lib/arm64-v8a/libmobileglues.so",
        "assets/x7b/x7b-performance-engine-0.1.0.jar",
        "assets/x7b/x7b-performance-engine-0.1.0.jar.sha256",
        "assets/x7b/jre17-android-arm64.tar.xz",
        "assets/x7b/fabric-profile.json",
    }
    missing = required - entries
    if missing:
        raise SystemExit(f"Missing APK entries: {sorted(missing)}")
    if any(apk.getinfo(p).file_size == 0 for p in required):
        raise SystemExit("Empty APK entry")
print("Verified ARM64 APK payload and required assets")
