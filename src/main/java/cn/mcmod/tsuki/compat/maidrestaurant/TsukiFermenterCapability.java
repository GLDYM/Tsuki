package cn.mcmod.tsuki.compat.maidrestaurant;

import cn.mcmod.tsuki.block.entity.FermenterBlockEntity;
import cn.mcmod.tsuki.init.RecipeTypeRegistry;
import cn.mcmod.tsuki.init.item.BlockItemRegistry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.crafting.Recipe;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Lets Maid Restaurant use the Tsuki fermenter as a work block. The maid supplies item
 * ingredients and takes item outputs; the input fluid must already be in the tank.
 */
public final class TsukiFermenterCapability
        extends AbstractTsukiSlotMachineCapability<FermenterBlockEntity> {
    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath("tsuki", "fermenter");

    public TsukiFermenterCapability() {
        super(ID, BlockItemRegistry.FERMENTER.get().getDefaultInstance(),
                RecipeTypeRegistry.FERMENTER_RECIPE_TYPE.get(), FermenterBlockEntity.class,
                0, 3, 3, 3);
    }

    @Override
    protected ItemStackHandler getInventory(FermenterBlockEntity blockEntity) {
        return blockEntity.getInventory();
    }

    @Override
    protected boolean isUsable(ServerLevel level, FermenterBlockEntity blockEntity) {
        return true;
    }

    @Override
    protected boolean hasRequiredEnvironment(ServerLevel level, FermenterBlockEntity blockEntity, Recipe<?> recipe) {
        if (recipe instanceof cn.mcmod.tsuki.recipe.FermenterRecipe fermenterRecipe) {
            return matchesRequiredFluid(fermenterRecipe.getRequiredFluid(),
                    blockEntity.getInputFluidTank().getFluid());
        }
        return false;
    }
}
