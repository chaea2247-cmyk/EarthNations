# Dedicated server deployment

## Requirements
- Minecraft Java 1.21.4
- NeoForge 21.4.x for Minecraft 1.21.4
- Java 21
- Earth 1:1000 Diamond Edition world for Minecraft 1.21.4+

## Install
1. Install the NeoForge 1.21.4 dedicated server into a clean directory using the official installer.
2. Start it once, then read and accept the EULA only if you agree to it.
3. Put earthnations-0.2.0.jar in the server mods directory.
4. Put the extracted Earth map folder beside the server launch script and name it world.
5. Copy server/server.properties.example to the server directory as server.properties. Review online-mode, white-list and max-players.
6. Start the server and check logs/latest.log for mod loading errors.

## Live map
After the server is fully started, Earth Nations starts a read-only territory web viewer:
- Default address: http://127.0.0.1:8787/
- JSON API: http://127.0.0.1:8787/api/world

It binds to localhost by default. To expose it on a LAN or behind a reverse proxy, add these JVM options to the server launch command:
- -Dearthnations.map.bind=0.0.0.0
- -Dearthnations.map.port=8787

Do not expose the HTTP port directly to the public internet without a firewall and HTTPS reverse proxy. The endpoint contains public nation names, government names, treasury totals, diplomacy and claim coordinates.

For a rendered 3D terrain map, install a Minecraft 1.21.4-compatible BlueMap NeoForge build separately (see docs/MILITARY_AND_WEBMAP.md).

## First commands
- /nation help
- /nation create Korea
- /nation town create Seoul
- /nation claim
- /nation map
- /nation bank balance

Nation, territory and wallet data live under world/earthnations/. Back up the three JSON files with the world.
