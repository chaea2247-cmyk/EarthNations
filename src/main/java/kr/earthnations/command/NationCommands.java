package kr.earthnations.command;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import kr.earthnations.data.Nation;
import kr.earthnations.data.NationStore;
import kr.earthnations.data.TerritoryStore;
import kr.earthnations.data.Town;
import kr.earthnations.data.WalletStore;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class NationCommands {
    private NationCommands() { }

    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("nation")
                .then(Commands.literal("create").then(Commands.argument("name", StringArgumentType.word())
                        .executes(c -> create(c.getSource(), StringArgumentType.getString(c, "name")))))
                .then(Commands.literal("join").then(Commands.argument("nation", StringArgumentType.word())
                        .executes(c -> join(c.getSource(), StringArgumentType.getString(c, "nation")))))
                .then(Commands.literal("leave").executes(c -> leave(c.getSource())))
                .then(Commands.literal("list").executes(c -> list(c.getSource())))
                .then(Commands.literal("info").then(Commands.argument("name", StringArgumentType.word())
                        .executes(c -> info(c.getSource(), StringArgumentType.getString(c, "name")))))
                .then(Commands.literal("town")
                        .then(Commands.literal("create").then(Commands.argument("name", StringArgumentType.word())
                                .executes(c -> createTown(c.getSource(), StringArgumentType.getString(c, "name")))))
                        .then(Commands.literal("list").executes(c -> listTowns(c.getSource()))))
                .then(Commands.literal("claim").executes(c -> claim(c.getSource())))
                .then(Commands.literal("unclaim").executes(c -> unclaim(c.getSource())))
                .then(Commands.literal("map").executes(c -> map(c.getSource())))
                .then(Commands.literal("president").then(Commands.literal("set")
                        .then(Commands.argument("player", StringArgumentType.word())
                                .executes(c -> setPresident(c.getSource(), StringArgumentType.getString(c, "player"))))))
                .then(Commands.literal("government").then(Commands.literal("appoint")
                        .then(Commands.argument("role", StringArgumentType.word())
                                .then(Commands.argument("player", StringArgumentType.word())
                                        .executes(c -> appoint(c.getSource(),
                                                StringArgumentType.getString(c, "role"),
                                                StringArgumentType.getString(c, "player")))))))
                .then(Commands.literal("tax")
                        .then(Commands.literal("set").then(Commands.argument("percent", DoubleArgumentType.doubleArg(0, 25))
                                .executes(c -> setTax(c.getSource(), DoubleArgumentType.getDouble(c, "percent")))))
                        .then(Commands.literal("pay").then(Commands.argument("amount", LongArgumentType.longArg(1))
                                .executes(c -> payTax(c.getSource(), LongArgumentType.getLong(c, "amount")))))
                        .then(Commands.literal("info").executes(c -> taxInfo(c.getSource()))))
                .then(Commands.literal("bank")
                        .then(Commands.literal("balance").executes(c -> bankBalance(c.getSource())))
                        .then(Commands.literal("deposit").then(Commands.argument("amount", LongArgumentType.longArg(1))
                                .executes(c -> deposit(c.getSource(), LongArgumentType.getLong(c, "amount")))))
                        .then(Commands.literal("withdraw").then(Commands.argument("amount", LongArgumentType.longArg(1))
                                .executes(c -> withdraw(c.getSource(), LongArgumentType.getLong(c, "amount"))))))
                .then(Commands.literal("ally")
                        .then(Commands.literal("add").then(Commands.argument("nation", StringArgumentType.word())
                                .executes(c -> ally(c.getSource(), StringArgumentType.getString(c, "nation"), true))))
                        .then(Commands.literal("remove").then(Commands.argument("nation", StringArgumentType.word())
                                .executes(c -> ally(c.getSource(), StringArgumentType.getString(c, "nation"), false)))))
                .then(Commands.literal("war")
                        .then(Commands.literal("declare").then(Commands.argument("nation", StringArgumentType.word())
                                .executes(c -> war(c.getSource(), StringArgumentType.getString(c, "nation"), true))))
                        .then(Commands.literal("peace").then(Commands.argument("nation", StringArgumentType.word())
                                .executes(c -> war(c.getSource(), StringArgumentType.getString(c, "nation"), false)))))
                .then(Commands.literal("military").executes(c -> militaryHelp(c.getSource())))
                .then(Commands.literal("help").executes(c -> help(c.getSource()))));
    }

    private static int create(CommandSourceStack source, String rawName) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        String name = cleanName(rawName);
        if (!validName(name)) return fail(source, "국가 이름은 2~24자여야 합니다.");
        Map<String, Nation> nations = NationStore.load(source.getServer());
        String key = normalize(name);
        if (nations.containsKey(key)) return fail(source, "이미 존재하는 국가입니다: " + name);
        if (findNationFor(nations, player.getGameProfile().getName()) != null) {
            return fail(source, "이미 다른 국가에 소속되어 있습니다. 먼저 /nation leave 를 사용하세요.");
        }
        Nation nation = new Nation(name, player.getGameProfile().getName(), Instant.now().toString());
        nations.put(key, nation);
        NationStore.save(source.getServer(), nations);
        success(source, "국가 '" + name + "' 창설 완료. 창설자가 초대 없이 가입 가능한 기본 국가 지도자가 됩니다.");
        return 1;
    }

    private static int join(CommandSourceStack source, String rawName) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        Map<String, Nation> nations = NationStore.load(source.getServer());
        Nation target = nations.get(normalize(rawName));
        if (target == null) return fail(source, "해당 국가를 찾을 수 없습니다.");
        if (findNationFor(nations, player.getGameProfile().getName()) != null) return fail(source, "이미 국가에 소속되어 있습니다.");
        target.members.add(player.getGameProfile().getName());
        NationStore.save(source.getServer(), nations);
        success(source, target.name + " 국가에 가입했습니다.");
        return 1;
    }

    private static int leave(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        Map<String, Nation> nations = NationStore.load(source.getServer());
        Nation nation = findNationFor(nations, player.getGameProfile().getName());
        if (nation == null) return fail(source, "소속된 국가가 없습니다.");
        String name = player.getGameProfile().getName();
        if (Nation.equalsIgnoreCase(nation.leader, name)) return fail(source, "국가 지도자는 탈퇴할 수 없습니다. 지도자 이전 기능을 먼저 사용하세요.");
        nation.members.removeIf(member -> Nation.equalsIgnoreCase(member, name));
        nation.towns.values().forEach(town -> town.residents.removeIf(resident -> Nation.equalsIgnoreCase(resident, name)));
        if (Nation.equalsIgnoreCase(nation.president, name)) {
            nation.president = nation.leader;
            nation.government.put("president", nation.leader);
        }
        nation.government.entrySet().removeIf(entry -> Nation.equalsIgnoreCase(entry.getValue(), name));
        NationStore.save(source.getServer(), nations);
        success(source, nation.name + " 국가에서 탈퇴했습니다.");
        return 1;
    }

    private static int list(CommandSourceStack source) {
        Map<String, Nation> nations = NationStore.load(source.getServer());
        success(source, "===== Earth Nations 국가 목록 (" + nations.size() + ") =====");
        nations.values().forEach(n -> success(source, n.name + " | 대통령: " + n.president + " | 인원: " + n.members.size()
                + " | 도시: " + n.towns.size() + " | 국고: " + n.treasury + " EN"));
        return nations.size();
    }

    private static int info(CommandSourceStack source, String rawName) {
        Map<String, Nation> nations = NationStore.load(source.getServer());
        Nation n = nations.get(normalize(rawName));
        if (n == null) return fail(source, "국가를 찾을 수 없습니다.");
        success(source, "===== " + n.name + " =====");
        success(source, "지도자: " + n.leader + " | 대통령: " + n.president);
        success(source, "인원: " + n.members.size() + " | 도시: " + n.towns.size());
        success(source, "국고: " + n.treasury + " EN | 세율: " + n.taxRate + "%");
        success(source, "동맹: " + displayRelations(n.allies, nations));
        success(source, "전쟁: " + displayRelations(n.wars, nations));
        success(source, "정부: " + n.government);
        return 1;
    }

    private static int createTown(CommandSourceStack source, String rawName) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        String name = cleanName(rawName);
        if (!validName(name)) return fail(source, "도시 이름은 2~24자여야 합니다.");
        Map<String, Nation> nations = NationStore.load(source.getServer());
        Nation nation = findNationFor(nations, player.getGameProfile().getName());
        if (nation == null) return fail(source, "도시를 세우려면 먼저 국가에 가입해야 합니다.");
        if (!nation.isExecutive(player.getGameProfile().getName())) return fail(source, "도시 창설은 국가 지도자 또는 대통령만 가능합니다.");
        String townKey = normalize(name);
        if (nation.towns.containsKey(townKey)) return fail(source, "이미 존재하는 도시 이름입니다.");
        ServerLevel level = player.serverLevel();
        ChunkPos chunk = new ChunkPos(player.blockPosition());
        Map<String, String> claims = TerritoryStore.load(source.getServer());
        String claimKey = TerritoryStore.key(level, chunk);
        String existing = claims.get(claimKey);
        if (existing != null && !existing.equals(normalize(nation.name))) {
            return fail(source, "현재 청크는 다른 국가가 소유하고 있습니다.");
        }
        Town town = new Town(name, player.getGameProfile().getName(), level.dimension().location().toString(),
                chunk.x, chunk.z, Instant.now().toString());
        nation.towns.put(townKey, town);
        claims.put(claimKey, normalize(nation.name));
        TerritoryStore.save(source.getServer(), claims);
        NationStore.save(source.getServer(), nations);
        success(source, "도시 '" + name + "'을 창설했습니다. 현재 청크가 도시 중심 영토로 지정됐습니다.");
        return 1;
    }

    private static int listTowns(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        Map<String, Nation> nations = NationStore.load(source.getServer());
        Nation nation = findNationFor(nations, player.getGameProfile().getName());
        if (nation == null) return fail(source, "국가에 가입해야 도시 목록을 볼 수 있습니다.");
        success(source, nation.name + "의 도시 목록 (" + nation.towns.size() + ")");
        nation.towns.values().forEach(t -> success(source, t.name + " | 시장: " + t.mayor
                + " | 중심 청크: " + t.centerChunkX + ", " + t.centerChunkZ));
        return nation.towns.size();
    }

    private static int claim(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        Map<String, Nation> nations = NationStore.load(source.getServer());
        Nation nation = findNationFor(nations, player.getGameProfile().getName());
        if (nation == null) return fail(source, "국가에 가입해야 영토를 점령할 수 있습니다.");
        if (!nation.isExecutive(player.getGameProfile().getName())
                && !Nation.equalsIgnoreCase(nation.government.get("defense"), player.getGameProfile().getName())) {
            return fail(source, "영토 점령은 지도자, 대통령 또는 국방 담당자만 할 수 있습니다.");
        }
        ServerLevel level = player.serverLevel();
        ChunkPos chunk = new ChunkPos(player.blockPosition());
        Map<String, String> claims = TerritoryStore.load(source.getServer());
        String key = TerritoryStore.key(level, chunk);
        String existing = claims.get(key);
        String ownKey = normalize(nation.name);
        if (ownKey.equals(existing)) return fail(source, "이미 우리 국가가 소유한 청크입니다.");
        if (existing != null && !nation.wars.contains(existing)) {
            return fail(source, "다른 국가의 영토입니다. 전쟁을 선포한 뒤 점령할 수 있습니다.");
        }
        claims.put(key, ownKey);
        TerritoryStore.save(source.getServer(), claims);
        success(source, "현재 청크 (" + chunk.x + ", " + chunk.z + ")를 " + nation.name + " 영토로 점령했습니다.");
        return 1;
    }

    private static int unclaim(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        Nation nation = playerNation(source, player);
        if (nation == null) return fail(source, "국가에 가입해야 영토를 반환할 수 있습니다.");
        if (!nation.isExecutive(player.getGameProfile().getName())
                && !Nation.equalsIgnoreCase(nation.government.get("defense"), player.getGameProfile().getName())) {
            return fail(source, "영토 반환 권한이 없습니다.");
        }
        ServerLevel level = player.serverLevel();
        ChunkPos chunk = new ChunkPos(player.blockPosition());
        Map<String, String> claims = TerritoryStore.load(source.getServer());
        String key = TerritoryStore.key(level, chunk);
        if (!normalize(nation.name).equals(claims.get(key))) return fail(source, "현재 청크는 우리 국가 영토가 아닙니다.");
        claims.remove(key);
        TerritoryStore.save(source.getServer(), claims);
        success(source, "현재 청크의 영토 소유권을 반환했습니다.");
        return 1;
    }

    private static int map(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        ServerLevel level = player.serverLevel();
        ChunkPos center = new ChunkPos(player.blockPosition());
        Map<String, String> claims = TerritoryStore.load(source.getServer());
        Map<String, Nation> nations = NationStore.load(source.getServer());
        Nation own = playerNation(source, player);
        success(source, "영토 미니맵: 현재 위치 중심 7x7 청크 | ■ 우리 국가 | ▧ 타국 | · 미점령");
        for (int dz = -3; dz <= 3; dz++) {
            StringBuilder row = new StringBuilder();
            for (int dx = -3; dx <= 3; dx++) {
                String owner = claims.get(TerritoryStore.key(level, new ChunkPos(center.x + dx, center.z + dz)));
                if (owner == null) row.append("· ");
                else if (own != null && owner.equals(normalize(own.name))) row.append("■ ");
                else row.append("▧ ");
            }
            success(source, row.toString());
        }
        success(source, "중심 청크 X=" + center.x + ", Z=" + center.z + " | 등록 국가 " + nations.size() + "개");
        return 1;
    }

    private static int setPresident(CommandSourceStack source, String targetName) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        Map<String, Nation> nations = NationStore.load(source.getServer());
        Nation nation = playerNation(source, player);
        if (nation == null) return fail(source, "국가에 가입해야 합니다.");
        if (!Nation.equalsIgnoreCase(nation.leader, player.getGameProfile().getName())) return fail(source, "지도자만 대통령을 임명할 수 있습니다.");
        if (!nation.hasMember(targetName)) return fail(source, "대통령 후보는 해당 국가의 구성원이어야 합니다.");
        nation.president = targetName;
        nation.government.put("president", targetName);
        NationStore.save(source.getServer(), nations);
        success(source, targetName + " 님을 " + nation.name + "의 대통령으로 임명했습니다.");
        return 1;
    }

    private static int appoint(CommandSourceStack source, String role, String targetName) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        Map<String, Nation> nations = NationStore.load(source.getServer());
        Nation nation = playerNation(source, player);
        if (nation == null) return fail(source, "국가에 가입해야 합니다.");
        if (!nation.isExecutive(player.getGameProfile().getName())) return fail(source, "지도자 또는 대통령만 장관을 임명할 수 있습니다.");
        if (!nation.hasMember(targetName)) return fail(source, "임명 대상은 국가 구성원이어야 합니다.");
        String key = normalize(role);
        if (!List.of("finance", "defense", "foreign", "interior").contains(key)) {
            return fail(source, "직책은 finance, defense, foreign, interior 중 하나를 사용하세요.");
        }
        nation.government.put(key, targetName);
        NationStore.save(source.getServer(), nations);
        success(source, targetName + " 님을 " + key + " 담당 장관으로 임명했습니다.");
        return 1;
    }

    private static int setTax(CommandSourceStack source, double percent) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        Map<String, Nation> nations = NationStore.load(source.getServer());
        Nation nation = playerNation(source, player);
        if (nation == null) return fail(source, "국가에 가입해야 합니다.");
        if (!nation.isExecutive(player.getGameProfile().getName())) return fail(source, "지도자 또는 대통령만 세율을 변경할 수 있습니다.");
        nation.taxRate = percent;
        NationStore.save(source.getServer(), nations);
        success(source, "국가 세율을 " + percent + "%로 설정했습니다. 자동 징수는 아직 연결되지 않았으며 /nation tax pay로 납부합니다.");
        return 1;
    }

    private static int taxInfo(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        Nation nation = playerNation(source, player);
        if (nation == null) return fail(source, "국가에 가입해야 합니다.");
        success(source, nation.name + " 세율: " + nation.taxRate + "% | 국고: " + nation.treasury + " EN");
        return 1;
    }

    private static int payTax(CommandSourceStack source, long amount) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        Map<String, Nation> nations = NationStore.load(source.getServer());
        Nation nation = playerNation(source, player);
        if (nation == null) return fail(source, "국가에 가입해야 세금을 납부할 수 있습니다.");
        Map<String, Long> wallets = WalletStore.load(source.getServer());
        String name = player.getGameProfile().getName();
        long balance = wallets.getOrDefault(name, 1000L);
        if (amount > balance) return fail(source, "개인 지갑 잔액이 부족합니다. 현재 잔액: " + balance + " EN");
        wallets.putIfAbsent(name, 1000L);
        wallets.put(name, balance - amount);
        nation.treasury += amount;
        WalletStore.save(source.getServer(), wallets);
        NationStore.save(source.getServer(), nations);
        success(source, amount + " EN 세금 납부 완료. 개인 잔액: " + (balance - amount) + " EN");
        return 1;
    }

    private static int bankBalance(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        Nation nation = playerNation(source, player);
        if (nation == null) return fail(source, "국가에 가입해야 은행을 이용할 수 있습니다.");
        Map<String, Long> wallets = WalletStore.load(source.getServer());
        String name = player.getGameProfile().getName();
        success(source, "개인 지갑: " + wallets.getOrDefault(name, 1000L) + " EN | " + nation.name + " 국고: " + nation.treasury + " EN");
        return 1;
    }

    private static int deposit(CommandSourceStack source, long amount) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        Map<String, Nation> nations = NationStore.load(source.getServer());
        Nation nation = playerNation(source, player);
        if (nation == null) return fail(source, "국가에 가입해야 예금할 수 있습니다.");
        Map<String, Long> wallets = WalletStore.load(source.getServer());
        String name = player.getGameProfile().getName();
        long balance = wallets.getOrDefault(name, 1000L);
        if (amount > balance) return fail(source, "개인 지갑 잔액이 부족합니다.");
        wallets.put(name, balance - amount);
        nation.treasury += amount;
        WalletStore.save(source.getServer(), wallets);
        NationStore.save(source.getServer(), nations);
        success(source, amount + " EN을 국가 국고에 예금했습니다.");
        return 1;
    }

    private static int withdraw(CommandSourceStack source, long amount) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        Map<String, Nation> nations = NationStore.load(source.getServer());
        Nation nation = playerNation(source, player);
        if (nation == null) return fail(source, "국가에 가입해야 합니다.");
        String name = player.getGameProfile().getName();
        if (!nation.isFinanceOfficer(name)) return fail(source, "대통령 또는 재무 담당 장관만 국고에서 출금할 수 있습니다.");
        if (amount > nation.treasury) return fail(source, "국가 국고 잔액이 부족합니다.");
        Map<String, Long> wallets = WalletStore.load(source.getServer());
        long balance = wallets.getOrDefault(name, 1000L);
        wallets.put(name, balance + amount);
        nation.treasury -= amount;
        WalletStore.save(source.getServer(), wallets);
        NationStore.save(source.getServer(), nations);
        success(source, amount + " EN을 출금했습니다. 개인 지갑: " + (balance + amount) + " EN");
        return 1;
    }

    private static int ally(CommandSourceStack source, String targetRaw, boolean add) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        Map<String, Nation> nations = NationStore.load(source.getServer());
        Nation own = playerNation(source, player);
        Nation target = nations.get(normalize(targetRaw));
        if (own == null) return fail(source, "국가에 가입해야 외교할 수 있습니다.");
        if (!own.isExecutive(player.getGameProfile().getName())) return fail(source, "지도자 또는 대통령만 외교 관계를 변경할 수 있습니다.");
        if (target == null) return fail(source, "상대 국가를 찾을 수 없습니다.");
        String ownKey = normalize(own.name), targetKey = normalize(target.name);
        if (ownKey.equals(targetKey)) return fail(source, "자국과 동맹을 맺을 수 없습니다.");
        if (add && own.wars.contains(targetKey)) return fail(source, "전쟁 중인 국가와는 먼저 평화협정을 맺어야 합니다.");
        if (add) {
            addIgnoreCase(own.allies, targetKey);
            addIgnoreCase(target.allies, ownKey);
            success(source, target.name + " 국가와 동맹 관계를 수립했습니다.");
        } else {
            removeIgnoreCase(own.allies, targetKey);
            removeIgnoreCase(target.allies, ownKey);
            success(source, target.name + " 국가와의 동맹을 종료했습니다.");
        }
        NationStore.save(source.getServer(), nations);
        return 1;
    }

    private static int war(CommandSourceStack source, String targetRaw, boolean declare) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        Map<String, Nation> nations = NationStore.load(source.getServer());
        Nation own = playerNation(source, player);
        Nation target = nations.get(normalize(targetRaw));
        if (own == null) return fail(source, "국가에 가입해야 전쟁을 선포할 수 있습니다.");
        if (!own.isExecutive(player.getGameProfile().getName())
                && !Nation.equalsIgnoreCase(own.government.get("defense"), player.getGameProfile().getName())) {
            return fail(source, "지도자, 대통령 또는 국방 장관만 전쟁을 선포할 수 있습니다.");
        }
        if (target == null) return fail(source, "상대 국가를 찾을 수 없습니다.");
        String ownKey = normalize(own.name), targetKey = normalize(target.name);
        if (ownKey.equals(targetKey)) return fail(source, "자국에 전쟁을 선포할 수 없습니다.");
        if (declare) {
            removeIgnoreCase(own.allies, targetKey);
            removeIgnoreCase(target.allies, ownKey);
            addIgnoreCase(own.wars, targetKey);
            addIgnoreCase(target.wars, ownKey);
            success(source, target.name + " 국가에 전쟁을 선포했습니다. 서로의 영토에서 /nation claim으로 점령전을 진행할 수 있습니다.");
        } else {
            removeIgnoreCase(own.wars, targetKey);
            removeIgnoreCase(target.wars, ownKey);
            success(source, target.name + " 국가와 평화 상태로 전환했습니다.");
        }
        NationStore.save(source.getServer(), nations);
        return 1;
    }

    private static int militaryHelp(CommandSourceStack source) {
        success(source, "군사 시스템은 별도 모드 연동 방식으로 준비 중입니다.");
        success(source, "추천: Just Enough Guns New 1.8.2 + GeckoLib 4.8.3 (NeoForge 1.21.4 호환 빌드).");
        success(source, "총기·탄약·지상차량·군함·항공기는 서버와 접속자 클라이언트 모두 동일 모드를 설치해야 합니다.");
        success(source, "자세한 내용: docs/MILITARY_AND_WEBMAP.md");
        return 1;
    }

    private static int help(CommandSourceStack source) {
        success(source, "===== Earth Nations 명령어 =====");
        success(source, "/nation create <name> | join <nation> | leave | list | info <nation>");
        success(source, "/nation town create <name> | town list");
        success(source, "/nation claim | unclaim | map");
        success(source, "/nation president set <player> | government appoint <finance|defense|foreign|interior> <player>");
        success(source, "/nation tax set <percent> | tax pay <amount> | tax info");
        success(source, "/nation bank balance | bank deposit <amount> | bank withdraw <amount>");
        success(source, "/nation ally add/remove <nation> | war declare/peace <nation>");
        success(source, "/nation military");
        return 1;
    }

    private static Nation playerNation(CommandSourceStack source, ServerPlayer player) {
        return findNationFor(NationStore.load(source.getServer()), player.getGameProfile().getName());
    }

    private static Nation findNationFor(Map<String, Nation> nations, String playerName) {
        return nations.values().stream().filter(n -> n.hasMember(playerName)).findFirst().orElse(null);
    }

    private static String displayRelations(List<String> keys, Map<String, Nation> nations) {
        List<String> names = new ArrayList<>();
        for (String key : keys) {
            Nation nation = nations.get(key);
            names.add(nation == null ? key : nation.name);
        }
        return names.isEmpty() ? "없음" : String.join(", ", names);
    }

    private static void addIgnoreCase(List<String> values, String value) {
        if (values.stream().noneMatch(existing -> existing.equalsIgnoreCase(value))) values.add(value);
    }

    private static void removeIgnoreCase(List<String> values, String value) {
        values.removeIf(existing -> existing.equalsIgnoreCase(value));
    }

    private static String cleanName(String value) { return value.trim(); }
    private static boolean validName(String value) { return value.length() >= 2 && value.length() <= 24; }
    private static String normalize(String value) { return value.toLowerCase(Locale.ROOT); }

    private static void success(CommandSourceStack source, String message) {
        source.sendSuccess(() -> Component.literal(message), false);
    }

    private static int fail(CommandSourceStack source, String message) {
        source.sendFailure(Component.literal(message));
        return 0;
    }
}
