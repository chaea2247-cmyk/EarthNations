package kr.earthnations.data;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class Nation {
    public String name;
    public String leader;
    public String president;
    public String foundedAt;
    public List<String> members;
    public Map<String, Town> towns;
    public Map<String, String> government;
    public List<String> allies;
    public List<String> wars;
    public long treasury;
    public double taxRate;

    public Nation() {
        members = new ArrayList<>();
        towns = new LinkedHashMap<>();
        government = new LinkedHashMap<>();
        allies = new ArrayList<>();
        wars = new ArrayList<>();
        taxRate = 5.0;
    }

    public Nation(String name, String leader, String foundedAt) {
        this();
        this.name = name;
        this.leader = leader;
        this.president = leader;
        this.foundedAt = foundedAt;
        this.members.add(leader);
        this.government.put("president", leader);
    }

    public void normalizeAfterLoad() {
        if (members == null) members = new ArrayList<>();
        if (towns == null) towns = new LinkedHashMap<>();
        if (government == null) government = new LinkedHashMap<>();
        if (allies == null) allies = new ArrayList<>();
        if (wars == null) wars = new ArrayList<>();
        if (president == null || president.isBlank()) president = leader;
        if (taxRate < 0 || taxRate > 25) taxRate = 5.0;
        if (leader != null && !containsIgnoreCase(members, leader)) members.add(leader);
        if (president != null) government.putIfAbsent("president", president);
    }

    public boolean hasMember(String playerName) {
        return members != null && containsIgnoreCase(members, playerName);
    }

    public boolean isExecutive(String playerName) {
        return equalsIgnoreCase(leader, playerName) || equalsIgnoreCase(president, playerName);
    }

    public boolean isFinanceOfficer(String playerName) {
        return isExecutive(playerName) || equalsIgnoreCase(government == null ? null : government.get("finance"), playerName);
    }

    public static boolean equalsIgnoreCase(String left, String right) {
        return left != null && right != null && left.toLowerCase(Locale.ROOT).equals(right.toLowerCase(Locale.ROOT));
    }

    private static boolean containsIgnoreCase(List<String> values, String candidate) {
        return values.stream().anyMatch(value -> equalsIgnoreCase(value, candidate));
    }
}
