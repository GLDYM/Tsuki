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
import com.mastermarisa.maid_restaurant.utils.InvUtil;

import cn.mcmod.tsuki.init.RecipeTypeRegistry;
import cn.mcmod.tsuki.init.item.DrinkRegistry;
import cn.mcmod.tsuki.item.drink.ShakerDataHelper;
import cn.mcmod.tsuki.recipe.ShakerRecipe;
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
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Lets Maid Restaurant use the Tsuki shaker. The shaker is an item, so the
 * "work block" is virtual and always at the maid's position.
 */
public final class TsukiShakerCapability implements ICookCapability {
    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath("tsuki", "shaker");

    @Override
    public ResourceLocation getID() {
        return ID;
    }

    @Override
    public ItemStack getIcon() {
        return DrinkRegistry.SHAKER.get().getDefaultInstance();
    }

    @Override
    public RecipeType<?> getRecipeType() {
        return RecipeTypeRegistry.SHAKER_RECIPE_TYPE.get();
    }

    @Override
    public List<CountedItem> getExistedInputs(ServerLevel level, BlockPos pos, RecipeNode node) {
        return List.of();
    }

    @Override
    public BlockPos searchWorkBlock(ServerLevel level, com.mastermarisa.maid_restaurant.data.zone.AbstractZone zone,
            EntityMaid maid) {
        return findShakerStack(maid).isEmpty() ? null : maid.blockPosition().above();
    }

    @Override
    public boolean isValidWorkBlock(ServerLevel level, BlockPos pos) {
        return true;
    }

    @Override
    public CookResult cookTick(ServerLevel level, EntityMaid maid, BlockPos pos, RecipeNode node) {
        ItemStack shakerStack = findShaker(maid);
        if (shakerStack.isEmpty()) {
            return CookResult.INTERRUPTED;
        }

        ItemStackHandler inventory = ShakerDataHelper.createInventory();
        ShakerDataHelper.load(shakerStack, inventory, level.registryAccess());

        ItemStack output = inventory.getStackInSlot(ShakerDataHelper.SLOT_OUTPUT);
        if (!output.isEmpty()) {
            InvUtil.getItemToMaid(maid, output.copy());
            inventory.setStackInSlot(ShakerDataHelper.SLOT_OUTPUT, ItemStack.EMPTY);
            ShakerDataHelper.save(shakerStack, inventory, 0, "", false, level.registryAccess());
            maid.swing(InteractionHand.MAIN_HAND);
            return node.isFinished(WorldContext.of(maid, level)) ? CookResult.DONE : CookResult.PROGRESS;
        }

        if (!(node.getRecipe(LevelRecipeLookup.of(level)) instanceof ShakerRecipe recipe)) {
            return CookResult.INTERRUPTED;
        }
        if (recipe.getIngredients().isEmpty()) {
            return CookResult.INTERRUPTED;
        }

        IItemHandler maidInv = maid.getAvailableInv(false);
        if (!prepareInputs(maid, maidInv, inventory, recipe.getIngredients())) {
            return CookResult.INTERRUPTED;
        }

        String recipeId = recipe.getId() == null ? "" : recipe.getId().toString();
        String lockedRecipeId = ShakerDataHelper.loadLockedRecipe(shakerStack);
        int shakeProgress = recipeId.equals(lockedRecipeId) ? ShakerDataHelper.loadShakeProgress(shakerStack) : 0;
        shakeProgress++;

        if (shakeProgress < recipe.getShakeCount()) {
            ShakerDataHelper.save(shakerStack, inventory, shakeProgress, recipeId, false, level.registryAccess());
            maid.swing(InteractionHand.MAIN_HAND);
            return CookResult.PROGRESS;
        }

        ItemStack result = recipe.getResultItem(level.registryAccess()).copy();
        if (result.isEmpty()) {
            return CookResult.INTERRUPTED;
        }
        inventory.setStackInSlot(ShakerDataHelper.SLOT_OUTPUT, result);
        for (int slot = ShakerDataHelper.SLOT_INPUT_START; slot < ShakerDataHelper.SLOT_INPUT_START
                + ShakerDataHelper.SLOT_INPUT_COUNT; slot++) {
            inventory.setStackInSlot(slot, ItemStack.EMPTY);
        }
        ShakerDataHelper.save(shakerStack, inventory, 0, "", false, level.registryAccess());
        maid.swing(InteractionHand.MAIN_HAND);
        return node.isFinished(WorldContext.of(maid, level)) ? CookResult.DONE : CookResult.PROGRESS;
    }

    private static ItemStack findShakerStack(EntityMaid maid) {
        if (maid.getMainHandItem().is(DrinkRegistry.SHAKER.get())) {
            return maid.getMainHandItem();
        }
        IItemHandler maidInv = maid.getAvailableInv(false);
        int slot = InvUtil.findSlot(maidInv, Ingredient.of(DrinkRegistry.SHAKER.get()));
        return slot < 0 ? ItemStack.EMPTY : maidInv.getStackInSlot(slot);
    }

    private static ItemStack findShaker(EntityMaid maid) {
        if (maid.getMainHandItem().is(DrinkRegistry.SHAKER.get())) {
            return maid.getMainHandItem();
        }
        IItemHandler maidInv = maid.getAvailableInv(false);
        int slot = InvUtil.findSlot(maidInv, Ingredient.of(DrinkRegistry.SHAKER.get()));
        if (slot < 0) {
            return ItemStack.EMPTY;
        }
        InvUtil.exchangeToHand(maid, InteractionHand.MAIN_HAND, slot);
        return maid.getMainHandItem();
    }

    private static boolean prepareInputs(EntityMaid maid, IItemHandler maidInv, ItemStackHandler inventory,
            List<Ingredient> recipeIngredients) {
        List<Ingredient> ingredients = recipeIngredients.stream()
                .filter(ingredient -> !ingredient.isEmpty())
                .toList();
        if (ingredients.isEmpty() || ingredients.size() > ShakerDataHelper.SLOT_INPUT_COUNT) {
            return false;
        }

        boolean[] matched = new boolean[ingredients.size()];
        int nonEmpty = 0;
        boolean valid = true;
        for (int slot = ShakerDataHelper.SLOT_INPUT_START; slot < ShakerDataHelper.SLOT_INPUT_START
                + ShakerDataHelper.SLOT_INPUT_COUNT; slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (stack.isEmpty()) {
                continue;
            }
            nonEmpty++;
            boolean found = false;
            for (int i = 0; i < ingredients.size(); i++) {
                if (!matched[i] && ingredients.get(i).test(stack)) {
                    matched[i] = true;
                    found = true;
                    break;
                }
            }
            if (!found) {
                valid = false;
            }
        }

        if (valid && nonEmpty == ingredients.size()) {
            return true;
        }

        // Gather everything first. If an ingredient is missing, put the already
        // gathered items back instead of losing them or duplicating the shaker's
        // existing contents.
        List<ItemStack> gathered = new ArrayList<>();
        for (Ingredient ingredient : ingredients) {
            List<ItemStack> extracted = InvUtil.extractFull(maidInv, 1, ingredient, false);
            if (extracted.isEmpty()) {
                for (ItemStack stack : gathered) {
                    InvUtil.getItemToMaid(maid, stack);
                }
                return false;
            }
            gathered.add(extracted.getFirst().copyWithCount(1));
        }

        for (int slot = ShakerDataHelper.SLOT_INPUT_START; slot < ShakerDataHelper.SLOT_INPUT_START
                + ShakerDataHelper.SLOT_INPUT_COUNT; slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (!stack.isEmpty()) {
                InvUtil.getItemToMaid(maid, inventory.extractItem(slot, stack.getCount(), false));
            }
        }

        int slot = ShakerDataHelper.SLOT_INPUT_START;
        for (ItemStack stack : gathered) {
            inventory.setStackInSlot(slot++, stack);
        }
        return true;
    }

    @Override
    public int getTickInterval() {
        return 20;
    }
}
