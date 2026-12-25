# Fast Builder

Client-side Fabric mod for Minecraft **1.21.11**, Java 21 and Yarn mappings.

## Features
- Toggleable block-only fast placement (default OFF).
- Rebindable toggle and menu keys.
- Vanilla block interaction remains responsible for placement and packet creation.
- Configurable tick delay, CPS cap, optional ±2 CPS jitter and target response delay.
- Anti-Ghost tracker released by server block-update packets or timeout.
- Compact PvP settings screen and HUD status.

## Build
Install JDK 21 and Gradle, then run `gradle build`. The jar is in `build/libs/` and is named `fast-builder-1.0.0.jar`.

## Controls
- `R`: Toggle Fast Builder.
- `Right Shift`: Open menu.
- Both keys can be reassigned in Options → Controls → Key Binds → Fast Builder.

## Config
Generated at `config/accurate_fastbuild.json`.

For a laggy server, test `delayTicks: 2` and `confirmTimeoutMs: 180` or `250`. A higher timeout prevents duplicate attempts for longer, but may make bridging feel slower.

## Important
This is a client-side placement-rate helper, not a server bypass. The server still validates reach, collision, placement rules, inventory and allowed click rate. It cannot force a server to accept faster placements or guarantee zero rollbacks. Use only where the server rules allow it.
