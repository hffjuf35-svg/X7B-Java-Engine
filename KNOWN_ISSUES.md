# Known issues

- Microsoft sign-in is pending verification with a project-specific application approved for Xbox/Minecraft services. A blank app ID produces a development APK that cannot sign in to Minecraft.
- No HONOR X7b hardware or Adreno 610 benchmark was available. Renderer selection, world compatibility, gameplay, controls and performance still need device tests.
- Smart Performance adjusts the FPS ceiling only. Automatic render-scale adjustment, GPU utilization, allocation-level memory profiling, modified chunk scheduling, extended crash classification, resume for interrupted optional-mod downloads and custom touch presets have not been implemented.
- Existing profiles remain separate. Disabling an X7B-managed mod moves its exact JAR to a disabled filename. Saves are independent from downloaded components.
- The optional upstream Java 8 asset is not included in the X7B package. The target 1.20.1 installation uses the pinned Java 17 archive.
