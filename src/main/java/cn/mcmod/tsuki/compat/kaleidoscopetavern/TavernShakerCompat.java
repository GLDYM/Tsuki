package cn.mcmod.tsuki.compat.kaleidoscopetavern;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;

import com.github.ysbbbbbb.kaleidoscopetavern.init.ModRecipes;
import com.github.ysbbbbbb.kaleidoscopetavern.item.BottleBlockItem;
import com.github.ysbbbbbb.kaleidoscopetavern.item.IHasContainer;

import cn.mcmod.tsuki.recipe.ShakerRecipe;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.Level;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.items.wrapper.RecipeWrapper;

/**
 * Bridges Kaleidoscope Tavern's shaker (mixology) recipes into Tsuki's shaker.
 * A player can use Tavern cocktail recipes directly in the Tsuki shaker.
 * <p>
 * Tavern recipes are converted lazily and cached per level, so a shaker lookup does not rebuild
 * every Tavern recipe. The cache is dropped when the level's {@link RecipeManager} instance
 * changes (world load / datapack reload), which is what NeoForge does on a resource reload.
 */
public final class TavernShakerCompat {
    public static final String MOD_ID = "kaleidoscope_tavern";
    private static final String COMPAT_ID_PREFIX = "shaker_compat/";
    private static final Map<Level, Cache> CACHES = new WeakHashMap<>();

    private TavernShakerCompat() {
    }

    public record Match(String recipeId, ShakerRecipe recipe, int[] matchedSlots) {
    }

    private record Candidate(String recipeId, List<Ingredient> ingredients, ItemStack output) {
    }

    private record Cache(RecipeManager manager, List<Candidate> candidates) {
    }

    /** Drops every cached Tavern recipe list. Called on recipe/reload updates. */
    public static void clearCache() {
        synchronized (CACHES) {
            CACHES.clear();
        }
    }

    public static Optional<Match> findMatching(Level level, RecipeWrapper wrapper) {
        if (level == null || !ModList.get().isLoaded(MOD_ID) || ModRecipes.SHAKER_RECIPE == null) {
            return Optional.empty();
        }

        Candidate best = null;
        int[] bestSlots = null;
        for (Candidate candidate : candidates(level)) {
            int[] slots = findMatchingSlots(candidate.ingredients(), wrapper);
            if (slots == null) {
                continue;
            }
            if (bestSlots == null || slots.length > bestSlots.length) {
                best = candidate;
                bestSlots = slots;
            }
        }

        if (best == null) {
            return Optional.empty();
        }
        return Optional.of(new Match(best.recipeId(), toRecipe(best), bestSlots));
    }

    /**
     * Returns the container item Tavern expects for a produced drink, so Tsuki's
     * shaker can pour it into a display instead of leaving the output stuck.
     */
    public static ItemStack getRequiredContainer(ItemStack stack) {
        if (stack.isEmpty() || !ModList.get().isLoaded(MOD_ID)) {
            return ItemStack.EMPTY;
        }
        if (stack.getItem() instanceof IHasContainer container) {
            return container.getContainerItem().getDefaultInstance();
        }
        return ItemStack.EMPTY;
    }

    /**
     * Tavern gates its own shaker on brew level. Tsuki must apply the same gate,
     * otherwise low-quality bottles can be used as base drinks.
     */
    public static boolean isValidShakerIngredient(ItemStack stack) {
        if (stack.isEmpty() || !ModList.get().isLoaded(MOD_ID)) {
            return true;
        }
        if (stack.getItem() instanceof BottleBlockItem) {
            return BottleBlockItem.isValidForShaker(stack);
        }
        return true;
    }

    /**
     * Returns whether the stack is a Tavern spirit that Tsuki's shaker may use as a base
     * drink. This mirrors Tavern's own shaker gate (brew level) and also covers spirits
     * added by future Tavern versions without maintaining an item list here.
     */
    public static boolean isBaseDrink(ItemStack stack) {
        if (stack.isEmpty() || !ModList.get().isLoaded(MOD_ID)) {
            return false;
        }
        return stack.getItem() instanceof BottleBlockItem && BottleBlockItem.isValidForShaker(stack);
    }

    /** All bridged recipes, for JEI/EMI display. */
    public static List<ShakerRecipe> getAllForJei(Level level) {
        if (level == null || !ModList.get().isLoaded(MOD_ID) || ModRecipes.SHAKER_RECIPE == null) {
            return List.of();
        }
        List<ShakerRecipe> recipes = new ArrayList<>();
        for (Candidate candidate : candidates(level)) {
            recipes.add(toRecipe(candidate));
        }
        return recipes;
    }

    private static List<Candidate> candidates(Level level) {
        RecipeManager manager = level.getRecipeManager();
        synchronized (CACHES) {
            Cache cached = CACHES.get(level);
            if (cached != null && cached.manager() == manager) {
                return cached.candidates();
            }
        }

        List<Candidate> built = new ArrayList<>();
        for (RecipeHolder<com.github.ysbbbbbb.kaleidoscopetavern.crafting.recipe.ShakerRecipe> holder :
                manager.getAllRecipesFor(ModRecipes.SHAKER_RECIPE)) {
            var source = holder.value();
            built.add(new Candidate(
                    compatId(holder.id()).toString(),
                    List.copyOf(source.getIngredients()),
                    source.getResultItem(level.registryAccess()).copy()));
        }
        List<Candidate> candidates = List.copyOf(built);
        synchronized (CACHES) {
            CACHES.put(level, new Cache(manager, candidates));
        }
        return candidates;
    }

    private static ShakerRecipe toRecipe(Candidate candidate) {
        ShakerRecipe recipe = new ShakerRecipe();
        recipe.setId(ResourceLocation.parse(candidate.recipeId()));
        recipe.inputItems = NonNullList.create();
        recipe.inputItems.addAll(candidate.ingredients());
        recipe.output = candidate.output().copy();
        recipe.shakeCount = 1;
        return recipe;
    }

    private static ResourceLocation compatId(ResourceLocation sourceId) {
        return ResourceLocation.fromNamespaceAndPath(sourceId.getNamespace(),
                COMPAT_ID_PREFIX + sourceId.getPath());
    }

    private static int[] findMatchingSlots(List<Ingredient> ingredients, RecipeWrapper wrapper) {
        List<Integer> slots = new ArrayList<>();
        for (int slot = 0; slot < 9; slot++) {
            if (!wrapper.getItem(slot).isEmpty()) {
                slots.add(slot);
            }
        }
        if (slots.size() < ingredients.size()) {
            return null;
        }

        int[] matched = new int[ingredients.size()];
        boolean[] used = new boolean[slots.size()];
        if (!match(ingredients, 0, wrapper, slots, used, matched)) {
            return null;
        }
        return matched;
    }

    private static boolean match(List<Ingredient> ingredients, int index, RecipeWrapper wrapper, List<Integer> slots,
            boolean[] used, int[] matched) {
        if (index >= ingredients.size()) {
            return true;
        }
        Ingredient ingredient = ingredients.get(index);
        for (int i = 0; i < slots.size(); i++) {
            if (used[i]) {
                continue;
            }
            int slot = slots.get(i);
            if (!ingredient.test(wrapper.getItem(slot))) {
                continue;
            }
            used[i] = true;
            matched[index] = slot;
            if (match(ingredients, index + 1, wrapper, slots, used, matched)) {
                return true;
            }
            used[i] = false;
        }
        return false;
    }
}
