package net.mehvahdjukaar.goated.platform;

import net.mehvahdjukaar.goated.Goated;
import net.mehvahdjukaar.goated.common.RamBreakingData;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/**
 * Author: MehVahdJukaar
 */
@Mod(Goated.MOD_ID)
public class GoatedForge {

    public GoatedForge(IEventBus bus) {
        Goated.commonInit();

        NeoForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void tickEvent(LevelTickEvent.Post event) {
        if (event.getLevel() instanceof ServerLevel level) {
            RamBreakingData.get(level).validateAll(level);
        }
    }
}
