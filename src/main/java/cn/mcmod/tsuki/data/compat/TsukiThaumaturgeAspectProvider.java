package cn.mcmod.tsuki.data.compat;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import java.util.stream.Stream;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;

/**
 * Generates the Thaumaturge aspect data maps for every Tsuki item and entity.
 * <p>
 * The important part is <strong>recipe inheritance</strong>: a signed aspect composition is built
 * from every recipe the mod ships (crafting, cooking, shaker, cooking pot, stone mortar, chopping,
 * fermenting/distilling, ...), and each output inherits 75% of its ingredients' aspects per output
 * item, exactly like Thaumaturge's own runtime recipe derivation. The curated semantic rules in
 * {@link TsukiAspectRules} are merged on top, so a cocktail keeps its wine, fruit and ice aspects,
 * and a wooden decoration keeps the aspects of the planks it was made from.
 * <p>
 * Declaring a base aspect for an item makes Thaumaturge treat it as pinned, so this provider has to
 * emit the recipe-derived values itself rather than leaving them to the runtime contributors.
 */
public final class TsukiThaumaturgeAspectProvider implements DataProvider {
    private static final String NAMESPACE = "tsuki";
    private static final int MAX_AMOUNT_PER_ASPECT = 64;
    private static final double INGREDIENT_SCALE = 0.75D;
    private static final int RESOLVE_PASSES = 32;

    private final PackOutput output;
    private final Supplier<CompletableFuture<?>> recipesReady;

    private final Map<String, List<String>> tagIndex = new HashMap<>();
    private final Map<String, ResourceLocation> tagCache = new HashMap<>();

    public TsukiThaumaturgeAspectProvider(PackOutput output, Supplier<CompletableFuture<?>> recipesReady) {
        this.output = output;
        this.recipesReady = recipesReady;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        CompletableFuture<?> ready = recipesReady.get();
        if (ready == null) {
            return generate(cache);
        }
        return ready.thenCompose(ignored -> generate(cache));
    }

    private CompletableFuture<?> generate(CachedOutput cache) {
        Path root = output.getOutputFolder();

        Path mainResources = findMainResources(root);
        loadTags(root, mainResources);
        List<RecipeSpec> recipes = loadRecipes(root, mainResources);

        Set<ResourceLocation> craftable = new HashSet<>();
        for (RecipeSpec recipe : recipes) {
            if (NAMESPACE.equals(recipe.result().getNamespace())
                    && BuiltInRegistries.ITEM.containsKey(recipe.result())) {
                craftable.add(recipe.result());
            }
        }

        Map<ResourceLocation, Map<String, Integer>> aspects = new TreeMap<>();
        Map<ResourceLocation, Map<String, Integer>> semantic = new HashMap<>();
        for (Map.Entry<ResourceKey<Item>, Item> entry : BuiltInRegistries.ITEM.entrySet()) {
            ResourceLocation id = entry.getKey().location();
            if (!NAMESPACE.equals(id.getNamespace())) {
                continue;
            }
            Map<String, Integer> rules = TsukiAspectRules.forTsukiItem(entry.getValue(), id.getPath());
            semantic.put(id, rules);
            // Craftable items start empty so their material composition is derived from their
            // ingredients. Seeding them with the semantic rules would make compressed recipes
            // (lumber from logs, planks from lumber, storage blocks) balloon out of proportion.
            aspects.put(id, craftable.contains(id) ? new TreeMap<>() : new TreeMap<>(rules));
        }

        resolve(recipes, aspects);

        // Recipe cycles (bamboo <-> bamboo block, storage blocks, ...) cannot bootstrap themselves.
        // Seed the still-empty members with their semantic rules, then let the graph settle again.
        boolean seeded = false;
        for (ResourceLocation id : craftable) {
            Map<String, Integer> values = aspects.get(id);
            if (values != null && values.isEmpty()) {
                TsukiAspectRules.mergeMax(values, semantic.getOrDefault(id, Map.of()));
                seeded = true;
            }
        }
        if (seeded) {
            resolve(recipes, aspects);
        }

        // Semantic enrichment: tools, drinks, lighting, clothing and friends get their purpose
        // aspects even when the recipe only describes the materials. This merge is deliberately
        // done after derivation so it never feeds back into material math.
        for (Map.Entry<ResourceLocation, Map<String, Integer>> entry : aspects.entrySet()) {
            TsukiAspectRules.mergeMax(entry.getValue(), semantic.getOrDefault(entry.getKey(), Map.of()));
        }

        // Final material floor: a crafted item must not end up with fewer aspects (or smaller
        // amounts) than the strongest ingredient that went into it, per crafted item. This is a
        // max-per-aspect floor, not a sum, so it cannot snowball along long recipe chains.
        applyMaterialFloor(recipes, aspects);

        // Apex treasures are hand-authored: overwrite whatever recipe math produced so their
        // aspect composition stays exactly as designed.
        for (Map.Entry<ResourceLocation, Map<String, Integer>> entry : aspects.entrySet()) {
            Map<String, Integer> pinned = TsukiAspectRules.pinnedAspects(entry.getKey().getPath());
            if (pinned != null) {
                entry.setValue(pinned);
            }
        }

        JsonObject itemValues = new JsonObject();
        for (Map.Entry<ResourceLocation, Map<String, Integer>> entry : aspects.entrySet()) {
            Map<String, Integer> values = entry.getValue();
            if (values.isEmpty() || !BuiltInRegistries.ITEM.containsKey(entry.getKey())) {
                continue;
            }
            itemValues.add(entry.getKey().toString(), toArray(values));
        }

        JsonObject entityValues = new JsonObject();
        for (Map.Entry<ResourceKey<EntityType<?>>, EntityType<?>> entry
                : BuiltInRegistries.ENTITY_TYPE.entrySet()) {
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

    /* --------------------------------------------------------------------------------------- */
    /* Recipe resolution                                                                       */
    /* --------------------------------------------------------------------------------------- */

    private void resolve(List<RecipeSpec> recipes, Map<ResourceLocation, Map<String, Integer>> aspects) {
        for (int pass = 0; pass < RESOLVE_PASSES; pass++) {
            boolean changed = false;
            for (RecipeSpec recipe : recipes) {
                if (!NAMESPACE.equals(recipe.result().getNamespace())
                        || !BuiltInRegistries.ITEM.containsKey(recipe.result())) {
                    continue;
                }
                Map<String, Integer> derived = derive(recipe, aspects);
                if (derived.isEmpty()) {
                    continue;
                }
                Map<String, Integer> current = aspects.get(recipe.result());
                if (current == null) {
                    current = new TreeMap<>();
                    aspects.put(recipe.result(), current);
                }
                for (Map.Entry<String, Integer> entry : derived.entrySet()) {
                    int old = current.getOrDefault(entry.getKey(), 0);
                    if (entry.getValue() > old) {
                        current.put(entry.getKey(), Math.min(MAX_AMOUNT_PER_ASPECT, entry.getValue()));
                        changed = true;
                    }
                }
            }
            if (!changed) {
                break;
            }
        }
    }

    private void applyMaterialFloor(List<RecipeSpec> recipes,
            Map<ResourceLocation, Map<String, Integer>> aspects) {
        for (int pass = 0; pass < RESOLVE_PASSES; pass++) {
            boolean changed = false;
            for (RecipeSpec recipe : recipes) {
                if (!NAMESPACE.equals(recipe.result().getNamespace())
                        || !BuiltInRegistries.ITEM.containsKey(recipe.result())) {
                    continue;
                }
                Map<String, Integer> floor = new TreeMap<>();
                for (IngredientSpec ingredient : recipe.ingredients()) {
                    if (isToolIngredient(ingredient)) {
                        continue;
                    }
                    for (Map.Entry<String, Integer> entry
                            : ingredientAspects(ingredient, aspects).entrySet()) {
                        floor.merge(entry.getKey(), entry.getValue(), Math::max);
                    }
                }
                if (floor.isEmpty()) {
                    continue;
                }
                Map<String, Integer> current = aspects.computeIfAbsent(recipe.result(), key -> new TreeMap<>());
                int count = Math.max(1, recipe.resultCount());
                for (Map.Entry<String, Integer> entry : floor.entrySet()) {
                    int target = Math.min(MAX_AMOUNT_PER_ASPECT,
                            (entry.getValue() + count - 1) / count);
                    if (target > current.getOrDefault(entry.getKey(), 0)) {
                        current.put(entry.getKey(), target);
                        changed = true;
                    }
                }
            }
            if (!changed) {
                return;
            }
        }
    }

    private Map<String, Integer> derive(RecipeSpec recipe,
            Map<ResourceLocation, Map<String, Integer>> aspects) {
        Map<String, Integer> total = new TreeMap<>();
        for (IngredientSpec ingredient : recipe.ingredients()) {
            if (isToolIngredient(ingredient)) {
                continue;
            }
            Map<String, Integer> value = ingredientAspects(ingredient, aspects);
            if (value.isEmpty()) {
                continue;
            }
            for (Map.Entry<String, Integer> entry : value.entrySet()) {
                total.merge(entry.getKey(), entry.getValue() * ingredient.count(), Integer::sum);
            }
        }
        for (ResourceLocation fluid : recipe.fluids()) {
            for (Map.Entry<String, Integer> entry : TsukiAspectRules.forFluid(fluid).entrySet()) {
                total.merge(entry.getKey(), entry.getValue(), Integer::sum);
            }
        }
        Map<String, Integer> result = new TreeMap<>();
        int count = Math.max(1, recipe.resultCount());
        for (Map.Entry<String, Integer> entry : total.entrySet()) {
            int amount = scale(entry.getValue(), count);
            if (amount > 0) {
                result.put(entry.getKey(), amount);
            }
        }
        return result;
    }

    private static int scale(int total, int count) {
        double value = total * INGREDIENT_SCALE / count;
        if (value >= INGREDIENT_SCALE && value < 1.0D) {
            return 1;
        }
        return (int) value;
    }

    private static boolean isToolIngredient(IngredientSpec ingredient) {
        if (ingredient.tag() == null) {
            return false;
        }
        String path = ingredient.tag().getPath().toLowerCase(Locale.ROOT);
        return path.startsWith("tools/") || path.equals("axes") || path.startsWith("tools/knives")
                || path.contains("hammer");
    }

    private Map<String, Integer> ingredientAspects(IngredientSpec ingredient,
            Map<ResourceLocation, Map<String, Integer>> aspects) {
        if (ingredient.item() != null) {
            return itemAspects(ingredient.item(), aspects);
        }
        if (ingredient.tag() != null) {
            ResourceLocation representative = resolveTag(ingredient.tag().toString(), new HashSet<>());
            if (representative != null) {
                return itemAspects(representative, aspects);
            }
            return TsukiAspectRules.forTag(ingredient.tag().toString());
        }
        return Map.of();
    }

    private Map<String, Integer> itemAspects(ResourceLocation id,
            Map<ResourceLocation, Map<String, Integer>> aspects) {
        if (NAMESPACE.equals(id.getNamespace())) {
            Map<String, Integer> values = aspects.get(id);
            if (values != null) {
                return values;
            }
            Item item = BuiltInRegistries.ITEM.get(id);
            if (item != null) {
                return TsukiAspectRules.forTsukiItem(item, id.getPath());
            }
        }
        return TsukiAspectRules.forExternalItem(id);
    }

    /* --------------------------------------------------------------------------------------- */
    /* Recipe loading                                                                          */
    /* --------------------------------------------------------------------------------------- */

    private List<RecipeSpec> loadRecipes(Path root, Path mainResources) {
        List<RecipeSpec> recipes = new ArrayList<>();
        Set<Path> directories = new LinkedHashSet<>();
        directories.add(root.resolve("data/tsuki/recipe"));
        if (mainResources != null) {
            directories.add(mainResources.resolve("data/tsuki/recipe"));
        }
        for (Path directory : directories) {
            if (!Files.isDirectory(directory)) {
                continue;
            }
            try (Stream<Path> paths = Files.walk(directory)) {
                paths.filter(Files::isRegularFile)
                        .filter(path -> path.getFileName().toString().endsWith(".json"))
                        .forEach(path -> parseRecipeFile(path, recipes));
            } catch (IOException ignored) {
                // A missing recipe folder simply means there is nothing to inherit from.
            }
        }
        return recipes;
    }

    private void parseRecipeFile(Path path, List<RecipeSpec> out) {
        JsonObject json;
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            JsonElement element = JsonParser.parseReader(reader);
            if (!element.isJsonObject()) {
                return;
            }
            json = element.getAsJsonObject();
        } catch (RuntimeException | IOException ignored) {
            return;
        }

        String type = json.has("type") ? json.get("type").getAsString() : "";
        List<IngredientSpec> ingredients = new ArrayList<>();
        List<ResourceLocation> fluids = new ArrayList<>();

        if (type.equals("minecraft:crafting_shaped")) {
            parseShapedIngredients(json, ingredients);
        } else {
            parseIngredientList(json.get("ingredients"), ingredients);
            parseIngredientElement(json.get("ingredient"), ingredients);
            parseIngredientElement(json.get("base"), ingredients);
            parseIngredientElement(json.get("addition"), ingredients);
            parseIngredientElement(json.get("template"), ingredients);
            parseIngredientElement(json.get("container"), ingredients);
        }
        parseFluid(json.get("fluid"), fluids);

        List<ResultSpec> results = new ArrayList<>();
        parseResult(json.get("result"), results);
        parseResultList(json.get("results"), results);
        parseResultList(json.get("byproducts"), results);

        for (ResultSpec result : results) {
            if (result.id() == null || result.id().getPath().equals("empty")) {
                continue;
            }
            out.add(new RecipeSpec(result.id(), result.count(), ingredients, fluids));
        }

        JsonElement resultFluid = json.get("result_fluid");
        if (resultFluid != null && resultFluid.isJsonObject()) {
            JsonObject fluidObject = resultFluid.getAsJsonObject();
            if (fluidObject.has("fluid")) {
                ResourceLocation fluid = parseId(fluidObject.get("fluid").getAsString());
                if (fluid != null && !fluid.getPath().equals("empty")
                        && NAMESPACE.equals(fluid.getNamespace())) {
                    for (ResourceLocation item : fluidItems(fluid)) {
                        out.add(new RecipeSpec(item, 1, ingredients, fluids));
                    }
                }
            }
        }
    }

    private static void parseShapedIngredients(JsonObject json, List<IngredientSpec> out) {
        JsonElement keyElement = json.get("key");
        JsonElement patternElement = json.get("pattern");
        if (keyElement == null || !keyElement.isJsonObject() || patternElement == null
                || !patternElement.isJsonArray()) {
            return;
        }
        JsonObject key = keyElement.getAsJsonObject();
        Map<Character, IngredientSpec> bySymbol = new HashMap<>();
        for (Map.Entry<String, JsonElement> entry : key.entrySet()) {
            String symbol = entry.getKey();
            if (symbol.isEmpty()) {
                continue;
            }
            List<IngredientSpec> parsed = new ArrayList<>();
            parseIngredientElement(entry.getValue(), parsed);
            if (!parsed.isEmpty()) {
                bySymbol.put(symbol.charAt(0), parsed.get(0));
            }
        }
        Map<Character, Integer> counts = new LinkedHashMap<>();
        for (JsonElement rowElement : patternElement.getAsJsonArray()) {
            String row = rowElement.getAsString();
            for (int i = 0; i < row.length(); i++) {
                char symbol = row.charAt(i);
                if (symbol != ' ') {
                    counts.merge(symbol, 1, Integer::sum);
                }
            }
        }
        for (Map.Entry<Character, Integer> entry : counts.entrySet()) {
            IngredientSpec base = bySymbol.get(entry.getKey());
            if (base != null) {
                out.add(new IngredientSpec(base.item(), base.tag(), base.count() * entry.getValue()));
            }
        }
    }

    private static void parseIngredientList(JsonElement element, List<IngredientSpec> out) {
        if (element == null || !element.isJsonArray()) {
            return;
        }
        for (JsonElement child : element.getAsJsonArray()) {
            parseIngredientElement(child, out);
        }
    }

    private static void parseIngredientElement(JsonElement element, List<IngredientSpec> out) {
        if (element == null || element.isJsonNull()) {
            return;
        }
        if (element.isJsonArray()) {
            // Alternatives: the first concrete option is Thaumaturge's representative ingredient.
            for (JsonElement child : element.getAsJsonArray()) {
                List<IngredientSpec> parsed = new ArrayList<>();
                parseIngredientElement(child, parsed);
                if (!parsed.isEmpty()) {
                    out.add(parsed.get(0));
                    return;
                }
            }
            return;
        }
        if (!element.isJsonObject()) {
            return;
        }
        JsonObject object = element.getAsJsonObject();
        if (object.has("ingredient")) {
            int count = object.has("count") ? Math.max(1, object.get("count").getAsInt()) : 1;
            List<IngredientSpec> parsed = new ArrayList<>();
            parseIngredientElement(object.get("ingredient"), parsed);
            for (IngredientSpec spec : parsed) {
                out.add(new IngredientSpec(spec.item(), spec.tag(), spec.count() * count));
            }
            return;
        }
        if (object.has("item")) {
            ResourceLocation id = parseId(object.get("item").getAsString());
            if (id != null) {
                out.add(new IngredientSpec(id, null, 1));
            }
            return;
        }
        if (object.has("tag")) {
            ResourceLocation id = parseId(object.get("tag").getAsString());
            if (id != null) {
                out.add(new IngredientSpec(null, id, 1));
            }
            return;
        }
        if (object.has("id")) {
            ResourceLocation id = parseId(object.get("id").getAsString());
            if (id != null) {
                out.add(new IngredientSpec(id, null, 1));
            }
            return;
        }
        if (object.has("type")) {
            String ingredientType = object.get("type").getAsString();
            if (ingredientType.equals("neoforge:difference") && object.has("base")) {
                parseIngredientElement(object.get("base"), out);
            } else if (object.has("ingredients")) {
                // Compound / union ingredient: keep the first option, matching Thaumaturge.
                JsonElement ingredients = object.get("ingredients");
                if (ingredients.isJsonArray() && !ingredients.getAsJsonArray().isEmpty()) {
                    parseIngredientElement(ingredients.getAsJsonArray().get(0), out);
                }
            } else if (object.has("base")) {
                parseIngredientElement(object.get("base"), out);
            }
        }
    }

    private static void parseResult(JsonElement element, List<ResultSpec> out) {
        if (element == null || element.isJsonNull()) {
            return;
        }
        if (element.isJsonObject()) {
            JsonObject object = element.getAsJsonObject();
            if (object.has("id")) {
                ResourceLocation id = parseId(object.get("id").getAsString());
                int count = object.has("count") ? Math.max(1, object.get("count").getAsInt()) : 1;
                if (id != null) {
                    out.add(new ResultSpec(id, count));
                }
            } else if (object.has("item")) {
                ResourceLocation id = parseId(object.get("item").getAsString());
                int count = object.has("count") ? Math.max(1, object.get("count").getAsInt()) : 1;
                if (id != null) {
                    out.add(new ResultSpec(id, count));
                }
            }
        } else if (element.isJsonPrimitive() && element.getAsJsonPrimitive().isString()) {
            ResourceLocation id = parseId(element.getAsString());
            if (id != null) {
                out.add(new ResultSpec(id, 1));
            }
        }
    }

    private static void parseResultList(JsonElement element, List<ResultSpec> out) {
        if (element == null || !element.isJsonArray()) {
            return;
        }
        for (JsonElement child : element.getAsJsonArray()) {
            parseResult(child, out);
        }
    }

    private static void parseFluid(JsonElement element, List<ResourceLocation> out) {
        if (element == null || !element.isJsonObject()) {
            return;
        }
        JsonObject object = element.getAsJsonObject();
        if (object.has("fluid")) {
            ResourceLocation id = parseId(object.get("fluid").getAsString());
            if (id != null) {
                out.add(id);
            }
        } else if (object.has("fluidTag")) {
            String path = object.get("fluidTag").getAsString().toLowerCase(Locale.ROOT);
            if (path.contains("water")) {
                out.add(ResourceLocation.parse("minecraft:water"));
            } else if (path.contains("milk")) {
                out.add(ResourceLocation.parse("minecraft:milk"));
            } else if (path.contains("lava")) {
                out.add(ResourceLocation.parse("minecraft:lava"));
            }
        }
    }

    private List<ResourceLocation> fluidItems(ResourceLocation fluid) {
        List<ResourceLocation> items = new ArrayList<>(2);
        String path = fluid.getPath();
        ResourceLocation bottle = ResourceLocation.tryParse(NAMESPACE + ":" + path + "_bottle");
        if (bottle != null && BuiltInRegistries.ITEM.containsKey(bottle)) {
            items.add(bottle);
        }
        ResourceLocation bucket = ResourceLocation.tryParse(NAMESPACE + ":" + path + "_bucket");
        if (bucket != null && BuiltInRegistries.ITEM.containsKey(bucket)) {
            items.add(bucket);
        }
        return items;
    }

    /* --------------------------------------------------------------------------------------- */
    /* Tags                                                                                    */
    /* --------------------------------------------------------------------------------------- */

    private void loadTags(Path root, Path mainResources) {
        Set<Path> bases = new LinkedHashSet<>();
        bases.add(root);
        if (mainResources != null) {
            bases.add(mainResources);
        }
        for (Path base : bases) {
            Path data = base.resolve("data");
            if (!Files.isDirectory(data)) {
                continue;
            }
            try (Stream<Path> paths = Files.walk(data)) {
                paths.filter(Files::isRegularFile)
                        .filter(path -> path.getFileName().toString().endsWith(".json"))
                        .filter(path -> path.toString().replace('\\', '/').contains("/tags/item/"))
                        .forEach(path -> parseTagFile(base, path));
            } catch (IOException ignored) {
                // Missing tags are handled by the fallback rules.
            }
        }
    }

    private void parseTagFile(Path base, Path path) {
        String relative = base.relativize(path).toString().replace('\\', '/');
        int marker = relative.indexOf("/tags/item/");
        if (marker <= 0) {
            return;
        }
        String namespace = relative.substring(0, marker);
        String tagPath = relative.substring(marker + "/tags/item/".length(),
                relative.length() - ".json".length());
        String tagId = namespace + ":" + tagPath;
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            JsonElement element = JsonParser.parseReader(reader);
            if (!element.isJsonObject()) {
                return;
            }
            JsonElement values = element.getAsJsonObject().get("values");
            if (values == null || !values.isJsonArray()) {
                return;
            }
            List<String> members = new ArrayList<>();
            for (JsonElement value : values.getAsJsonArray()) {
                if (value.isJsonPrimitive() && value.getAsJsonPrimitive().isString()) {
                    members.add(value.getAsString());
                } else if (value.isJsonObject() && value.getAsJsonObject().has("id")) {
                    members.add(value.getAsJsonObject().get("id").getAsString());
                }
            }
            tagIndex.put(tagId, members);
        } catch (RuntimeException | IOException ignored) {
            // Unreadable tags simply fall back to the generic aspect rules.
        }
    }

    private ResourceLocation resolveTag(String tagId, Set<String> visiting) {
        if (tagCache.containsKey(tagId)) {
            return tagCache.get(tagId);
        }
        if (!visiting.add(tagId)) {
            return null;
        }
        ResourceLocation resolved = null;
        try {
            String hint = TsukiAspectRules.tagHint(tagId);
            if (hint != null) {
                ResourceLocation hinted = parseId(hint);
                if (hinted != null && BuiltInRegistries.ITEM.containsKey(hinted)) {
                    resolved = hinted;
                }
            }
            if (resolved == null) {
                List<String> members = tagIndex.get(tagId);
                if (members != null) {
                    List<ResourceLocation> candidates = new ArrayList<>();
                    for (String member : members) {
                        if (member.startsWith("#")) {
                            ResourceLocation nested = resolveTag(member.substring(1), visiting);
                            if (nested != null) {
                                candidates.add(nested);
                            }
                        } else {
                            ResourceLocation id = parseId(member);
                            if (id != null && BuiltInRegistries.ITEM.containsKey(id)) {
                                candidates.add(id);
                            }
                        }
                    }
                    resolved = pickCandidate(candidates);
                }
            }
            if (resolved == null && NAMESPACE.equals(tagId.split(":", 2)[0])) {
                ResourceLocation sameName = parseId(tagId);
                if (sameName != null && BuiltInRegistries.ITEM.containsKey(sameName)) {
                    resolved = sameName;
                }
            }
        } finally {
            visiting.remove(tagId);
        }
        tagCache.put(tagId, resolved);
        return resolved;
    }

    private static ResourceLocation pickCandidate(List<ResourceLocation> candidates) {
        if (candidates.isEmpty()) {
            return null;
        }
        for (ResourceLocation candidate : candidates) {
            if (candidate.getNamespace().equals(NAMESPACE)) {
                return candidate;
            }
        }
        for (ResourceLocation candidate : candidates) {
            if (candidate.getNamespace().equals("minecraft")) {
                return candidate;
            }
        }
        return candidates.get(0);
    }

    private static Path findMainResources(Path root) {
        Path parent = root.getParent();
        if (parent != null && parent.getParent() != null) {
            Path candidate = parent.getParent().resolve("main").resolve("resources");
            if (Files.isDirectory(candidate)) {
                return candidate;
            }
        }
        Path local = Path.of("src", "main", "resources");
        return Files.isDirectory(local) ? local : null;
    }

    private static ResourceLocation parseId(String value) {
        try {
            return ResourceLocation.tryParse(value);
        } catch (RuntimeException ignored) {
            return null;
        }
    }

    /* --------------------------------------------------------------------------------------- */
    /* Entities and output                                                                     */
    /* --------------------------------------------------------------------------------------- */

    private static Map<String, Integer> entityAspects(String path) {
        Map<String, Integer> aspects = new TreeMap<>();
        switch (path) {
            case "samurai_illager" -> {
                TsukiAspectRules.put(aspects, TsukiAspectRules.HUMANUS, 8);
                TsukiAspectRules.put(aspects, TsukiAspectRules.AVERSIO, 6);
                TsukiAspectRules.put(aspects, TsukiAspectRules.INSTRUMENTUM, 6);
                TsukiAspectRules.put(aspects, TsukiAspectRules.ORDO, 3);
            }
            case "kakeziku" -> {
                TsukiAspectRules.put(aspects, TsukiAspectRules.COGNITIO, 5);
                TsukiAspectRules.put(aspects, TsukiAspectRules.HERBA, 5);
                TsukiAspectRules.put(aspects, TsukiAspectRules.FABRICO, 3);
                TsukiAspectRules.put(aspects, TsukiAspectRules.SENSUS, 2);
            }
            case "seat" -> {
                TsukiAspectRules.put(aspects, TsukiAspectRules.VACUOS, 1);
                TsukiAspectRules.put(aspects, TsukiAspectRules.FABRICO, 1);
                TsukiAspectRules.put(aspects, TsukiAspectRules.HERBA, 2);
            }
            default -> {
                TsukiAspectRules.put(aspects, TsukiAspectRules.BESTIA, 5);
                TsukiAspectRules.put(aspects, TsukiAspectRules.VICTUS, 5);
            }
        }
        return aspects;
    }

    private static JsonArray toArray(Map<String, Integer> aspects) {
        JsonArray array = new JsonArray();
        for (Map.Entry<String, Integer> entry : aspects.entrySet()) {
            if (entry.getValue() <= 0) {
                continue;
            }
            JsonObject object = new JsonObject();
            object.addProperty("aspect", entry.getKey());
            object.addProperty("amount", Math.min(MAX_AMOUNT_PER_ASPECT, entry.getValue()));
            array.add(object);
        }
        return array;
    }

    @Override
    public String getName() {
        return "Tsuki Thaumaturge Aspects";
    }

    private record IngredientSpec(ResourceLocation item, ResourceLocation tag, int count) {}

    private record ResultSpec(ResourceLocation id, int count) {}

    private record RecipeSpec(ResourceLocation result, int resultCount,
            List<IngredientSpec> ingredients, List<ResourceLocation> fluids) {}
}
