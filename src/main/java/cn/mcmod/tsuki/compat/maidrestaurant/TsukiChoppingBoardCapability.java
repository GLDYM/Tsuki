package cn.mcmod.tsuki.compat.maidrestaurant;

import java.util.ArrayList;
import java.util.List;

import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.mastermarisa.maid_restaurant.api.CookResult;
import com.mastermarisa.maid_restaurant.api.ICookCapability;
import com.mastermarisa.maid_restaurant.core.recipe.IngredientStack;
import com.mastermarisa.maid_restaurant.core.tree.RecipeNode;
import com.mastermarisa.maid_restaurant.core.world.CountedItem;
import com.mastermarisa.maid_restaurant.core.world.LevelRecipeLookup;
import com.mastermarisa.maid_restaurant.core.world.WorldContext;
import com.mastermarisa.maid_restaurant.utils.IngredientUtil;
import com.mastermarisa.maid_restaurant.utils.InvUtil;

import cn.mcmod.tsuki.block.entity.ChoppingBoardBlockEntity;
import cn.mcmod.tsuki.init.RecipeTypeRegistry;
import cn.mcmod.tsuki.init.item.BlockItemRegistry;
import cn.mcmod.tsuki.recipe.ChoppingRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * Lets Maid Restaurant use the Tsuki chopping board. The board is a plain
 * single-item block; the maid brings the tool and the item, and the capability
 * injects the produced stacks directly into the maid instead of dropping them.
 */
public final class TsukiChoppingBoardCapability implements ICookCapability {
    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath("tsuki", "chopping_board");

    @Override
    public ResourceLocation getID() {
        return ID;
    }

    @Override
    public ItemStack getIcon() {
        return BlockItemRegistry.CHOPPING_BOARD.get().getDefaultInstance();
    }

    @Override
    public RecipeType<?> getRecipeType() {
        return RecipeTypeRegistry.CHOPPING_RECIPE_TYPE.get();
    }

    @Override
    public List<Ingredient> getRequiredIngredients(Recipe<?> recipe) {
        List<Ingredient> ingredients = new ArrayList<>(ICookCapability.super.getRequiredIngredients(recipe));
        if (recipe instanceof ChoppingRecipe chopping && chopping.getTool() != null && !chopping.getTool().isEmpty()) {
            ingredients.add(chopping.getTool());
        }
        return ingredients;
    }

    @Override
    public int getIngredientCount(Recipe<?> recipe, int output, IngredientStack stack, RegistryAccess registries) {
        if (recipe instanceof ChoppingRecipe chopping && chopping.getTool() != null
                && IngredientUtil.equals(stack.getIngredient(), chopping.getTool())) {
            return 1;
        }
        return ICookCapability.super.getIngredientCount(recipe, output, stack, registries);
    }

    @Override
    public List<CountedItem> getExistedInputs(ServerLevel level, BlockPos pos, RecipeNode node) {
        if (level.getBlockEntity(pos) instanceof ChoppingBoardBlockEntity board && !board.getStoredItem().isEmpty()) {
            return List.of(CountedItem.of(board.getStoredItem()));
        }
        return List.of();
    }

    @Override
    public boolean isValidWorkBlock(ServerLevel level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof ChoppingBoardBlockEntity;
    }

    @Override
    public CookResult cookTick(ServerLevel level, EntityMaid maid, BlockPos pos, RecipeNode node) {
        if (!(level.getBlockEntity(pos) instanceof ChoppingBoardBlockEntity board)) {
            return CookResult.INTERRUPTED;
        }
        if (!(node.getRecipe(LevelRecipeLookup.of(level)) instanceof ChoppingRecipe recipe)) {
            return CookResult.INTERRUPTED;
        }

        Ingredient input = recipe.getIngredients().stream().filter(ingredient -> !ingredient.isEmpty())
                .findFirst().orElse(Ingredient.EMPTY);
        if (input.isEmpty()) {
            return CookResult.INTERRUPTED;
        }

        IItemHandler maidInv = maid.getAvailableInv(false);
        if (board.getStoredItem().isEmpty()) {
            List<ItemStack> extracted = InvUtil.extractFull(maidInv, 1, input, false);
            if (extracted.isEmpty() || !board.addItem(extracted.getFirst())) {
                return CookResult.INTERRUPTED;
            }
            maid.swing(InteractionHand.MAIN_HAND);
            return CookResult.PROGRESS;
        }

        if (!input.test(board.getStoredItem())) {
            InvUtil.getItemToMaid(maid, board.removeItem());
            maid.swing(InteractionHand.MAIN_HAND);
            return CookResult.PROGRESS;
        }

        Ingredient tool = recipe.getTool();
        if (tool == null || tool.isEmpty()) {
            return CookResult.INTERRUPTED;
        }
        int toolSlot = InvUtil.findSlot(maidInv, tool);
        if (toolSlot < 0) {
            return CookResult.INTERRUPTED;
        }
        if (!tool.test(maid.getMainHandItem())) {
            InvUtil.exchangeToHand(maid, InteractionHand.MAIN_HAND, toolSlot);
        }

        List<ItemStack> results = board.processStoredItemUsingToolForAutomation(maid.getMainHandItem());
        if (results.isEmpty()) {
            maid.swing(InteractionHand.MAIN_HAND);
            return CookResult.PROGRESS;
        }
        for (ItemStack result : results) {
            InvUtil.getItemToMaid(maid, result);
        }
        maid.swing(InteractionHand.MAIN_HAND);
        return node.isFinished(WorldContext.of(maid, level)) ? CookResult.DONE : CookResult.PROGRESS;
    }

    @Override
    public int getTickInterval() {
        return 5;
    }
}
