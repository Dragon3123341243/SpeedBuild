# Dragon Speed Placer

**Dragon Speed Placer** is an independent client-side Fabric mod ported for Minecraft Java Edition **26.4.1**.

## Requirements
- Minecraft Java Edition 26.4.1
- Java 25
- Fabric Loader 0.20.1
- Fabric API 0.170.1+26.4.1

## Features
- Toggleable block-placement helper (disabled by default).
- R toggles Dragon Speed Placer; Right Shift opens its settings.
- Configurable tick delay, target CPS (hard-limited to 1–30), response delay and pending-placement timeout.
- Placement confirmation tracker based on server block updates.
- Settings screen and status HUD.

## Controls
- **R** — toggle Dragon Speed Placer.
- **Right Shift** — open Dragon Speed Placer settings.
- Both keys remain rebindable in Options → Controls → Key Binds → Dragon Speed Placer.

## Build
Use JDK 25 and Gradle 9.8.0:
```sh
gradle clean build
```
The distributable is `build/libs/dragon-speed-placer-26.4-fabric-1.0.0.jar`.

## Multiplayer rules and safety
This client-side mod only gates normal vanilla placement calls. It does not add anti-cheat bypasses, packet spoofing, fabricated packets or packet spam. Server-side validation remains authoritative. Check each server's rules before using the mod; some servers may prohibit automated placement assistance.

## License
**All Rights Reserved.** No permission is granted to copy, modify, redistribute, rebrand or publish modified versions of Dragon Speed Placer without prior written permission, except where applicable law provides otherwise. Minecraft, Fabric Loader and Fabric API are third-party projects and retain their own licenses.

Dragon Speed Placer is unofficial and is not affiliated with Mojang Studios or Microsoft.
