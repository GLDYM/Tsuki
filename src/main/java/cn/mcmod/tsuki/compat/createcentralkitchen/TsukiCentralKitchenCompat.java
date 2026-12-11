package cn.mcmod.tsuki.compat.createcentralkitchen;

import com.simibubi.create.api.packager.unpacking.UnpackingHandler;
import com.simibubi.create.api.registry.CreateRegistries;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmInteractionPointType;

import cn.mcmod.tsuki.Tsuki;
import cn.mcmod.tsuki.init.block.BlockRegistry;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Central Kitchen compatibility for Tsuki's cooking pot:
 * <ul>
 *   <li>mechanical arm interaction points (insert serving containers / extract meals)</li>
 *   <li>packager unpacking of item-based pot recipes</li>
 * </ul>
 */
public final class TsukiCentralKitchenCompat {
    private static final DeferredRegister<ArmInteractionPointType> ARM_POINT_TYPES =
            DeferredRegister.create(CreateRegistries.ARM_INTERACTION_POINT_TYPE, Tsuki.MODID);

    private TsukiCentralKitchenCompat() {
    }

    /** Must run during mod construction, before the arm point type registry event. */
    public static void registerArmPoints(IEventBus modEventBus) {
        ARM_POINT_TYPES.register(modEventBus);
        ARM_POINT_TYPES.register("cooking_pot", TsukiCookingPotArmInteractionPoint.Type::new);
    }

    public static void registerPackagerHandler() {
        UnpackingHandler.REGISTRY.register(BlockRegistry.COOKING_POT.get(),
                new TsukiCookingPotUnpackingHandler());
    }
}
