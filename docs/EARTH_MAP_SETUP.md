# Earth 1:1000 map setup (Minecraft Java 1.21.4)

1. Open https://earth.motfe.net/ .
2. Choose the Java Edition **Diamond Edition** map intended for Minecraft 1.21.4+.
3. Select the **1:1000** scale and download the world archive.
4. Back up any existing world before replacing it.
5. Extract the archive. The folder containing `level.dat` is the world folder.
6. Copy that folder into the dedicated server directory and rename it to `world` (or change `level-name` in `server.properties`).
7. Start the server and inspect the console for world or datapack errors.
8. Add `earthnations-0.1.0.jar` to the server `mods` folder after building this project.

Do not commit the Earth map archive or world folder to this source repository. World files are large and distributed separately by the map author. Check the download page for current terms and exact installation notes before opening a public server.
