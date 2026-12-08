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
