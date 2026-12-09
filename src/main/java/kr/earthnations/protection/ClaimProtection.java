package kr.earthnations.protection;

import kr.earthnations.data.Nation;
import kr.earthnations.data.NationStore;
import kr.earthnations.data.TerritoryStore;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;

import java.util.Map;

public final class ClaimProtection {
    private ClaimProtection() { }

    public static void onBreak(BlockEvent.BreakEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        Player player = event.getPlayer();
        if (!canEdit(level, event.getPos(), player)) {
            event.setCanceled(true);
            player.displayClientMessage(net.minecraft.network.chat.Component.literal("이 국가 영토에서는 블록을 파괴할 권한이 없습니다."), true);
        }
    }

    public static void onPlace(BlockEvent.EntityPlaceEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        if (!(event.getEntity() instanceof Player player)) return;
        if (!canEdit(level, event.getPos(), player)) {
            event.setCanceled(true);
            player.displayClientMessage(net.minecraft.network.chat.Component.literal("이 국가 영토에서는 블록을 설치할 권한이 없습니다."), true);
        }
    }

    public static void onRightClick(PlayerInteractEvent.RightClickBlock event) {
        if (event.getEntity().level().isClientSide()) return;
        if (!(event.getEntity().level() instanceof ServerLevel level)) return;
        Player player = event.getEntity();
        if (!canEdit(level, event.getPos(), player)) {
            event.setCanceled(true);
            player.displayClientMessage(net.minecraft.network.chat.Component.literal("이 국가 영토의 문·상자·장치에 접근할 권한이 없습니다."), true);
        }
    }

    private static boolean canEdit(ServerLevel level, net.minecraft.core.BlockPos position, Player player) {
        if (player.hasPermissions(2)) return true;
        String ownerKey = TerritoryStore.ownerAt(level, position);
        if (ownerKey == null) return true;
        if (!(player instanceof ServerPlayer serverPlayer)) return false;
        Map<String, Nation> nations = NationStore.load(level.getServer());
        Nation owner = nations.get(ownerKey);
        return owner != null && owner.hasMember(serverPlayer.getGameProfile().getName());
    }
}
