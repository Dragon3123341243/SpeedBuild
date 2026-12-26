# Dragon Speed Placer

Dragon Speed Placer is an independent, client-side Fabric mod for Minecraft Java Edition 1.21.11. It provides configurable block-placement pacing controls and a small settings screen.

## Features
- Toggleable block-placement helper (disabled by default).
- Rebindable toggle and menu keys.
- Configurable tick delay, fixed target CPS (1–30), and response delay.
- Anti-Ghost placement tracker based on server block-update packets and a configurable timeout.
- Compact settings screen and status HUD.

## Requirements
- Minecraft Java Edition 1.21.11
- Java 21
- Fabric Loader
- Fabric API

Fabric Loader, Fabric API, Minecraft and other third-party components are separate projects and remain subject to their own terms and licenses. Dragon Speed Placer does not relicense or claim ownership of them.

## Controls
- `R`: Toggle Dragon Speed Placer.
- `Right Shift`: Open the settings screen.
- Both keys can be reassigned in Options → Controls → Key Binds → Dragon Speed Placer.

## Configuration
The configuration is generated at `config/accurate_fastbuild.json`. Target CPS is limited to the range 1–30; values outside this range are clamped when the configuration is loaded or saved.

## Multiplayer and server rules
Dragon Speed Placer changes the client-side pacing of block-placement attempts while the player holds the use button. This can affect gameplay and may be prohibited by individual multiplayer servers or tournaments. **The mod may be prohibited on some servers.** Check the rules of each server before using it. The author does not guarantee that a server will allow the mod, accept its placement rate, or prevent penalties for its use.

The mod does not provide a server-side bypass or guarantee that placement attempts will be accepted. The server remains authoritative over placement validation. No anti-cheat bypass, packet spoofing, or packet-spam feature is intended or provided.

## Copyright and permissions
Dragon Speed Placer's original project materials are distributed under **All Rights Reserved**. All rights are reserved by the project rights holder. No permission is granted to copy, modify, redistribute, rebrand, or publish modified versions of the original project materials without prior written permission, except where applicable law provides otherwise.

This notice does not apply to third-party components, which retain their own licenses. It does not claim ownership of Minecraft, Fabric, Fabric API, or other third-party materials.

## Generative-AI disclosure
Generative AI tools were used to create and assist with portions of the source code and project documentation. The project maintainer is responsible for reviewing and testing the submitted project. AI assistance does not itself establish ownership or copyright eligibility for every part of the code.

## Trademark and disclaimer
Dragon Speed Placer is an independent, unofficial project. It is not affiliated with, endorsed by, sponsored by, or approved by Mojang Studios or Microsoft. Minecraft is a trademark of Microsoft Corporation.

The software is provided "as is", without warranties or guarantees, to the extent permitted by applicable law. Use it at your own risk and comply with the laws and platform/server rules that apply where you use it.
