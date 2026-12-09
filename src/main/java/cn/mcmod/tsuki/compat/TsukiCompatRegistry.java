package cn.mcmod.tsuki.compat;

import cn.mcmod.tsuki.Tsuki;
import cn.mcmod.tsuki.compat.ageratum.TsukiAgeratumCompat;
import cn.mcmod.tsuki.compat.createcentralkitchen.TsukiCentralKitchenCompat;
import cn.mcmod.tsuki.compat.guideme.TsukiGuideCompat;
import cn.mcmod.tsuki.compat.guideme.TsukiGuideMeCompat;
import cn.mcmod.tsuki.compat.kaleidoscopetavern.TavernShakerCompat;
import cn.mcmod.tsuki.compat.lithostitched.TsukiLithostitchedCompat;
import cn.mcmod.tsuki.compat.maidrestaurant.TsukiMaidRestaurantCompat;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;

/**
 * Single entry point for every optional mod integration.
 * <p>
 * Each block is guarded by {@link ModList} before the integration class is touched, so classes
 * whose dependencies are missing are never loaded. Add new integrations here instead of the main
 * mod class.
 */
public final class TsukiCompatRegistry {
    private TsukiCompatRegistry() {
    }

    /**
     * Runs during mod construction. Only integrations that have to be registered before common
     * setup belong here.
     */
    public static void init(IEventBus modEventBus) {
        if (isLoaded("create_central_kitchen", "create")) {
            runSafely("create_central_kitchen arm points",
                    () -> TsukiCentralKitchenCompat.registerArmPoints(modEventBus));
        }
        if (isLoaded("kaleidoscope_tavern")) {
            NeoForge.EVENT_BUS.addListener((OnDatapackSyncEvent event) -> TavernShakerCompat.clearCache());
        }
        if (isLoaded("farmersdelight") || isLoaded("kaleidoscope_cookery")) {
            NeoForge.EVENT_BUS.addListener(TsukiCookingPotCompatRecipes::onServerStarted);
            NeoForge.EVENT_BUS.addListener(TsukiCookingPotCompatRecipes::onDatapackSync);
        }
        initGuide();
    }

    /** Runs on {@link FMLCommonSetupEvent}. */
    public static void onCommonSetup(FMLCommonSetupEvent event) {
        if (isLoaded("lithostitched")) {
            event.enqueueWork(() -> runSafely("lithostitched", TsukiLithostitchedCompat::register));
        }
        if (isLoaded("create_central_kitchen", "create")) {
            event.enqueueWork(() -> runSafely("create_central_kitchen packager",
                    TsukiCentralKitchenCompat::registerPackagerHandler));
        }
        if (isLoaded("maid_restaurant", "touhou_little_maid")) {
            event.enqueueWork(() -> runSafely("maid_restaurant", TsukiMaidRestaurantCompat::register));
        }
    }

    private static void initGuide() {
        if (isLoaded("guideme")) {
            runSafely("guideme", TsukiGuideMeCompat::register);
        } else if (isLoaded("ageratum")) {
            runSafely("ageratum", TsukiAgeratumCompat::register);
        } else {
            runSafely("fallback guide", TsukiGuideCompat::register);
        }
    }

    private static void runSafely(String integration, Runnable action) {
        try {
            action.run();
        } catch (Exception | LinkageError throwable) {
            Tsuki.getLogger().error("Failed to initialize {} compatibility; continuing without it", integration,
                    throwable);
        }
    }

    private static boolean isLoaded(String... modIds) {
        for (String modId : modIds) {
            if (!ModList.get().isLoaded(modId)) {
                return false;
            }
        }
        return true;
    }
}
