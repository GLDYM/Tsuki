package cn.mcmod.tsuki.compat;

import cn.mcmod.tsuki.compat.ageratum.TsukiAgeratumCompat;
import cn.mcmod.tsuki.compat.createcentralkitchen.TsukiCentralKitchenCompat;
import cn.mcmod.tsuki.compat.guideme.TsukiGuideCompat;
import cn.mcmod.tsuki.compat.guideme.TsukiGuideMeCompat;
import cn.mcmod.tsuki.compat.lithostitched.TsukiLithostitchedCompat;
import cn.mcmod.tsuki.compat.maidrestaurant.TsukiMaidRestaurantCompat;
import net.neoforged.fml.ModList;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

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
    public static void init() {
        if (isLoaded("create_central_kitchen", "create")) {
            TsukiCentralKitchenCompat.registerArmPoints();
        }
        initGuide();
    }

    /** Runs on {@link FMLCommonSetupEvent}. */
    public static void onCommonSetup(FMLCommonSetupEvent event) {
        if (isLoaded("lithostitched")) {
            event.enqueueWork(TsukiLithostitchedCompat::register);
        }
        if (isLoaded("create_central_kitchen", "create")) {
            event.enqueueWork(TsukiCentralKitchenCompat::registerPackagerHandler);
        }
        if (isLoaded("maid_restaurant", "touhou_little_maid")) {
            event.enqueueWork(TsukiMaidRestaurantCompat::register);
        }
    }

    private static void initGuide() {
        if (isLoaded("guideme")) {
            TsukiGuideMeCompat.register();
        } else if (isLoaded("ageratum")) {
            TsukiAgeratumCompat.register();
        } else {
            TsukiGuideCompat.register();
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
