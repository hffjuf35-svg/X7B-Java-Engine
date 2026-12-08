# Testing

Run `gradle -p x7b-engine build` for compilation, remapping and Java policy tests. The policy checks timing arithmetic, bounded history, sustained load, thermal caps and recovery. APK CI verifies signature, exact native ABI and required assets.

For device testing use the same seed and copied initial save with equal settings and consistent starting thermals. Compare upstream Vanilla, upstream with the pinned three mods, the fork with these mods and the X7B engine unchecked, and the fork with both. Record renderer, FPS limits, distance, resolution, heap, Android version and physical memory in your results. Enable the overlay for the last profile. Record `X7B_SAMPLE` lines from the game log for FPS, 1% lows, p95 frame time, Java heap and Android thermal severity. Redact usernames, server addresses and local paths in any additional log excerpts before sharing.

Test a new world, forest, previously unseen terrain, village, cave, dense mobs, Redstone, both dimensions, multiplayer, save and reopen, suspend and resume, simultaneous touch controls, and at least 30 minutes of continuous play. Compare same-seed saves from separate new worlds before declaring generation parity. No emulator or physical-device results have been collected.

For each X7B run, keep one log per scenario and summarize it with
`python3 scripts/summarize-x7b-benchmark.py game.log --skip 3`. Use the same warm-up setting when comparing runs. The script prints numeric benchmark fields only. Its FPS and frame-time statistics summarize overlapping sample windows and are not raw-frame session percentiles.

For local singleplayer, first sign in with a Microsoft account that owns Minecraft Java Edition, install the managed X7B profile, and launch it once while online. Use the account selector to create a Local username, select the managed X7B profile and launch it with networking disabled. Verify the title screen, multiplayer and Realms buttons, world creation, save and restart. Switch back to the owner to test multiplayer. The local name has its own deterministic player identity, so existing worlds can keep separate inventories or progress for that identity.
