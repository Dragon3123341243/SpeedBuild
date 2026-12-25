# Fast Builder — Forge 1.8.9

A separate legacy implementation of Fast Builder for Minecraft Java Edition 1.8.9 using Minecraft Forge.

## Build
- Java 8
- Gradle 2.14.1
- Minecraft Forge 1.8.9 (11.15.1.2318)

From this directory, run:

```bash
gradle build
```

The JAR is created in `build/libs/`.

## Controls
- `R` — toggle Fast Builder
- `Right Shift` — open settings
- Hold right mouse button while holding a block to attempt repeated vanilla block placements.

## Settings
- Placement delay: 0–4 ticks
- Target CPS: 1–100
- Response delay: 0–100 ms
- Smart check and pending-target timeout
- Optional CPS randomization

Fast Builder is client-side. It uses Minecraft's normal client interaction method; it does not add custom placement packets or bypass server-side checks. Multiplayer servers may restrict automated placement assistance. Check the rules before use.

This legacy implementation is separate from the Fabric 1.21.11 build. It is not compatible with Fabric.
