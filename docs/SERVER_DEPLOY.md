# Dedicated server deployment

## Requirements
- Minecraft Java 1.21.4
- NeoForge 21.4.x for Minecraft 1.21.4
- Java 21
- Earth 1:1000 Diamond Edition world for 1.21.4+

## Install
1. Install the NeoForge 1.21.4 dedicated server into a clean directory using the official installer.
2. Start it once, then read and accept the EULA only if you agree to it.
3. Put `earthnations-0.1.0.jar` in the server `mods` directory.
4. Put the extracted Earth map folder beside the server launch script and name it `world`.
5. Copy `server/server.properties.example` to the server directory as `server.properties`. Review settings, especially `online-mode`, `white-list`, and `max-players`.
6. Start the server and check `logs/latest.log` for mod loading errors.

## First commands
- `/nation help`
- `/nation create Korea`
- `/nation list`
- `/nation info Korea`

Nation data is saved at `<world>/earthnations/nations.json`. Back it up with the world.

This milestone implements only persistent nation records. Towns, claims, diplomacy, taxes, military equipment, wars, and map overlays are not implemented yet.
