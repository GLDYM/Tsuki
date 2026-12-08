package cn.mcmod.tsuki.compat.createcentralkitchen;

import cn.mcmod.tsuki.init.RecipeTypeRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.Nullable;
import plus.dragons.createcentralkitchen.common.packager.ShapelessUnpackingHandler;

/**
 * Allows Create packagers to unpack a recipe's item ingredients into Tsuki's cooking pot
 * through its top input inventory.
 * <p>
 * Recipes are not filtered by their fluid requirement: the packager only ships the item
 * ingredients, while the fluid can be supplied separately (for example by Create Fluid
 * Logistics' fluid packages).
 */
public final class TsukiCookingPotUnpackingHandler extends ShapelessUnpackingHandler {
    public TsukiCookingPotUnpackingHandler() {
        super(0, 9);
    }

    @Override
    protected @Nullable IItemHandler getInventory(Level level, BlockPos pos, Direction side) {
        return level.getCapability(Capabilities.ItemHandler.BLOCK, pos, Direction.UP);
    }

    @Override
    protected RecipeType<?> getRecipeType() {
        return RecipeTypeRegistry.COOKING_RECIPE_TYPE.get();
    }
}
