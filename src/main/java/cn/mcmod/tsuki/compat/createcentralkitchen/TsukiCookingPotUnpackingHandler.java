package cn.mcmod.tsuki.compat.createcentralkitchen;

import cn.mcmod.mmlib.fluid.FluidIngredient;
import cn.mcmod.tsuki.init.RecipeTypeRegistry;
import cn.mcmod.tsuki.recipe.CookingPotRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.Nullable;
import plus.dragons.createcentralkitchen.common.packager.ShapelessUnpackingHandler;

/**
 * Allows Create packagers to unpack a recipe's ingredients into Tsuki's cooking pot
 * through its top input inventory.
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

    @Override
    protected boolean acceptsRecipe(Level level, BlockPos pos, Recipe<?> recipe) {
        return recipe instanceof CookingPotRecipe cookingPot
                && cookingPot.getRequiredFluid() == FluidIngredient.EMPTY;
    }
}
