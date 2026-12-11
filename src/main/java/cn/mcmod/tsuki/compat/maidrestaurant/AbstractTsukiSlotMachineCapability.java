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

import cn.mcmod.mmlib.fluid.FluidIngredient;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Shared implementation for Maid Restaurant capabilities backed by a Tsuki block entity that has
 * separate input and output item slots. Subclasses only describe the machine-specific parts
 * (inventory, environment and slot ranges).
 */
abstract class AbstractTsukiSlotMachineCapability<T extends BlockEntity> implements ICookCapability {
    private final ResourceLocation id;
    private final ItemStack icon;
    private final RecipeType<?> recipeType;
    private final Class<T> blockEntityClass;
    private final int inputStart;
    private final int inputCount;
    private final int outputStart;
    private final int outputCount;

    protected AbstractTsukiSlotMachineCapability(ResourceLocation id, ItemStack icon, RecipeType<?> recipeType,
            Class<T> blockEntityClass, int inputStart, int inputCount, int outputStart, int outputCount) {
        this.id = id;
        this.icon = icon;
        this.recipeType = recipeType;
        this.blockEntityClass = blockEntityClass;
        this.inputStart = inputStart;
        this.inputCount = inputCount;
        this.outputStart = outputStart;
        this.outputCount = outputCount;
    }

    @Override
    public ResourceLocation getID() {
        return id;
    }

    @Override
    public ItemStack getIcon() {
        return icon;
    }

    @Override
    public RecipeType<?> getRecipeType() {
        return recipeType;
    }

    protected abstract ItemStackHandler getInventory(T blockEntity);

    /** Whether the block is currently usable (for example, it has heat). */
    protected abstract boolean isUsable(ServerLevel level, T blockEntity);

    /** Whether the recipe's environment (such as a required fluid) is currently satisfied. */
    protected boolean hasRequiredEnvironment(ServerLevel level, T blockEntity, Recipe<?> recipe) {
        return true;
    }

    /** How many items of one ingredient a single craft consumes. */
    protected int requiredCount(Recipe<?> recipe, Ingredient ingredient, int ingredientIndex) {
        return 1;
    }

    protected static boolean matchesRequiredFluid(FluidIngredient required, FluidStack fluid) {
        if (required == FluidIngredient.EMPTY) {
            return fluid.isEmpty();
        }
        return required.test(fluid);
    }

    @Override
    public List<Ingredient> getRequiredIngredients(Recipe<?> recipe) {
        return recipe.getIngredients().stream().filter(ingredient -> !ingredient.isEmpty()).toList();
    }

    @Override
    public List<CountedItem> getExistedInputs(ServerLevel level, BlockPos pos, RecipeNode node) {
        List<CountedItem> inputs = new ArrayList<>();
        if (level.getBlockEntity(pos) instanceof BlockEntity blockEntity && blockEntityClass.isInstance(blockEntity)) {
            ItemStackHandler inventory = getInventory(blockEntityClass.cast(blockEntity));
            for (int slot = inputStart; slot < inputStart + inputCount; slot++) {
                ItemStack stack = inventory.getStackInSlot(slot);
                if (!stack.isEmpty()) {
                    inputs.add(CountedItem.of(stack));
                }
            }
        }
        return inputs;
    }

    @Override
    public boolean isValidWorkBlock(ServerLevel level, BlockPos pos) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (!blockEntityClass.isInstance(blockEntity)) {
            return false;
        }
        T machine = blockEntityClass.cast(blockEntity);
        return isUsable(level, machine) || hasOutputs(getInventory(machine));
    }

    private boolean hasOutputs(ItemStackHandler inventory) {
        for (int slot = outputStart; slot < outputStart + outputCount; slot++) {
            if (!inventory.getStackInSlot(slot).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    @Override
    public CookResult cookTick(ServerLevel level, EntityMaid maid, BlockPos pos, RecipeNode node) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (!blockEntityClass.isInstance(blockEntity)) {
            return CookResult.INTERRUPTED;
        }
        T machine = blockEntityClass.cast(blockEntity);

        IItemHandler maidInventory = maid.getAvailableInv(false);
        ItemStackHandler inventory = getInventory(machine);
        Recipe<?> recipe = node.getRecipe(LevelRecipeLookup.of(level));
        int required = node.calculateCount(WorldContext.of(maid, level));

        // Finished outputs must remain recoverable even if the machine has
        // cooled down or its fluid/environment requirement changed.
        int moved = moveOutputs(maid, maidInventory, inventory, node);
        if (moved > 0) {
            maid.swing(InteractionHand.MAIN_HAND);
            required -= moved;
        }
        if (required <= 0) {
            return CookResult.DONE;
        }

        if (!isUsable(level, machine)) {
            return CookResult.INTERRUPTED;
        }
        if (recipe == null || !recipeType.equals(recipe.getType())
                || !hasRequiredEnvironment(level, machine, recipe)) {
            return CookResult.INTERRUPTED;
        }

        if (!ensureInputs(maid, maidInventory, inventory, recipe)) {
            return CookResult.INTERRUPTED;
        }

        maid.swing(InteractionHand.MAIN_HAND);
        return CookResult.PROGRESS;
    }

    private int moveOutputs(EntityMaid maid, IItemHandler maidInventory, ItemStackHandler inventory, RecipeNode node) {
        int movedPrimary = 0;
        for (int slot = outputStart; slot < outputStart + outputCount; slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (stack.isEmpty()) {
                continue;
            }
            ItemStack moving = stack.copy();
            ItemStack rest = ItemHandlerHelper.insertItemStacked(maidInventory, moving, false);
            int taken = moving.getCount() - rest.getCount();
            if (taken <= 0) {
                continue;
            }
            inventory.setStackInSlot(slot, rest);
            if (node.getIngredient().test(stack)) {
                movedPrimary += taken;
            }
        }
        return movedPrimary;
    }

    /**
     * Makes the machine's input slots contain exactly one stack per recipe ingredient, with the
     * required count for each stack. Existing wrong ingredients are returned to the maid.
     */
    private boolean ensureInputs(EntityMaid maid, IItemHandler maidInventory, ItemStackHandler inventory,
            Recipe<?> recipe) {
        List<Ingredient> ingredients = getRequiredIngredients(recipe);
        if (ingredients.isEmpty() || ingredients.size() > inputCount) {
            return false;
        }

        int[] wanted = new int[ingredients.size()];
        for (int i = 0; i < ingredients.size(); i++) {
            wanted[i] = Math.max(1, requiredCount(recipe, ingredients.get(i), i));
        }

        boolean[] matched = new boolean[ingredients.size()];
        boolean valid = true;
        int nonEmpty = 0;
        for (int slot = inputStart; slot < inputStart + inputCount; slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (stack.isEmpty()) {
                continue;
            }
            nonEmpty++;
            int found = -1;
            for (int i = 0; i < ingredients.size(); i++) {
                if (!matched[i] && ingredients.get(i).test(stack) && stack.getCount() >= wanted[i]) {
                    found = i;
                    break;
                }
            }
            if (found < 0) {
                valid = false;
                break;
            }
            matched[found] = true;
            if (stack.getCount() > wanted[found]) {
                InvUtil.getItemToMaid(maid, inventory.extractItem(slot, stack.getCount() - wanted[found], false));
            }
        }

        if (valid && nonEmpty == ingredients.size()) {
            return true;
        }

        // Clear whatever is already there; the maid gets the items back before we rebuild the input.
        for (int slot = inputStart; slot < inputStart + inputCount; slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (!stack.isEmpty()) {
                InvUtil.getItemToMaid(maid, inventory.extractItem(slot, stack.getCount(), false));
            }
        }

        int slot = inputStart;
        for (int i = 0; i < ingredients.size(); i++) {
            ItemStack placed = extractWanted(maid, maidInventory, ingredients.get(i), wanted[i]);
            if (placed.isEmpty()) {
                return false;
            }
            inventory.setStackInSlot(slot++, placed);
        }
        return true;
    }

    /**
     * Extracts exactly {@code wanted} items for one ingredient. {@link InvUtil#extractFull} may
     * return several stacks when the maid carries the ingredient in more than one slot; merge
     * identical stacks before deciding that the request failed.
     */
    private static ItemStack extractWanted(EntityMaid maid, IItemHandler maidInventory, Ingredient ingredient,
            int wanted) {
        List<ItemStack> extracted = InvUtil.extractFull(maidInventory, wanted, ingredient, false);
        if (extracted.isEmpty()) {
            return ItemStack.EMPTY;
        }

        // A tag ingredient may be satisfied by different items. Pick the group with enough
        // items for the single machine input slot instead of blindly merging the first stack.
        ItemStack chosen = ItemStack.EMPTY;
        int chosenTotal = 0;
        for (ItemStack candidate : extracted) {
            int total = 0;
            for (ItemStack other : extracted) {
                if (ItemStack.isSameItemSameComponents(candidate, other)) {
                    total += other.getCount();
                }
            }
            if (total > chosenTotal) {
                chosen = candidate;
                chosenTotal = total;
            }
        }

        if (chosenTotal < wanted) {
            for (ItemStack stack : extracted) {
                InvUtil.getItemToMaid(maid, stack);
            }
            return ItemStack.EMPTY;
        }

        ItemStack placed = chosen.copyWithCount(Math.min(wanted, chosen.getCount()));
        for (ItemStack stack : extracted) {
            if (stack == chosen) {
                continue;
            }
            if (ItemStack.isSameItemSameComponents(chosen, stack) && placed.getCount() < wanted) {
                int take = Math.min(wanted - placed.getCount(), stack.getCount());
                placed.grow(take);
                if (stack.getCount() > take) {
                    InvUtil.getItemToMaid(maid, stack.copyWithCount(stack.getCount() - take));
                }
            } else {
                InvUtil.getItemToMaid(maid, stack);
            }
        }
        if (chosen.getCount() > placed.getCount()) {
            InvUtil.getItemToMaid(maid, chosen.copyWithCount(chosen.getCount() - placed.getCount()));
        }
        return placed;
    }

    @Override
    public int getIngredientCount(Recipe<?> recipe, int output, IngredientStack stack, RegistryAccess registries) {
        return ICookCapability.super.getIngredientCount(recipe, output, stack, registries);
    }

    @Override
    public int getTickInterval() {
        return 20;
    }
}
