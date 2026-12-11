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

import cn.mcmod.mmlib.fluid.FluidIngredient;
import cn.mcmod.tsuki.block.entity.CookingPotBlockEntity;
import cn.mcmod.tsuki.init.RecipeTypeRegistry;
import cn.mcmod.tsuki.init.item.BlockItemRegistry;
import cn.mcmod.tsuki.recipe.CookingPotRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Lets Maid Restaurant treat the Tsuki cooking pot as a work block and cook
 * Tsuki's native pot recipes. Recipes that need a fluid are supported only when
 * the pot already contains the required fluid; the maid does not fill tanks.
 */
public final class TsukiCookingPotCapability implements ICookCapability {
    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath("tsuki", "cooking_pot");

    @Override
    public ResourceLocation getID() {
        return ID;
    }

    @Override
    public ItemStack getIcon() {
        return BlockItemRegistry.COOKING_POT.get().getDefaultInstance();
    }

    @Override
    public RecipeType<?> getRecipeType() {
        return RecipeTypeRegistry.COOKING_RECIPE_TYPE.get();
    }

    @Override
    public List<Ingredient> getRequiredIngredients(Recipe<?> recipe) {
        List<Ingredient> ingredients = new ArrayList<>(ICookCapability.super.getRequiredIngredients(recipe));
        if (recipe instanceof CookingPotRecipe cookingPot) {
            ItemStack container = cookingPot.getContainer();
            if (!container.isEmpty()) {
                // Keep components in the ingredient: containers may be component-carrying
                // stacks, and two recipes using the same item with different components
                // must not share one cached Ingredient.
                ingredients.add(Ingredient.of(container.copyWithCount(1)));
            }
        }
        return ingredients;
    }

    @Override
    public int getIngredientCount(Recipe<?> recipe, int output, IngredientStack stack, RegistryAccess registries) {
        if (recipe instanceof CookingPotRecipe cookingPot) {
            ItemStack container = cookingPot.getContainer();
            if (!container.isEmpty()
                    && IngredientUtil.equals(stack.getIngredient(), Ingredient.of(container.copyWithCount(1)))) {
                // One serving container is consumed per produced meal. The
                // recipe's container stack itself describes the container, not
                // the number of meals produced by one craft.
                return output;
            }
        }
        return ICookCapability.super.getIngredientCount(recipe, output, stack, registries);
    }

    @Override
    public List<CountedItem> getExistedInputs(ServerLevel level, BlockPos pos, RecipeNode node) {
        List<CountedItem> inputs = new ArrayList<>();
        if (level.getBlockEntity(pos) instanceof CookingPotBlockEntity pot) {
            ItemStackHandler inventory = pot.getInventory();
            for (int i = CookingPotBlockEntity.SLOT_INPUT_START;
                    i < CookingPotBlockEntity.SLOT_INPUT_START + CookingPotBlockEntity.SLOT_INPUT_COUNT; i++) {
                ItemStack stack = inventory.getStackInSlot(i);
                if (!stack.isEmpty()) {
                    inputs.add(CountedItem.of(stack));
                }
            }
            ItemStack container = inventory.getStackInSlot(CookingPotBlockEntity.SLOT_CONTAINER_INPUT);
            if (!container.isEmpty()) {
                inputs.add(CountedItem.of(container));
            }
        }
        return inputs;
    }

    @Override
    public boolean isValidWorkBlock(ServerLevel level, BlockPos pos) {
        if (!(level.getBlockEntity(pos) instanceof CookingPotBlockEntity pot)) {
            return false;
        }
        return pot.isHeated()
                || !pot.getInventory().getStackInSlot(CookingPotBlockEntity.SLOT_OUTPUT).isEmpty()
                || !pot.getInventory().getStackInSlot(CookingPotBlockEntity.SLOT_MEAL_DISPLAY).isEmpty();
    }

    @Override
    public CookResult cookTick(ServerLevel level, EntityMaid maid, BlockPos pos, RecipeNode node) {
        if (!(level.getBlockEntity(pos) instanceof CookingPotBlockEntity pot)) {
            return CookResult.INTERRUPTED;
        }

        IItemHandler maidInv = maid.getAvailableInv(false);
        ItemStackHandler inventory = pot.getInventory();
        int required = node.calculateCount(WorldContext.of(maid, level));

        // Always collect a finished meal first. A cold pot or a changed fluid
        // requirement must not leave completed food stuck in the output slot.
        ItemStack output = inventory.getStackInSlot(CookingPotBlockEntity.SLOT_OUTPUT);
        if (!output.isEmpty()) {
            ItemStack moving = output.copy();
            ItemStack rest = ItemHandlerHelper.insertItemStacked(maidInv, moving, false);
            int taken = moving.getCount() - rest.getCount();
            if (taken <= 0) {
                return CookResult.INTERRUPTED;
            }
            inventory.setStackInSlot(CookingPotBlockEntity.SLOT_OUTPUT, rest);
            pot.setChanged();
            maid.swing(InteractionHand.MAIN_HAND);
            if (node.getIngredient().test(output)) {
                required -= taken;
            }
        }

        if (required <= 0) {
            return CookResult.DONE;
        }

        if (!pot.isHeated()) {
            return CookResult.INTERRUPTED;
        }

        if (!(node.getRecipe(LevelRecipeLookup.of(level)) instanceof CookingPotRecipe recipe)
                || recipe.getResultItem(level.registryAccess()).isEmpty()
                || !hasRequiredFluid(pot, recipe)) {
            return CookResult.INTERRUPTED;
        }

        ItemStack container = recipe.getContainer();
        ItemStack meal = inventory.getStackInSlot(CookingPotBlockEntity.SLOT_MEAL_DISPLAY);
        if (!meal.isEmpty()) {
            if (!node.getIngredient().test(meal)) {
                InvUtil.getItemToMaid(maid,
                        inventory.extractItem(CookingPotBlockEntity.SLOT_MEAL_DISPLAY, meal.getCount(), false));
                pot.setChanged();
                maid.swing(InteractionHand.MAIN_HAND);
                return CookResult.PROGRESS;
            }
            if (!container.isEmpty() && !ensureContainer(maid, maidInv, inventory, container, 1)) {
                return CookResult.INTERRUPTED;
            }
            return CookResult.PROGRESS;
        }

        if (!container.isEmpty() && !ensureContainer(maid, maidInv, inventory, container, required)) {
            return CookResult.INTERRUPTED;
        }

        List<Ingredient> ingredients = recipe.getIngredients().stream()
                .filter(ingredient -> !ingredient.isEmpty())
                .toList();
        if (ingredients.isEmpty() || ingredients.size() > CookingPotBlockEntity.SLOT_INPUT_COUNT) {
            return CookResult.INTERRUPTED;
        }

        boolean[] matched = new boolean[ingredients.size()];
        int nonEmpty = 0;
        boolean valid = true;
        for (int slot = CookingPotBlockEntity.SLOT_INPUT_START;
                slot < CookingPotBlockEntity.SLOT_INPUT_START + CookingPotBlockEntity.SLOT_INPUT_COUNT; slot++) {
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
            } else if (stack.getCount() > 1) {
                InvUtil.getItemToMaid(maid, inventory.extractItem(slot, stack.getCount() - 1, false));
            }
        }

        if (valid && nonEmpty == ingredients.size()) {
            pot.setChanged();
            return CookResult.PROGRESS;
        }

        if (!valid) {
            for (int slot = CookingPotBlockEntity.SLOT_INPUT_START;
                    slot < CookingPotBlockEntity.SLOT_INPUT_START + CookingPotBlockEntity.SLOT_INPUT_COUNT; slot++) {
                ItemStack stack = inventory.getStackInSlot(slot);
                if (!stack.isEmpty()) {
                    InvUtil.getItemToMaid(maid, inventory.extractItem(slot, stack.getCount(), false));
                }
            }
            matched = new boolean[ingredients.size()];
        }

        int slot = CookingPotBlockEntity.SLOT_INPUT_START;
        for (int i = 0; i < ingredients.size(); i++) {
            if (matched[i]) {
                continue;
            }
            while (slot < CookingPotBlockEntity.SLOT_INPUT_START + CookingPotBlockEntity.SLOT_INPUT_COUNT
                    && !inventory.getStackInSlot(slot).isEmpty()) {
                slot++;
            }
            if (slot >= CookingPotBlockEntity.SLOT_INPUT_START + CookingPotBlockEntity.SLOT_INPUT_COUNT) {
                return CookResult.INTERRUPTED;
            }
            List<ItemStack> extracted = InvUtil.extractFull(maidInv, 1, ingredients.get(i), false);
            if (extracted.isEmpty()) {
                pot.setChanged();
                return CookResult.INTERRUPTED;
            }
            inventory.setStackInSlot(slot, extracted.getFirst().copyWithCount(1));
            slot++;
        }

        pot.setChanged();
        maid.swing(InteractionHand.MAIN_HAND);
        return CookResult.PROGRESS;
    }

    private static boolean hasRequiredFluid(CookingPotBlockEntity pot, CookingPotRecipe recipe) {
        FluidStack fluid = pot.getFluidHandler(null).getFluidInTank(0);
        FluidIngredient required = recipe.getRequiredFluid();
        if (required == FluidIngredient.EMPTY) {
            return fluid.isEmpty();
        }
        return required.test(fluid);
    }

    private static boolean ensureContainer(EntityMaid maid, IItemHandler maidInv, ItemStackHandler inventory,
            ItemStack container, int want) {
        ItemStack slotStack = inventory.getStackInSlot(CookingPotBlockEntity.SLOT_CONTAINER_INPUT);
        if (!slotStack.isEmpty() && !ItemStack.isSameItemSameComponents(slotStack, container)) {
            InvUtil.getItemToMaid(maid,
                    inventory.extractItem(CookingPotBlockEntity.SLOT_CONTAINER_INPUT, slotStack.getCount(), false));
            slotStack = ItemStack.EMPTY;
        }

        int space = container.getMaxStackSize() - slotStack.getCount();
        if (space > 0) {
            int need = Math.min(want, space);
            List<ItemStack> extracted = InvUtil.extractPartial(maidInv, need,
                    Ingredient.of(container.copyWithCount(1)), false);
            for (ItemStack stack : extracted) {
                ItemStack rest = inventory.insertItem(CookingPotBlockEntity.SLOT_CONTAINER_INPUT, stack, false);
                if (!rest.isEmpty()) {
                    InvUtil.getItemToMaid(maid, rest);
                }
            }
        }

        return !inventory.getStackInSlot(CookingPotBlockEntity.SLOT_CONTAINER_INPUT).isEmpty();
    }

    @Override
    public int getTickInterval() {
        return 20;
    }
}
