package cn.mcmod.tsuki.compat.maidrestaurant;

import cn.mcmod.tsuki.block.entity.StoneMortarBlockEntity;
import cn.mcmod.tsuki.init.RecipeTypeRegistry;
import cn.mcmod.tsuki.init.item.BlockItemRegistry;
import cn.mcmod.tsuki.recipe.StoneMortarRecipe;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Lets Maid Restaurant use the Tsuki stone mortar as a work block. The mortar uses a single
 * input stack with a recipe-defined count, so this capability overrides both the required
 * count and the ingredient count reported to the maid.
 */
public final class TsukiStoneMortarCapability
        extends AbstractTsukiSlotMachineCapability<StoneMortarBlockEntity> {
    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath("tsuki", "stone_mortar");

    public TsukiStoneMortarCapability() {
        super(ID, BlockItemRegistry.STONE_MORTAR.get().getDefaultInstance(),
                RecipeTypeRegistry.STONE_MORTAR_RECIPE_TYPE.get(), StoneMortarBlockEntity.class,
                0, 4, 4, 2);
    }

    @Override
    protected ItemStackHandler getInventory(StoneMortarBlockEntity blockEntity) {
        return blockEntity.getInventory();
    }

    @Override
    protected boolean isUsable(ServerLevel level, StoneMortarBlockEntity blockEntity) {
        return true;
    }

    @Override
    protected int requiredCount(Recipe<?> recipe, Ingredient ingredient, int ingredientIndex) {
        return recipe instanceof StoneMortarRecipe mortarRecipe ? Math.max(1, mortarRecipe.getInputCount()) : 1;
    }

    @Override
    public int getIngredientCount(Recipe<?> recipe, int output,
            com.mastermarisa.maid_restaurant.core.recipe.IngredientStack stack, RegistryAccess registries) {
        int count = super.getIngredientCount(recipe, output, stack, registries);
        if (recipe instanceof StoneMortarRecipe mortarRecipe) {
            return count * Math.max(1, mortarRecipe.getInputCount());
        }
        return count;
    }
}
