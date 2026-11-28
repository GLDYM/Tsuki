package cn.mcmod.tsuki.data.compat;

import java.nio.file.Path;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import cn.mcmod.mmlib.item.IFoodLike;
import cn.mcmod.mmlib.item.info.FoodInfo;
import cn.mcmod.tsuki.init.item.FoodRegistry;
import cn.mcmod.tsuki.init.item.ItemRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Generates Diet group tags from the same TFC nutrient data used by the
 * existing tfc:food_items provider. Diet itself has no public datagen for its
 * group files, so this provider writes the tags it expects.
 *
 * <p>Diet's bundled tags use both the 1.20-era {@code tags/items} path and the
 * 1.21 {@code tags/item} path depending on the port; writing both keeps the
 * group membership available without touching Diet.</p>
 */
public final class TsukiDietTagProvider implements DataProvider {
    private static final String DIET_NAMESPACE = "appleseed";
    private static final List<String> GROUPS = List.of("fruits", "vegetables", "proteins", "grains", "sugars");

    private final PackOutput output;

    public TsukiDietTagProvider(PackOutput output) {
        this.output = output;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        Map<String, Set<String>> groups = new java.util.LinkedHashMap<>();
        for (String group : GROUPS) {
            groups.put(group, new LinkedHashSet<>());
        }

        visitFoods(FoodRegistry.ITEMS.getEntries(), groups);
        visitFoods(ItemRegistry.ITEMS.getEntries(), groups);

        groups.get("sugars").add("#c:sugar");

        Path root = output.getOutputFolder();
        List<CompletableFuture<?>> futures = new java.util.ArrayList<>();
        for (String group : GROUPS) {
            JsonObject json = new JsonObject();
            json.addProperty("replace", false);
            JsonArray values = new JsonArray();
            groups.get(group).forEach(values::add);
            json.add("values", values);

            for (String directory : List.of("tags/item", "tags/items")) {
                Path path = root.resolve("data/" + DIET_NAMESPACE + "/" + directory + "/" + group + ".json");
                futures.add(DataProvider.saveStable(cache, json, path));
            }
        }
        return CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new));
    }

    private static void visitFoods(Iterable<? extends DeferredHolder<Item, ? extends Item>> entries,
            Map<String, Set<String>> groups) {
        for (var holder : entries) {
            Item item = holder.get();
            if (!(item instanceof IFoodLike foodLike)) {
                continue;
            }
            FoodInfo info = foodLike.getFoodInfo();
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
            if (id == null) {
                continue;
            }
            float[] nutrients = info.getNutrients();
            if (nutrients[0] > 0) {
                groups.get("grains").add(id.toString());
            }
            if (nutrients[1] > 0) {
                groups.get("fruits").add(id.toString());
            }
            if (nutrients[2] > 0) {
                groups.get("vegetables").add(id.toString());
            }
            if (nutrients[3] > 0 || nutrients[4] > 0) {
                groups.get("proteins").add(id.toString());
            }
            if (isSweet(info.getName())) {
                groups.get("sugars").add(id.toString());
            }
        }
    }

    private static final java.util.regex.Pattern SWEET_NAMES = java.util.regex.Pattern.compile(
            "(^|_)(sugar|honey|syrup|jam|candy|chocolate|pudding|pound_cake|pancake|cupcake|cheesecake|"
                    + "dango|daifuku|mochi|parfait|ice_cream|cola|juice|soda|sweet|wine|dorayaki|taiyaki|"
                    + "manju|monaka|yokan|ohagi|anko)(_|$)");

    private static boolean isSweet(String name) {
        if (name == null) {
            return false;
        }
        return SWEET_NAMES.matcher(name.toLowerCase(java.util.Locale.ROOT)).find();
    }

    @Override
    public String getName() {
        return "Tsuki Diet Group Tags (from TFC FoodInfo)";
    }
}
