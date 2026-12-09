# Earth Nations

A Korean-language geopolitical Minecraft Java 1.21.4 server mod built for NeoForge 21.4.x and Java 21.

## Version 0.2.0

### Implemented in the mod
- Nation creation, joining, leaving and public nation directory
- Town founding at the player's current chunk, town center and mayor record
- Persistent chunk claims and unclaims
- Basic block place/break protection for claimed chunks; nation members and operators can build
- A 7x7 in-game claim map
- President and government appointments (finance, defense, foreign affairs, interior)
- Personal wallet, national treasury, deposits and authorized withdrawals
- Configurable tax rate and manual tax payments
- Bilateral alliances, war declarations and peace
- Basic live web territory viewer and read-only JSON API

### Prototype limitations
- Membership is currently open via /nation join; invitations and recruitment approvals are not implemented.
- Towns are currently records with a center chunk; city districts, town halls and mayor permissions are not yet implemented.
- Protection currently covers block placing and breaking; containers, doors, redstone, fluids, pistons and entity interactions need more protection hooks.
- Tax rate is stored and displayed, but automatic scheduled tax collection is not implemented. Citizens can pay with /nation tax pay.
- War capture is immediate when /nation claim overwrites a nation at war. Timed sieges, frontline rules, lives and war scores are not yet implemented.
- There are no native guns, ammo, tanks, ships or aircraft in this mod yet. See docs/MILITARY_AND_WEBMAP.md for an optional 1.21.4 modpack integration.
- The built-in territory page plots Minecraft chunk X/Z coordinates. Earth latitude/longitude calibration and national borders rendered directly on a 3D Earth basemap are still future work.

## Commands
- /nation create <name>
- /nation join <nation>
- /nation leave
- /nation list
- /nation info <nation>
- /nation town create <name>
- /nation town list
- /nation claim
- /nation unclaim
- /nation map
- /nation president set <player>
- /nation government appoint <finance|defense|foreign|interior> <player>
- /nation tax set <percent>
- /nation tax pay <amount>
- /nation tax info
- /nation bank balance
- /nation bank deposit <amount>
- /nation bank withdraw <amount>
- /nation ally add/remove <nation>
- /nation war declare/peace <nation>
- /nation military
- /nation help

## Persistence
Data is stored in the active world folder:
- earthnations/nations.json
- earthnations/territory.json
- earthnations/wallets.json

Back up these files together with the world.

## Build
Requirements: JDK 21 and Gradle 9.2.1.
On Windows run build.bat, or use gradle clean build --no-daemon.
Output: build/libs/earthnations-0.2.0.jar.

GitHub Actions builds the mod on pushes and pull requests to main and uploads the JAR as an artifact.

## World setup
See docs/EARTH_MAP_SETUP.md, docs/SERVER_DEPLOY.md and docs/MILITARY_AND_WEBMAP.md.
The 1:1000 Earth world archive and third-party mods are not bundled in this repository.
