# Military and live map integration (Minecraft 1.21.4 / NeoForge)

## Firearms, ammunition, land vehicles, ships and aircraft

Earth Nations 0.2.0 does not redistribute third-party mod JARs or assets. For the first playable military test pack, evaluate:

- Just Enough Guns New 1.8.2: https://modrinth.com/mod/just-enough-guns-neoforge
- NeoForge build for Minecraft 1.21.1–1.21.4
- GeckoLib 4.8.3 (required dependency listed by the project)

The project page documents firearms, ammunition, magazines, attachments, land vehicles, boats, aircraft, helicopters, vehicle weapons and repair tools. It is a separate client-and-server mod: use matching files on the server and every player client.

Important licensing note: Just Enough Guns New states that its code is GPL-2.0-only but some bundled models, textures, sounds and animations are All Rights Reserved under explicit permissions. Do not copy or repackage those assets into this repository or a public modpack beyond the authors' stated terms.

Native Earth Nations hooks for country-specific weapon licences, factory production, military ranks, vehicle ownership, fuel logistics and combat scoring remain future work.

## 3D world web map

For Minecraft 1.21.4 / NeoForge, use a compatible BlueMap build such as:
- BlueMap 5.7 NeoForge: https://www.curseforge.com/minecraft/mc-mods/bluemap/files/6239407
- The listed file supports Minecraft 1.21.1–1.21.5.

BlueMap renders the actual Minecraft world and serves its 3D browser map. Earth Nations separately provides a live nation/claim data API and a basic territory coordinate viewer:
- http://127.0.0.1:8787/ — territory viewer
- http://127.0.0.1:8787/api/world — JSON API

The built-in viewer plots claimed chunks by Minecraft X/Z coordinates. It does not pretend those coordinates are geographic latitude/longitude. A precise national-border overlay over an Earth basemap requires calibration of the selected Earth world's projection/origin and a BlueMap marker/addon bridge; that calibration is not implemented yet.

## Network exposure

The built-in web map binds to 127.0.0.1 by default and is read-only. To expose it on a private LAN or through a reverse proxy, set JVM properties:
- -Dearthnations.map.bind=0.0.0.0
- -Dearthnations.map.port=8787

Only expose the port when you intend the map and public nation information to be reachable. Use a reverse proxy with HTTPS and access controls for a public production deployment.
