package cn.mcmod.tsuki.compat.maidrestaurant;

import cn.mcmod.tsuki.block.entity.DistillerBlockEntity;
import cn.mcmod.tsuki.init.RecipeTypeRegistry;
import cn.mcmod.tsuki.init.item.BlockItemRegistry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.crafting.Recipe;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Lets Maid Restaurant use the Tsuki distiller as a work block. The maid supplies item
 * ingredients and takes item outputs; the distiller must be heated and the input fluid must
 * already be in the tank.
 */
public final class TsukiDistillerCapability
        extends AbstractTsukiSlotMachineCapability<DistillerBlockEntity> {
    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath("tsuki", "distiller");

    public TsukiDistillerCapability() {
        super(ID, BlockItemRegistry.DISTILLER.get().getDefaultInstance(),
                RecipeTypeRegistry.DISTILLER_RECIPE_TYPE.get(), DistillerBlockEntity.class,
                0, 3, 3, 3);
    }

    @Override
    protected ItemStackHandler getInventory(DistillerBlockEntity blockEntity) {
        return blockEntity.getInventory();
    }

    @Override
    protected boolean isUsable(ServerLevel level, DistillerBlockEntity blockEntity) {
        return blockEntity.isHeated();
    }

    @Override
    protected boolean hasRequiredEnvironment(ServerLevel level, DistillerBlockEntity blockEntity, Recipe<?> recipe) {
        if (recipe instanceof cn.mcmod.tsuki.recipe.DistillerRecipe distillerRecipe) {
            return blockEntity.isHeated()
                    && matchesRequiredFluid(distillerRecipe.getRequiredFluid(),
                            blockEntity.getInputFluidTank().getFluid());
        }
        return false;
    }
}
