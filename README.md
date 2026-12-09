# Earth Nations

A Minecraft Java 1.21.4 NeoForge mod project for a Korean-language geopolitical Earth server.

## Settings
- Minecraft Java 1.21.4
- NeoForge 21.4.x
- Java 21
- Earth map: 1:1000 scale
- Military direction: realistic-modern (planned)
- Project: Earth Nations

## First milestone (0.1.0)
Server commands:
- `/nation create <name>` — create a nation; the command issuer becomes its leader.
- `/nation list` — list registered nations.
- `/nation info <name>` — show its leader, founding timestamp, and members.
- `/nation help` — command help.

Nation records persist in `<world>/earthnations/nations.json`. Players do not need to install this server-side mod on their clients.

## Build
Requirements: JDK 21 and Gradle 9.2.1.
On Windows run `build.bat`, or use `gradle clean build --no-daemon`.
Output: `build/libs/earthnations-0.1.0.jar`.

GitHub Actions builds the mod on pushes and pull requests to `main` and uploads the JAR as a workflow artifact.

## World setup
See [docs/EARTH_MAP_SETUP.md](docs/EARTH_MAP_SETUP.md) and [docs/SERVER_DEPLOY.md](docs/SERVER_DEPLOY.md). The large Earth world download is not included in this repository.

## Roadmap
1. Persistent nations and commands (current)
2. Towns, mayors, residents, ranks, and claim permissions
3. Chunk borders and protection
4. Treasury, taxes, banking, and trade
5. Diplomacy, alliances, treaties, and wars
6. Modern military equipment and balanced warfare
7. Live map overlays, web dashboard, and Discord

This project does not bundle third-party mods. Verify exact 1.21.4 / NeoForge compatibility before adding dependencies to a production server.
