# Performance

| Preset | Distance | Simulation | Render scale | FPS ceiling | Mipmap |
|---|---:|---:|---:|---:|---:|
| Ultra Lite | 4 | 5 | 50% | 30 | 0 |
| Balanced | 6 | 5 | 65% | 45 | 2 |
| Quality | 8 | 6 | 80% | 60 | 2 |
| Smart Performance | 6 | 5 | 65% | 45 | 2 |

Start device testing with Balanced or Ultra Lite. Intended renderer is MobileGlues with the stock GLES driver. Amethyst's library-load fallback uses its GL4ES-based wrapper. For a black screen, exit and edit the profile renderer manually. Compatibility of all renderers with Adreno 610 remains pending.

The X7B engine records up to 512 frame intervals. The overlay refreshes once per second and its local benchmark logs every ten seconds when at least 60 intervals exist. The low-FPS value is the inverse of the average duration of the slowest 1% of intervals. Smart Mode reduces the ceiling after sustained poor frame times and takes 45 seconds of low thermal status and steady timing before raising it. Android thermal severity comes from PowerManager on API 29+ when available. Resolution and simulation distance remain selectable presets. Benchmark mode samples Android process PSS, native heap and system memory pressure every five seconds. The HUD marks unavailable GPU load explicitly. Benchmark data stays in the local log.

The launcher uses Android MemInfo.totalMem for physically backed, usable RAM and retains the existing available-memory warning. Initial Java heap is at most 512 MiB and maximum follows the existing slider. HONOR defaults start at 1024 MiB for the 4 GB tier, 1280 MiB for 6 GB and 1536 MiB for 8 GB.


## Standalone Fabric mod on Android

Use Minecraft 1.20.1, Java 17 and Fabric Loader 0.16.14 or later. Install the standalone X7B JAR in the instance’s `mods` folder. Replace earlier X7B JARs. Smart Mode auto-enables when the launcher exposes a recognizable Android renderer environment. Set `-Dx7b.smart=true` if the launcher does not expose it, or `-Dx7b.smart=false` to turn off both adaptive features. Set `-Dx7b.overlay=true` for the overlay and benchmark samples.

Sustained pressure can reduce vanilla entity draw range to 85%, then 70% of the player’s configured value. It changes visibility without changing tracking, AI, spawn rules or simulation distance. Set `-Dx7b.entities=false` to preserve the configured draw range. On launchers without X7B Android telemetry, the mod uses measured frame times, waits 75 seconds of steady timing before relaxing a limit, and reports thermal and process-memory data as unavailable.
