package cn.mcmod.tsuki.compat;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import cn.mcmod.tsuki.Tsuki;
import cn.mcmod.tsuki.compat.farmersdelight.FDCookingPotCompat;
import cn.mcmod.tsuki.compat.kaleidoscope.KCCookingPotCompat;
import cn.mcmod.tsuki.compat.kaleidoscope.KCPotCompat;
import cn.mcmod.tsuki.recipe.CookingPotRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.Level;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * Exposes the Farmer's Delight and Kaleidoscope Cookery cooking-pot recipes as regular
 * {@code tsuki:cooking} recipes on the server.
 * <p>
 * The pot itself already bridges those recipe types at runtime, but other consumers
 * (Create packagers, Maid Restaurant, JEI/EMI on a client) only read the recipe manager.
 * Injecting converted recipes into the native type makes all of them see the compat
 * recipes without teaching every consumer about every source format.
 */
public final class TsukiCookingPotCompatRecipes {
    private static final String FD_MOD_ID = "farmersdelight";
    private static final String KC_MOD_ID = "kaleidoscope_cookery";
    private static final Map<RecipeManager, Boolean> INJECTED = Collections.synchronizedMap(new WeakHashMap<>());

    private TsukiCookingPotCompatRecipes() {
    }

    public static void onServerStarted(ServerStartedEvent event) {
        runSafely(event.getServer());
    }

    public static void onDatapackSync(OnDatapackSyncEvent event) {
        runSafely(event.getPlayerList().getServer());
    }

    private static void runSafely(MinecraftServer server) {
        try {
            inject(server);
        } catch (Exception | LinkageError throwable) {
            Tsuki.getLogger().error("Failed to expose Farmer's Delight/Kaleidoscope cooking pot recipes", throwable);
        }
    }

    private static void inject(MinecraftServer server) {
        if (server == null) {
            return;
        }
        RecipeManager manager = server.getRecipeManager();
        synchronized (INJECTED) {
            if (INJECTED.containsKey(manager)) {
                return;
            }
        }

        Level level = server.overworld();
        if (level == null) {
            return;
        }

        List<RecipeHolder<?>> recipes = new ArrayList<>();
        Set<ResourceLocation> ids = new HashSet<>();
        for (RecipeHolder<?> holder : manager.getRecipes()) {
            if (!isSynthetic(holder.id())) {
                recipes.add(holder);
                ids.add(holder.id());
            }
        }

        int before = recipes.size();
        addFarmersDelight(level, recipes, ids);
        addKaleidoscopeStockpot(level, recipes, ids);
        addKaleidoscopePot(level, recipes, ids);
        int added = recipes.size() - before;

        manager.replaceRecipes(recipes);
        if (added > 0) {
            Tsuki.getLogger().info("Exposed {} Farmer's Delight/Kaleidoscope cooking pot recipes as native recipes",
                    added);
        }
        synchronized (INJECTED) {
            INJECTED.put(manager, Boolean.TRUE);
        }
    }

    private static void addFarmersDelight(Level level, List<RecipeHolder<?>> recipes, Set<ResourceLocation> ids) {
        if (ModList.get().isLoaded(FD_MOD_ID)) {
            addAll(recipes, ids, FDCookingPotCompat.getAllForJei(level));
        }
    }

    private static void addKaleidoscopeStockpot(Level level, List<RecipeHolder<?>> recipes, Set<ResourceLocation> ids) {
        if (ModList.get().isLoaded(KC_MOD_ID)) {
            addAll(recipes, ids, KCCookingPotCompat.getAllForJei(level));
        }
    }

    private static void addKaleidoscopePot(Level level, List<RecipeHolder<?>> recipes, Set<ResourceLocation> ids) {
        if (ModList.get().isLoaded(KC_MOD_ID)) {
            addAll(recipes, ids, KCPotCompat.getAllForJei(level));
        }
    }

    private static void addAll(List<RecipeHolder<?>> recipes, Set<ResourceLocation> ids,
            List<CookingPotRecipe> converted) {
        for (CookingPotRecipe recipe : converted) {
            ResourceLocation id = recipe.getId();
            if (id != null && ids.add(id)) {
                recipes.add(new RecipeHolder<>(id, recipe));
            }
        }
    }

    private static boolean isSynthetic(ResourceLocation id) {
        String namespace = id.getNamespace();
        if (!FD_MOD_ID.equals(namespace) && !KC_MOD_ID.equals(namespace)) {
            return false;
        }
        String path = id.getPath();
        return path.startsWith("cooking/compat_")
                || path.startsWith("stockpot/compat_")
                || path.startsWith("pot/compat_");
    }
}
