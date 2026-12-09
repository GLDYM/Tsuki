package cn.mcmod.tsuki.compat.kaleidoscopetavern;

import cn.mcmod.tsuki.Tsuki;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RecipesUpdatedEvent;

/**
 * Client recipe updates mutate the existing {@link net.minecraft.world.item.crafting.RecipeManager}
 * in place, so {@link TavernShakerCompat}'s identity-based cache cannot notice a {@code /reload}
 * on its own.
 */
@EventBusSubscriber(modid = Tsuki.MODID, value = Dist.CLIENT)
public final class TavernShakerClientEvents {
    private TavernShakerClientEvents() {
    }

    @SubscribeEvent
    public static void onRecipesUpdated(RecipesUpdatedEvent event) {
        if (ModList.get().isLoaded(TavernShakerCompat.MOD_ID)) {
            TavernShakerCompat.clearCache();
        }
    }
}
