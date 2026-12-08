# Building X7B Java Engine

The upstream base is Amethyst 1.1.7, commit 56194e3d317a407c452dfc243722877bf552cf83. Run `git submodule update --init --recursive`. This exact upstream tree includes its native libraries and GLFW/LWJGL build modules directly. Use JDK 21, Gradle 8.11 (the pinned upstream CI version), Android SDK 34, Build Tools 34.0.0, and NDK 27.3.13750724. Android Java 17 is a separate runtime.

```bash
bash scripts/prepare-x7b-assets.sh
gradle -p x7b-engine build
assets=app_pojavlauncher/src/main/assets/x7b
cp x7b-engine/build/libs/x7b-performance-engine-0.1.0.jar "$assets/"
sha256sum "$assets/x7b-performance-engine-0.1.0.jar" | cut -d ' ' -f1 > "$assets/x7b-performance-engine-0.1.0.jar.sha256"
bash scripts/languagelist_updater.sh
gradle :app_pojavlauncher:assembleDebug
```

A project-owned Microsoft OAuth public-client application ID in GitHub Actions variable `X7B_MICROSOFT_CLIENT_ID` is necessary for Microsoft sign-in. Register the mobile/desktop redirect `https://login.microsoftonline.com/common/oauth2/nativeclient`, enable personal accounts and obtain authorization for Xbox/Minecraft service access. Use the same environment variable for local builds. No OAuth secret goes into an Android app. Builds with an empty ID are restricted to APK packaging checks.

Optional release signing needs `X7B_KEYSTORE_BASE64`, `X7B_KEYSTORE_PASSWORD`, `X7B_KEY_ALIAS`, and `X7B_KEY_PASSWORD` as GitHub Actions secrets. Publish with an `x7b-v*` tag or dispatch against the tagged commit. Signed release updates require a persistent keystore. A fresh Actions runner can generate a different debug signature on every build. Back up worlds before uninstalling or switching IDs.
