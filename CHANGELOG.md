# X7B Java Engine

## 0.1.0 development

- Pin the launcher to Amethyst 1.1.7 and target Minecraft 1.20.1, Fabric 0.16.14, and Android Java 17.
- Add an isolated profile with SHA-256 checks, conservative heap defaults, four presets, and optional performance mods.
- Add a client-only Mixin engine with a bounded frame-time sampler, logging, and thermal-aware FPS caps.
- Use an independent Android package and require a project-specific Microsoft OAuth client. Keep the upstream Xbox and Minecraft account checks.
- Add ARM64 APK CI with signature, ABI, payload and checksum verification. Device performance is pending measurement.
- Keep paused time out of Smart Mode's load and thermal recovery timers.
- Add a local benchmark summary for FPS, frame time, memory and thermal measurements.
- Explain missing Microsoft configuration before returning to the launcher, surface connection failures with retry, and stop waiting indefinitely for OAuth and Minecraft services. Profile image downloads run after a successful sign-in.
- Support a local username for singleplayer in a previously installed and verified X7B profile. The local name has a stable player ID, and incomplete first installs report the missing runtime or game files.
- Publish the Fabric mod as a lightweight standalone artifact. Smart Mode detects compatible Android launcher environments and adapts entity draw distance under sustained load, with timing-based recovery when thermal data is unavailable.
