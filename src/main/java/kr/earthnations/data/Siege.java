package kr.earthnations.data;

public final class Siege {
    public String territoryKey;
    public String dimension;
    public int chunkX;
    public int chunkZ;
    public String attackerNation;
    public String defenderNation;
    public String startedAt;
    public int assaultPoints;
    public int defensePoints;

    public Siege() { }

    public Siege(String territoryKey, String dimension, int chunkX, int chunkZ,
                 String attackerNation, String defenderNation, String startedAt) {
        this.territoryKey = territoryKey;
        this.dimension = dimension;
        this.chunkX = chunkX;
        this.chunkZ = chunkZ;
        this.attackerNation = attackerNation;
        this.defenderNation = defenderNation;
        this.startedAt = startedAt;
    }
}
