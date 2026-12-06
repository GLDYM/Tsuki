package cn.mcmod.tsuki.event;

import cn.mcmod.tsuki.Tsuki;
import cn.mcmod.tsuki.network.payload.CookingPotStackingPayload;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/**
 * The cooking-pot stacking flag is stored in the player's persistent data, which
 * vanilla does not copy on respawn. Keep the flag across death and respawn until
 * the client resends it.
 */
@EventBusSubscriber(modid = Tsuki.MODID)
public final class CookingPotStackingEvents {
    private CookingPotStackingEvents() {
    }

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        CompoundTag old = event.getOriginal().getPersistentData();
        if (old.contains(CookingPotStackingPayload.KEY)) {
            player.getPersistentData().putBoolean(CookingPotStackingPayload.KEY,
                    old.getBoolean(CookingPotStackingPayload.KEY));
        }
    }
}
