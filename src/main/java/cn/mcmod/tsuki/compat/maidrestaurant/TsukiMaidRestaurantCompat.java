package cn.mcmod.tsuki.compat.maidrestaurant;

import java.util.function.Supplier;

import com.mastermarisa.maid_restaurant.api.ICookCapability;
import com.mastermarisa.maid_restaurant.core.cook.CookCapabilityRegistry;

import cn.mcmod.tsuki.Tsuki;

public final class TsukiMaidRestaurantCompat {
    private TsukiMaidRestaurantCompat() {
    }

    public static void register() {
        register("cooking_pot", TsukiCookingPotCapability::new);
        register("chopping_board", TsukiChoppingBoardCapability::new);
        register("shaker", TsukiShakerCapability::new);
        register("fermenter", TsukiFermenterCapability::new);
        register("distiller", TsukiDistillerCapability::new);
        register("stone_mortar", TsukiStoneMortarCapability::new);
    }

    private static void register(String name, Supplier<ICookCapability> supplier) {
        try {
            CookCapabilityRegistry.register(supplier.get());
        } catch (Exception | LinkageError throwable) {
            Tsuki.getLogger().error("Failed to register Maid Restaurant capability {}", name, throwable);
        }
    }
}
