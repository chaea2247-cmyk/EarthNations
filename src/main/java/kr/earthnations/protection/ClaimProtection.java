package kr.earthnations.protection;

import kr.earthnations.data.Nation;
import kr.earthnations.data.NationStore;
import kr.earthnations.data.TerritoryStore;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.level.BlockEvent;

import java.util.Map;

public final class ClaimProtection {
    private ClaimProtection() { }

    public static void onBreak(BlockEvent.BreakEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        Player player = event.getPlayer();
        if (player.hasPermissions(2)) return;
        String ownerKey = TerritoryStore.ownerAt(level, event.getPos());
        if (ownerKey == null) return;
        if (player instanceof ServerPlayer serverPlayer && canBuild(level, ownerKey, serverPlayer.getGameProfile().getName())) return;
        event.setCanceled(true);
        player.displayClientMessage(net.minecraft.network.chat.Component.literal("이 청크는 다른 국가가 소유하고 있어 블록을 파괴할 수 없습니다."), true);
    }

    public static void onPlace(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        if (!(event.getEntity() instanceof Player player)) return;
        if (player.hasPermissions(2)) return;
        String ownerKey = TerritoryStore.ownerAt(level, event.getPos());
        if (ownerKey == null) return;
        if (player instanceof ServerPlayer serverPlayer && canBuild(level, ownerKey, serverPlayer.getGameProfile().getName())) return;
        event.setCanceled(true);
        player.displayClientMessage(net.minecraft.network.chat.Component.literal("이 청크는 다른 국가가 소유하고 있어 블록을 설치할 수 없습니다."), true);
    }

    private static boolean canBuild(ServerLevel level, String nationKey, String playerName) {
        Map<String, Nation> nations = NationStore.load(level.getServer());
        Nation owner = nations.get(nationKey);
        return owner != null && owner.hasMember(playerName);
    }
}
