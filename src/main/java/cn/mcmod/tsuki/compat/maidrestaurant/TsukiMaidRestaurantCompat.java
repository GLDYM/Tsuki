package cn.mcmod.tsuki.compat.maidrestaurant;

import com.mastermarisa.maid_restaurant.core.cook.CookCapabilityRegistry;

import net.neoforged.fml.ModList;

public final class TsukiMaidRestaurantCompat {
    private static final String MOD_ID = "maid_restaurant";

    private TsukiMaidRestaurantCompat() {
    }

    public static boolean isLoaded() {
        return ModList.get().isLoaded(MOD_ID) && ModList.get().isLoaded("touhou_little_maid");
    }

    public static void register() {
        CookCapabilityRegistry.register(new TsukiCookingPotCapability());
    }
}
