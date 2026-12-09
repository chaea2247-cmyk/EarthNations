package kr.earthnations.data;

import java.util.ArrayList;
import java.util.List;

public final class Town {
    public String name;
    public String mayor;
    public String dimension;
    public int centerChunkX;
    public int centerChunkZ;
    public String foundedAt;
    public List<String> residents;

    public Town() {
        this.residents = new ArrayList<>();
    }

    public Town(String name, String mayor, String dimension, int centerChunkX, int centerChunkZ, String foundedAt) {
        this.name = name;
        this.mayor = mayor;
        this.dimension = dimension;
        this.centerChunkX = centerChunkX;
        this.centerChunkZ = centerChunkZ;
        this.foundedAt = foundedAt;
        this.residents = new ArrayList<>();
        this.residents.add(mayor);
    }
}
