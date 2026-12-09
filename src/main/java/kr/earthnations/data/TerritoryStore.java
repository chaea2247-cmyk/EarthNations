package kr.earthnations.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.storage.LevelResource;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.TreeMap;

public final class TerritoryStore {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Type DATA_TYPE = new TypeToken<Map<String, String>>() { }.getType();
    private TerritoryStore() { }

    public static Map<String, String> load(MinecraftServer server) {
        Path file = getFile(server);
        if (!Files.exists(file)) return new TreeMap<>();
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            Map<String, String> loaded = GSON.fromJson(reader, DATA_TYPE);
            return loaded == null ? new TreeMap<>() : new TreeMap<>(loaded);
        } catch (IOException | JsonParseException exception) {
            throw new IllegalStateException("Could not read territory data at " + file, exception);
        }
    }

    public static void save(MinecraftServer server, Map<String, String> claims) {
        Path file = getFile(server);
        Path temporary = file.resolveSibling("territory.json.tmp");
        try {
            Files.createDirectories(file.getParent());
            try (Writer writer = Files.newBufferedWriter(temporary, StandardCharsets.UTF_8)) {
                GSON.toJson(claims, DATA_TYPE, writer);
            }
            try {
                Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ignored) {
                Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException exception) {
            throw new IllegalStateException("Could not save territory data at " + file, exception);
        }
    }

    public static String key(ServerLevel level, ChunkPos chunk) {
        return level.dimension().location() + "|" + chunk.x + "|" + chunk.z;
    }

    public static String ownerAt(ServerLevel level, BlockPos position) {
        return load(level.getServer()).get(key(level, new ChunkPos(position)));
    }

    private static Path getFile(MinecraftServer server) {
        return server.getWorldPath(LevelResource.ROOT).resolve("earthnations").resolve("territory.json");
    }
}
