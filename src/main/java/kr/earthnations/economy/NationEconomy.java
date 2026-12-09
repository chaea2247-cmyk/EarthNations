package kr.earthnations.economy;

import kr.earthnations.data.Nation;
import kr.earthnations.data.NationStore;
import kr.earthnations.data.WalletStore;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.Map;

public final class NationEconomy {
    private NationEconomy() { }

    public static void onServerTick(ServerTickEvent.Post event) {
        var server = event.getServer();
        long worldDay = Math.max(0L, server.overworld().getDayTime() / 24000L);
        Map<String, Nation> nations = NationStore.load(server);
        Map<String, Long> wallets = WalletStore.load(server);
        boolean nationsChanged = false;
        boolean walletsChanged = false;

        for (Nation nation : nations.values()) {
            nation.normalizeAfterLoad();
            if (worldDay <= nation.lastTaxDay) continue;

            if (nation.taxRate > 0.0) {
                for (String member : nation.members) {
                    long balance = wallets.getOrDefault(member, 1000L);
                    if (balance <= 0) continue;
                    long tax = Math.min(balance, Math.max(0L, Math.round(balance * nation.taxRate / 100.0)));
                    if (tax == 0) continue;
                    wallets.put(member, balance - tax);
                    nation.treasury = Math.addExact(nation.treasury, tax);
                    walletsChanged = true;
                }
            }
            nation.lastTaxDay = worldDay;
            nationsChanged = true;
        }

        if (walletsChanged) WalletStore.save(server, wallets);
        if (nationsChanged) NationStore.save(server, nations);
    }
}
