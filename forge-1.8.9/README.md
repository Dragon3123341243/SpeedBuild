# Dragon Speed Placer — Minecraft 1.8.9 (Forge)

Dragon Speed Placer is an independent, client-side block-placement helper for Minecraft Java Edition 1.8.9 using Minecraft Forge.

## Features
- Hold the right mouse button to make repeated vanilla block-placement attempts.
- Toggle with `R`; open settings with `Right Shift`.
- Fixed Target CPS setting from 1 to 30, response delay (0–100 ms), and placement delay (0–4 ticks).
- Horizontal placement uses the actual block face and ray-trace hit vector returned by the player's crosshair. The support block must be at the configured bridge height.

## Requirements
- Minecraft 1.8.9
- Minecraft Forge 11.15.1.2318
- Java 8

## Build
Use Gradle 2.14.1 with JDK 8 and run `gradle build` from this directory. The JAR is created in `build/libs/` with the Dragon Speed Placer name.

## Multiplayer notice
This mod changes the pacing of client-side block-placement attempts and may be prohibited on multiplayer or competitive servers. **The mod may be prohibited on some servers.** Check each server's rules before use. The server remains authoritative and may reject placements or apply penalties. No anti-cheat bypass, packet spoofing, or packet-spam feature is intended or provided.

## License
The original Dragon Speed Placer project materials are All Rights Reserved. See [LICENSE](LICENSE). Third-party components retain their own licenses and terms.

## Generative-AI disclosure
Generative AI tools were used to create and assist with portions of the source code and project documentation. AI assistance does not by itself establish ownership or copyright eligibility for every part of the code. The project maintainer is responsible for reviewing and testing the project.

## Disclaimer
Dragon Speed Placer is unofficial and is not affiliated with, endorsed by, or sponsored by Mojang Studios or Microsoft. Minecraft is a trademark of Microsoft Corporation. The software is provided "as is", without warranties or guarantees, to the extent permitted by applicable law.
