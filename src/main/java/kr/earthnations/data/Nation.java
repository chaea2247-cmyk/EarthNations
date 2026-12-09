package kr.earthnations.data;

import java.util.ArrayList;
import java.util.List;

public final class Nation {
    public String name;
    public String leader;
    public String foundedAt;
    public List<String> members;

    public Nation(String name, String leader, String foundedAt) {
        this.name = name;
        this.leader = leader;
        this.foundedAt = foundedAt;
        this.members = new ArrayList<>();
        this.members.add(leader);
    }
}
