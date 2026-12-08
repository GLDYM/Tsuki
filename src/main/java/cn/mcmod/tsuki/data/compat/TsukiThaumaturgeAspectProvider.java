package cn.mcmod.tsuki.data.compat;

import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.CompletableFuture;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import cn.mcmod.mmlib.item.IFoodLike;
import cn.mcmod.mmlib.item.info.FoodInfo;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;

/**
 * Generates a complete Thaumaturge aspect map for every Tsuki item and entity.
 * <p>
 * The values are intentionally heuristic so new items get a useful baseline
 * automatically; special families (magatama, weapons, armor, food, wood, ...)
 * are refined by path keywords and {@link FoodInfo} nutrients.
 */
public final class TsukiThaumaturgeAspectProvider implements DataProvider {
    private static final String NAMESPACE = "tsuki";

    private final PackOutput output;

    public TsukiThaumaturgeAspectProvider(PackOutput output) {
        this.output = output;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        Path root = output.getOutputFolder();
        JsonObject itemValues = new JsonObject();
        for (Map.Entry<ResourceKey<Item>, Item> entry : BuiltInRegistries.ITEM.entrySet()) {
            ResourceLocation id = entry.getKey().location();
            if (!NAMESPACE.equals(id.getNamespace())) {
                continue;
            }
            Map<String, Integer> aspects = aspectsFor(entry.getValue(), id.getPath());
            if (!aspects.isEmpty()) {
                itemValues.add(id.toString(), toArray(aspects));
            }
        }

        JsonObject entityValues = new JsonObject();
        for (Map.Entry<ResourceKey<EntityType<?>>, EntityType<?>> entry : BuiltInRegistries.ENTITY_TYPE.entrySet()) {
            ResourceLocation id = entry.getKey().location();
            if (!NAMESPACE.equals(id.getNamespace())) {
                continue;
            }
            entityValues.add(id.toString(), toArray(entityAspects(id.getPath())));
        }

        JsonObject itemRoot = new JsonObject();
        itemRoot.addProperty("replace", false);
        itemRoot.add("values", itemValues);
        JsonObject entityRoot = new JsonObject();
        entityRoot.addProperty("replace", false);
        entityRoot.add("values", entityValues);

        return CompletableFuture.allOf(
                DataProvider.saveStable(cache, itemRoot,
                        root.resolve("data/thaumaturge/data_maps/item/base_aspects.json")),
                DataProvider.saveStable(cache, entityRoot,
                        root.resolve("data/thaumaturge/data_maps/entity_type/entity_aspects.json")));
    }

    private static JsonArray toArray(Map<String, Integer> aspects) {
        JsonArray array = new JsonArray();
        for (Map.Entry<String, Integer> entry : aspects.entrySet()) {
            if (entry.getValue() <= 0) {
                continue;
            }
            JsonObject object = new JsonObject();
            object.addProperty("aspect", entry.getKey());
            object.addProperty("amount", entry.getValue());
            array.add(object);
        }
        return array;
    }

    private static Map<String, Integer> aspectsFor(Item item, String path) {
        String p = path.toLowerCase(Locale.ROOT);
        Map<String, Integer> aspects = new TreeMap<>();

        if (p.contains("magatama")) {
            add(aspects, "thaumaturge:praecantatio", 10);
            add(aspects, "thaumaturge:potentia", 5);
            add(aspects, "thaumaturge:lux", 3);
        }

        if (containsAny(p, "katana", "tachi", "kodachi", "shinai")) {
            add(aspects, "thaumaturge:metallum", 10);
            add(aspects, "thaumaturge:instrumentum", 5);
            add(aspects, "thaumaturge:mortuus", 2);
        } else if (p.contains("knife")) {
            add(aspects, "thaumaturge:metallum", 5);
            add(aspects, "thaumaturge:instrumentum", 3);
        } else if (p.contains("hammer") || p.contains("pickaxe") || p.contains("shovel")
                || p.contains("axe") || p.contains("hoe")) {
            add(aspects, "thaumaturge:metallum", 8);
            add(aspects, "thaumaturge:instrumentum", 4);
            if (p.contains("hammer")) {
                add(aspects, "thaumaturge:perditio", 2);
            }
        } else if (p.equals("bow") || p.endsWith("_bow") || p.startsWith("bow_") || p.contains("arrow")) {
            add(aspects, "thaumaturge:herba", 5);
            add(aspects, "thaumaturge:instrumentum", 3);
        }

        if (p.contains("helmet")) {
            add(aspects, "thaumaturge:metallum", 5);
            add(aspects, "thaumaturge:praemunio", 3);
        } else if (p.contains("chestplate")) {
            add(aspects, "thaumaturge:metallum", 6);
            add(aspects, "thaumaturge:praemunio", 4);
        } else if (p.contains("leggings")) {
            add(aspects, "thaumaturge:metallum", 5);
            add(aspects, "thaumaturge:praemunio", 3);
        } else if (p.contains("boots")) {
            add(aspects, "thaumaturge:metallum", 4);
            add(aspects, "thaumaturge:praemunio", 2);
        } else if (p.contains("kimono") || p.contains("haori")) {
            add(aspects, "thaumaturge:fabrico", 10);
            add(aspects, "thaumaturge:herba", 3);
        }

        if (p.contains("leaves")) {
            add(aspects, "thaumaturge:herba", 5);
        } else if (p.contains("sapling")) {
            add(aspects, "thaumaturge:herba", 15);
            add(aspects, "thaumaturge:victus", 5);
        } else if (p.contains("seed")) {
            add(aspects, "thaumaturge:herba", 3);
            add(aspects, "thaumaturge:victus", 2);
        } else if (containsAny(p, "crop", "plant", "flower", "vine")) {
            add(aspects, "thaumaturge:herba", 5);
            add(aspects, "thaumaturge:victus", 2);
            if (p.contains("flower")) {
                add(aspects, "thaumaturge:sensus", 5);
            }
        }

        if (containsAny(p, "log", "wood", "plank", "bamboo", "stairs", "slab", "fence", "button",
                "pressure_plate", "door", "trapdoor")) {
            add(aspects, "thaumaturge:herba",
                    p.endsWith("_log") || p.endsWith("_wood") || p.equals("log") || p.equals("wood") ? 20 : 5);
            if (p.contains("bamboo")) {
                add(aspects, "thaumaturge:herba", 2);
            }
        }

        if (p.contains("ore")) {
            add(aspects, "thaumaturge:terra", 5);
            add(aspects, "thaumaturge:metallum", 15);
        } else if (p.contains("ingot") || p.contains("nugget")) {
            add(aspects, "thaumaturge:metallum", 15);
            add(aspects, "thaumaturge:ordo", 2);
        } else if (containsAny(p, "diamond", "gem", "crystal", "jade")) {
            add(aspects, "thaumaturge:vitreus", 15);
            add(aspects, "thaumaturge:desiderium", 15);
        } else if (containsAny(p, "dust", "powder", "ash")) {
            add(aspects, "thaumaturge:perditio", 3);
            add(aspects, "thaumaturge:terra", 3);
        } else if (p.contains("charcoal") || p.contains("coal")) {
            add(aspects, "thaumaturge:ignis", 5);
            add(aspects, "thaumaturge:herba", 2);
        }

        if (containsAny(p, "paper", "book", "scroll", "guide") || p.equals("map") || p.endsWith("_map") || p.startsWith("map_")) {
            add(aspects, "thaumaturge:cognitio", 5);
            add(aspects, "thaumaturge:herba", 2);
        }
        if (containsAny(p, "silk", "cloth", "fabric", "string", "thread")) {
            add(aspects, "thaumaturge:bestia", 5);
            add(aspects, "thaumaturge:fabrico", 1);
        }
        if (p.contains("leather") || p.contains("hide")) {
            add(aspects, "thaumaturge:bestia", 5);
            add(aspects, "thaumaturge:praemunio", 5);
        }
        if (p.contains("feather")) {
            add(aspects, "thaumaturge:volatus", 5);
            add(aspects, "thaumaturge:aer", 5);
        }
        if (p.contains("bone")) {
            add(aspects, "thaumaturge:mortuus", 5);
            add(aspects, "thaumaturge:victus", 5);
        }
        if (p.contains("gunpowder")) {
            add(aspects, "thaumaturge:ignis", 10);
            add(aspects, "thaumaturge:perditio", 10);
            add(aspects, "thaumaturge:alkimia", 5);
        }
        if (p.contains("slime")) {
            add(aspects, "thaumaturge:aqua", 5);
            add(aspects, "thaumaturge:victus", 5);
            add(aspects, "thaumaturge:alkimia", 1);
        }
        if (p.contains("rail")) {
            add(aspects, "thaumaturge:motus", 10);
        }
        if (p.contains("wool")) {
            add(aspects, "thaumaturge:bestia", 15);
            add(aspects, "thaumaturge:fabrico", 5);
        }

        if (p.contains("bucket")) {
            add(aspects, "thaumaturge:metallum", 5);
            add(aspects, "thaumaturge:aqua", 5);
        } else if (containsAny(p, "bottle", "glass", "cup", "shaker", "flask")) {
            add(aspects, "thaumaturge:vitreus", 5);
            add(aspects, "thaumaturge:aqua", 2);
        } else if (containsAny(p, "lantern", "torch", "lamp")) {
            add(aspects, "thaumaturge:lux", 5);
            add(aspects, "thaumaturge:ignis", 2);
        } else if (p.contains("candle")) {
            add(aspects, "thaumaturge:lux", 5);
        } else if (p.contains("cauldron") || p.equals("pot") || p.endsWith("_pot") || p.startsWith("pot_") || p.contains("kettle") || p.contains("nabe")) {
            add(aspects, "thaumaturge:metallum", 5);
            add(aspects, "thaumaturge:aqua", 2);
            add(aspects, "thaumaturge:ignis", 2);
        } else if (p.contains("boat")) {
            add(aspects, "thaumaturge:aqua", 10);
            add(aspects, "thaumaturge:motus", 15);
        } else if (p.contains("spawn_egg")) {
            add(aspects, "thaumaturge:bestia", 5);
            add(aspects, "thaumaturge:victus", 3);
        }

        if (containsAny(p, "fish", "shrimp", "crab", "clam", "squid", "tuna", "eel")) {
            add(aspects, "thaumaturge:aqua", 5);
            add(aspects, "thaumaturge:bestia", 3);
            add(aspects, "thaumaturge:victus", 3);
        }
        if (containsAny(p, "tea", "juice", "wine", "sake", "beer", "cider", "cola", "soda", "drink",
                "milk")) {
            add(aspects, "thaumaturge:aqua", 5);
            add(aspects, "thaumaturge:herba", 2);
            add(aspects, "thaumaturge:victus", 2);
        }
        if (containsAny(p, "rice", "bread", "dough", "flour", "noodle", "pasta", "cake", "dango",
                "mochi", "manju", "bun", "onigiri", "sushi", "ramen", "udon", "soba")) {
            add(aspects, "thaumaturge:herba", 5);
            add(aspects, "thaumaturge:victus", 5);
        }
        if (p.equals("egg") || p.endsWith("_egg") || p.startsWith("egg_")) {
            add(aspects, "thaumaturge:bestia", 5);
            add(aspects, "thaumaturge:victus", 5);
        }
        if (containsAny(p, "cheese", "butter", "cream")) {
            add(aspects, "thaumaturge:bestia", 3);
            add(aspects, "thaumaturge:aqua", 2);
            add(aspects, "thaumaturge:victus", 3);
        }

        if (item instanceof IFoodLike foodLike) {
            FoodInfo info = foodLike.getFoodInfo();
            if (info != null) {
                add(aspects, "thaumaturge:victus", 5);
                add(aspects, "thaumaturge:herba", 2);
                float[] nutrients = info.getNutrients();
                if (nutrients[0] > 0) {
                    add(aspects, "thaumaturge:herba", 3);
                }
                if (nutrients[1] > 0) {
                    add(aspects, "thaumaturge:herba", 2);
                    add(aspects, "thaumaturge:aqua", 1);
                }
                if (nutrients[2] > 0) {
                    add(aspects, "thaumaturge:herba", 3);
                }
                if (nutrients[3] > 0) {
                    add(aspects, "thaumaturge:bestia", 4);
                }
                if (nutrients[4] > 0) {
                    add(aspects, "thaumaturge:bestia", 2);
                    add(aspects, "thaumaturge:aqua", 2);
                }
            }
        }

        if (aspects.isEmpty()) {
            add(aspects, "thaumaturge:terra", 5);
        }
        return aspects;
    }

    private static Map<String, Integer> entityAspects(String path) {
        Map<String, Integer> aspects = new TreeMap<>();
        switch (path) {
            case "samurai_illager" -> {
                add(aspects, "thaumaturge:humanus", 5);
                add(aspects, "thaumaturge:mortuus", 5);
                add(aspects, "thaumaturge:instrumentum", 5);
            }
            case "kakeziku" -> {
                add(aspects, "thaumaturge:cognitio", 5);
                add(aspects, "thaumaturge:herba", 2);
                add(aspects, "thaumaturge:fabrico", 2);
            }
            case "seat" -> {
                add(aspects, "thaumaturge:vacuos", 1);
                add(aspects, "thaumaturge:fabrico", 1);
            }
            default -> {
                add(aspects, "thaumaturge:bestia", 5);
                add(aspects, "thaumaturge:victus", 5);
            }
        }
        return aspects;
    }

    private static void add(Map<String, Integer> aspects, String aspect, int amount) {
        aspects.merge(aspect, amount, Integer::sum);
    }

    private static boolean containsAny(String value, String... needles) {
        for (String needle : needles) {
            if (value.contains(needle)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public String getName() {
        return "Tsuki Thaumaturge Aspects";
    }
}
