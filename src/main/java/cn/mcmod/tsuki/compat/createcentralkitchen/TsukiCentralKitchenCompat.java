package cn.mcmod.tsuki.compat.createcentralkitchen;

import com.simibubi.create.api.packager.unpacking.UnpackingHandler;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmInteractionPointType;

import cn.mcmod.tsuki.init.block.BlockRegistry;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.registries.DeferredHolder;
import plus.dragons.createcentralkitchen.common.registry.CCKArmInteractionPointTypes;

/**
 * Central Kitchen compatibility for Tsuki's cooking pot:
 * <ul>
 *   <li>mechanical arm interaction points (insert ingredients / extract meals)</li>
 *   <li>packager unpacking of item-based pot recipes</li>
 * </ul>
 */
public final class TsukiCentralKitchenCompat {
    private static final String MOD_ID = "create_central_kitchen";
    private static final DeferredHolder<ArmInteractionPointType, ArmInteractionPointType> COOKING_POT_ARM =
            CCKArmInteractionPointTypes.holder("tsuki_cooking_pot");

    private TsukiCentralKitchenCompat() {
    }

    public static boolean isLoaded() {
        return ModList.get().isLoaded(MOD_ID) && ModList.get().isLoaded("create");
    }

    /** Must run during mod construction, before the arm point type registry event. */
    public static void registerArmPoints() {
        CCKArmInteractionPointTypes.register(COOKING_POT_ARM, TsukiCookingPotArmInteractionPoint.Type::new);
    }

    public static void registerPackagerHandler() {
        UnpackingHandler.REGISTRY.register(BlockRegistry.COOKING_POT.get(),
                new TsukiCookingPotUnpackingHandler());
    }
}
