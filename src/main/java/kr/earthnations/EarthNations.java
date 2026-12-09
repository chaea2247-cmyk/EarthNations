package kr.earthnations;

import com.mojang.logging.LogUtils;
import kr.earthnations.command.NationCommands;
import kr.earthnations.economy.NationEconomy;
import kr.earthnations.protection.ClaimProtection;
import kr.earthnations.web.WebMapService;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

@Mod(EarthNations.MOD_ID)
public final class EarthNations {
    public static final String MOD_ID = "earthnations";
    public static final Logger LOGGER = LogUtils.getLogger();

    public EarthNations(IEventBus modEventBus, ModContainer modContainer) {
        NeoForge.EVENT_BUS.addListener(NationCommands::register);
        NeoForge.EVENT_BUS.addListener(ClaimProtection::onBreak);
        NeoForge.EVENT_BUS.addListener(ClaimProtection::onPlace);
        NeoForge.EVENT_BUS.addListener(ClaimProtection::onRightClick);
        NeoForge.EVENT_BUS.addListener(NationEconomy::onServerTick);
        NeoForge.EVENT_BUS.addListener(WebMapService::start);
        NeoForge.EVENT_BUS.addListener(WebMapService::stop);
        LOGGER.info("Earth Nations {} initialized for Minecraft 1.21.4", "0.3.0");
    }
}
