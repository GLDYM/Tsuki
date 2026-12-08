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
 * <p>1.21 loads item tags from the singular {@code tags/item} directory; the
 * legacy {@code tags/items} path is ignored, so only the singular one is generated.</p>
 *
 * <p>Both known 1.21.1 Diet forks are covered: AppleSeed Edition uses
 * {@code appleseed}, while Diet Revived uses {@code diet}.</p>
 *
 * <p>The sugar group is indirected through {@code tsuki:diet_sugars}. Its defaults are
 * inferred from the food names, but data packs can replace that tag to override the
 * classification without editing generated Diet tags.</p>
 */
public final class TsukiDietTagProvider implements DataProvider {
    private static final List<String> DIET_NAMESPACES = List.of("appleseed", "diet");
    private static final List<String> GROUPS = List.of("fruits", "vegetables", "proteins", "grains", "sugars");
    private static final String SUGAR_TAG = "tsuki:diet_sugars";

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
        Set<String> sweetItems = new LinkedHashSet<>();

        visitFoods(FoodRegistry.ITEMS.getEntries(), groups, sweetItems);
        visitFoods(ItemRegistry.ITEMS.getEntries(), groups, sweetItems);

        groups.get("sugars").add("#" + SUGAR_TAG);
        groups.get("sugars").add("#c:sugar");

        Path root = output.getOutputFolder();
        List<CompletableFuture<?>> futures = new java.util.ArrayList<>();
        for (String namespace : DIET_NAMESPACES) {
            for (String group : GROUPS) {
                futures.add(writeTag(cache, root, namespace, group, groups.get(group)));
            }
        }
        // Default sugar classification. Data packs can replace this tag with
        // "replace": true to control the sugar group without touching Diet's tags.
        futures.add(writeTag(cache, root, "tsuki", "diet_sugars", sweetItems));
        return CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new));
    }

    private static CompletableFuture<?> writeTag(CachedOutput cache, Path root, String namespace, String path,
            Set<String> values) {
        JsonObject json = new JsonObject();
        json.addProperty("replace", false);
        JsonArray array = new JsonArray();
        values.forEach(array::add);
        json.add("values", array);
        return DataProvider.saveStable(cache, json, root.resolve("data/" + namespace + "/tags/item/" + path + ".json"));
    }

    private static void visitFoods(Iterable<? extends DeferredHolder<Item, ? extends Item>> entries,
            Map<String, Set<String>> groups, Set<String> sweetItems) {
        for (var holder : entries) {
            Item item = holder.get();
            if (!(item instanceof IFoodLike foodLike)) {
                continue;
            }
            FoodInfo info = foodLike.getFoodInfo();
            if (info == null) {
                continue;
            }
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
                sweetItems.add(id.toString());
            }
        }
    }

    /**
     * Default sugar detection for the {@code tsuki:diet_sugars} tag. This is deliberately
     * only a datagen default; the generated tag can be replaced by a data pack.
     */
    public static boolean isSweet(String name) {
        if (name == null) {
            return false;
        }
        return SWEET_NAMES.matcher(name.toLowerCase(java.util.Locale.ROOT)).find();
    }

    private static final java.util.regex.Pattern SWEET_NAMES = java.util.regex.Pattern.compile(
            "(^|_)(sugar|honey|syrup|jam|candy|chocolate|pudding|pound_cake|pancake|cupcake|cheesecake|"
                    + "dango|daifuku|mochi|parfait|ice_cream|cola|juice|soda|sweet|wine|dorayaki|taiyaki|"
                    + "manju|monaka|yokan|ohagi|anko)(_|$)");

    @Override
    public String getName() {
        return "Tsuki Diet Group Tags (from TFC FoodInfo)";
    }
}
