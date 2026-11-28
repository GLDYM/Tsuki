package cn.mcmod.tsuki.compat.kaleidoscopetavern;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.github.ysbbbbbb.kaleidoscopetavern.init.ModRecipes;

import cn.mcmod.tsuki.recipe.ShakerRecipe;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.items.wrapper.RecipeWrapper;

/**
 * Bridges Kaleidoscope Tavern's shaker (mixology) recipes into Tsuki's shaker.
 * A player can use Tavern cocktail recipes directly in the Tsuki shaker.
 */
public final class TavernShakerCompat {
    public static final String MOD_ID = "kaleidoscope_tavern";
    private static final ResourceLocation COMPAT_ID_PREFIX = ResourceLocation.fromNamespaceAndPath(MOD_ID,
            "shaker/compat");

    private TavernShakerCompat() {
    }

    public record Match(String recipeId, ShakerRecipe recipe, int[] matchedSlots) {
    }

    public static Optional<Match> findMatching(Level level, RecipeWrapper wrapper) {
        if (level == null || !ModList.get().isLoaded(MOD_ID) || ModRecipes.SHAKER_RECIPE == null) {
            return Optional.empty();
        }

        Match best = null;
        for (RecipeHolder<com.github.ysbbbbbb.kaleidoscopetavern.crafting.recipe.ShakerRecipe> holder :
                level.getRecipeManager().getAllRecipesFor(ModRecipes.SHAKER_RECIPE)) {
            var source = holder.value();
            int[] slots = findMatchingSlots(source.getIngredients(), wrapper);
            if (slots == null) {
                continue;
            }
            if (best == null || slots.length > best.matchedSlots().length) {
                best = new Match(compatId(holder.id()).toString(), transform(level, holder.id(), source), slots);
            }
        }
        return Optional.ofNullable(best);
    }

    private static ShakerRecipe transform(Level level,
            ResourceLocation sourceId,
            com.github.ysbbbbbb.kaleidoscopetavern.crafting.recipe.ShakerRecipe source) {
        ShakerRecipe recipe = new ShakerRecipe();
        recipe.setId(compatId(sourceId));
        recipe.inputItems = NonNullList.create();
        recipe.inputItems.addAll(source.getIngredients());
        recipe.output = source.getResultItem(level.registryAccess()).copy();
        recipe.shakeCount = 1;
        return recipe;
    }

    private static ResourceLocation compatId(ResourceLocation sourceId) {
        String path = sourceId.getPath();
        String prefix = COMPAT_ID_PREFIX.getPath() + "/";
        if (path.startsWith(prefix)) {
            path = path.substring(prefix.length());
        }
        return ResourceLocation.fromNamespaceAndPath(COMPAT_ID_PREFIX.getNamespace(),
                COMPAT_ID_PREFIX.getPath() + "/" + path);
    }

    private static int[] findMatchingSlots(List<Ingredient> ingredients, RecipeWrapper wrapper) {
        List<Integer> slots = new ArrayList<>();
        for (int slot = 0; slot < 9; slot++) {
            if (!wrapper.getItem(slot).isEmpty()) {
                slots.add(slot);
            }
        }
        if (slots.size() != ingredients.size()) {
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
