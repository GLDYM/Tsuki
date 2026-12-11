package cn.mcmod.tsuki.data.compat;

import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import cn.mcmod.mmlib.item.IFoodLike;
import cn.mcmod.mmlib.item.info.FoodInfo;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;

/**
 * Hand-authored aspect rules for Tsuki items and the ingredients they are made from.
 * <p>
 * These rules supply the <em>semantic</em> baseline for an item (what it is, what it is used for).
 * The data provider then merges the aspect composition of the item's recipes on top, so a crafted
 * item never ends up with less of a material aspect than the materials that went into it.
 * <p>
 * Aspect values are intentionally small and additive: Thaumaturge's own data map uses amounts in
 * the 1-20 range for most items, with equipment going higher through the equipment bonus.
 */
public final class TsukiAspectRules {
    /* Primal aspects */
    public static final String AER = "thaumaturge:aer";
    public static final String TERRA = "thaumaturge:terra";
    public static final String IGNIS = "thaumaturge:ignis";
    public static final String AQUA = "thaumaturge:aqua";
    public static final String ORDO = "thaumaturge:ordo";
    public static final String PERDITIO = "thaumaturge:perditio";
    /* Compound aspects */
    public static final String ALIENIS = "thaumaturge:alienis";
    public static final String ALKIMIA = "thaumaturge:alkimia";
    public static final String AURAM = "thaumaturge:auram";
    public static final String AVERSIO = "thaumaturge:aversio";
    public static final String BESTIA = "thaumaturge:bestia";
    public static final String COGNITIO = "thaumaturge:cognitio";
    public static final String DESIDERIUM = "thaumaturge:desiderium";
    public static final String EXANIMIS = "thaumaturge:exanimis";
    public static final String FABRICO = "thaumaturge:fabrico";
    public static final String GELUM = "thaumaturge:gelum";
    public static final String HERBA = "thaumaturge:herba";
    public static final String HUMANUS = "thaumaturge:humanus";
    public static final String INSTRUMENTUM = "thaumaturge:instrumentum";
    public static final String LUX = "thaumaturge:lux";
    public static final String MACHINA = "thaumaturge:machina";
    public static final String METALLUM = "thaumaturge:metallum";
    public static final String MORTUUS = "thaumaturge:mortuus";
    public static final String MOTUS = "thaumaturge:motus";
    public static final String PERMUTATIO = "thaumaturge:permutatio";
    public static final String POTENTIA = "thaumaturge:potentia";
    public static final String PRAECANTATIO = "thaumaturge:praecantatio";
    public static final String PRAEMUNIO = "thaumaturge:praemunio";
    public static final String SENSUS = "thaumaturge:sensus";
    public static final String SPIRITUS = "thaumaturge:spiritus";
    public static final String TENEBRAE = "thaumaturge:tenebrae";
    public static final String VACUOS = "thaumaturge:vacuos";
    public static final String VINCULUM = "thaumaturge:vinculum";
    public static final String VICTUS = "thaumaturge:victus";
    public static final String VITIUM = "thaumaturge:vitium";
    public static final String VITREUS = "thaumaturge:vitreus";
    public static final String VOLATUS = "thaumaturge:volatus";

    private static final Map<String, Map<String, Integer>> EXPLICIT = new TreeMap<>();
    private static final Map<String, Map<String, Integer>> REFERENCE = new TreeMap<>();
    private static final Map<String, String> TAG_HINTS = new TreeMap<>();
    /** Items whose aspects are authored by hand and must not be changed by recipe math. */
    private static final Map<String, Map<String, Integer>> PINNED = new TreeMap<>();

    static {
        /* ---- Apex treasures: fixed, deliberately high aspect values ---- */
        putPinned("magatama_white",
                PRAECANTATIO, 24, AURAM, 16, POTENTIA, 16, SPIRITUS, 12, ORDO, 12, LUX, 14,
                AER, 20, VOLATUS, 20, MOTUS, 15);
        putPinned("magatama_blue",
                PRAECANTATIO, 24, AURAM, 16, POTENTIA, 18, SPIRITUS, 12, ORDO, 10, LUX, 10,
                AQUA, 20, AER, 18, MOTUS, 12, PERMUTATIO, 8);
        putPinned("magatama_green",
                PRAECANTATIO, 24, AURAM, 16, POTENTIA, 16, SPIRITUS, 12, ORDO, 10, LUX, 10,
                HERBA, 25, VICTUS, 20, TERRA, 12, AQUA, 12);
        putPinned("magatama_orange",
                PRAECANTATIO, 24, AURAM, 16, POTENTIA, 16, SPIRITUS, 12, ORDO, 10, LUX, 10,
                VICTUS, 25, BESTIA, 18, AQUA, 12, DESIDERIUM, 12);
        putPinned("magatama_pink",
                PRAECANTATIO, 24, AURAM, 16, POTENTIA, 16, SPIRITUS, 12, ORDO, 10, LUX, 12,
                VICTUS, 20, DESIDERIUM, 15, SENSUS, 15, AQUA, 8);
        putPinned("magatama_purple",
                PRAECANTATIO, 24, AURAM, 16, POTENTIA, 16, SPIRITUS, 12, ORDO, 10, LUX, 8,
                AVERSIO, 18, BESTIA, 15, TENEBRAE, 12, SENSUS, 12, VINCULUM, 8);
        putPinned("magatama_red",
                PRAECANTATIO, 24, AURAM, 16, POTENTIA, 16, SPIRITUS, 12, ORDO, 8, LUX, 8,
                AVERSIO, 25, IGNIS, 20, MORTUUS, 15, BESTIA, 12, TENEBRAE, 10);
        putPinned("yata_no_kagami",
                PRAECANTATIO, 32, AURAM, 28, POTENTIA, 20, SPIRITUS, 24, ORDO, 24, LUX, 40,
                METALLUM, 45, PERMUTATIO, 28, VITREUS, 18, COGNITIO, 16, PERDITIO, 16);

        /* ---- Special Tsuki items that keyword rules cannot describe well ---- */
        putExplicit("alkaline", ALKIMIA, 6, AQUA, 3, PERDITIO, 3, IGNIS, 1);
        putExplicit("bitters", ALKIMIA, 5, AQUA, 3, HERBA, 2, SENSUS, 1);
        putExplicit("bamboo_charcoal", IGNIS, 5, POTENTIA, 5, HERBA, 2);
        putExplicit("bamboo_charcoal_block", IGNIS, 15, POTENTIA, 15, HERBA, 6);
        putExplicit("bento_box", HERBA, 8, FABRICO, 5, VACUOS, 2);
        putExplicit("black_pepper", HERBA, 5, IGNIS, 2, SENSUS, 2);
        putExplicit("broom", HERBA, 10, FABRICO, 4, INSTRUMENTUM, 3);
        putExplicit("buckwheat", HERBA, 5, VICTUS, 2);
        putExplicit("charcoal_powder", IGNIS, 5, TERRA, 3, PERDITIO, 2);
        putExplicit("chestnut", HERBA, 5, VICTUS, 3, PRAEMUNIO, 2);
        putExplicit("chestnut_burrs", HERBA, 3, PERDITIO, 2, PRAEMUNIO, 2);
        putExplicit("chopping_board", HERBA, 10, FABRICO, 5, INSTRUMENTUM, 3);
        putExplicit("cooking_pot", METALLUM, 10, AQUA, 5, IGNIS, 5, ALKIMIA, 3, FABRICO, 3);
        putExplicit("curry_powder", HERBA, 5, IGNIS, 4, SENSUS, 3);
        putExplicit("curry_sauce", HERBA, 8, VICTUS, 5, IGNIS, 3, AQUA, 3);
        putExplicit("dashi", AQUA, 6, BESTIA, 3, HERBA, 2);
        putExplicit("distiller", METALLUM, 12, MACHINA, 10, ALKIMIA, 12, FABRICO, 5, AQUA, 3);
        putExplicit("earl_grey_leaves", HERBA, 6, SENSUS, 4, AER, 1);
        putExplicit("fermenter", METALLUM, 12, MACHINA, 8, ALKIMIA, 12, VINCULUM, 3, FABRICO, 5);
        putExplicit("food_oil_bucket", HERBA, 8, VICTUS, 8, AQUA, 2);
        putExplicit("gold_sprinkler", METALLUM, 15, MACHINA, 8, AQUA, 10, MOTUS, 3);
        putExplicit("grape_splint", HERBA, 8, FABRICO, 3);
        putExplicit("grape_splint_stand", HERBA, 10, FABRICO, 5);
        putExplicit("hop", HERBA, 5, AQUA, 2, VICTUS, 2);
        putExplicit("ice_cube", GELUM, 5, AQUA, 2);
        putExplicit("imogara", HERBA, 8, TERRA, 3);
        putExplicit("iron_sand", TERRA, 5, METALLUM, 6, PERDITIO, 1);
        putExplicit("iron_sprinkler", METALLUM, 12, MACHINA, 8, AQUA, 10, MOTUS, 3);
        putExplicit("kaeshi", HERBA, 5, VICTUS, 3, AQUA, 3, ALKIMIA, 2);
        putExplicit("kakeziku", COGNITIO, 5, HERBA, 5, FABRICO, 3, SENSUS, 2);
        putExplicit("kawara", TERRA, 10, IGNIS, 4, ORDO, 3, FABRICO, 2);
        putExplicit("kawara_block", TERRA, 12, IGNIS, 5, ORDO, 4, FABRICO, 2);
        putExplicit("kitunebi", LUX, 10, IGNIS, 4, PRAECANTATIO, 4, AER, 3, SPIRITUS, 2, AURAM, 2);
        putExplicit("kouji", HERBA, 5, VICTUS, 3, ALKIMIA, 3);
        putExplicit("lighthouse_illumination", LUX, 15, VITREUS, 5, IGNIS, 2, FABRICO, 3);
        putExplicit("lumber_bamboo", HERBA, 5, FABRICO, 1);
        putExplicit("lumber_maple", HERBA, 5, FABRICO, 1);
        putExplicit("lumber_sakura", HERBA, 5, FABRICO, 1);
        putExplicit("lumber_ume", HERBA, 5, FABRICO, 1);
        putExplicit("maple_spile", HERBA, 5, METALLUM, 3, INSTRUMENTUM, 2);
        putExplicit("maple_syrup", HERBA, 5, AQUA, 3, VICTUS, 3, DESIDERIUM, 2);
        putExplicit("mayo", BESTIA, 4, AQUA, 2, VICTUS, 3);
        putExplicit("minced_meat", BESTIA, 6, VICTUS, 6);
        putExplicit("mint", HERBA, 5, AQUA, 2, AER, 2);
        putExplicit("mirin", HERBA, 5, AQUA, 5, ALKIMIA, 2, DESIDERIUM, 2);
        putExplicit("mirin_kasu", HERBA, 5, VICTUS, 3, ALKIMIA, 2);
        putExplicit("miso", HERBA, 5, VICTUS, 4, ALKIMIA, 2, TERRA, 2);
        putExplicit("mocha", HERBA, 5, SENSUS, 4, POTENTIA, 2, AQUA, 2);
        putExplicit("molasses", HERBA, 3, DESIDERIUM, 3, AQUA, 2, IGNIS, 1);
        putExplicit("mythery_mix", PRAECANTATIO, 12, ALKIMIA, 10, AQUA, 8, SENSUS, 6, VICTUS, 4, AURAM, 4);
        putExplicit("nuka", HERBA, 5, VICTUS, 3, TERRA, 2);
        putExplicit("obon", HERBA, 8, FABRICO, 5, SENSUS, 4, MORTUUS, 3, LUX, 3);
        putExplicit("pepper_splint", HERBA, 8, FABRICO, 3);
        putExplicit("peppercorn_green", HERBA, 5, IGNIS, 2, SENSUS, 2);
        putExplicit("peppercorn_red", HERBA, 5, IGNIS, 2, SENSUS, 2);
        putExplicit("red_bean", HERBA, 5, VICTUS, 3, TERRA, 1);
        putExplicit("sagegane", METALLUM, 12, TERRA, 4, IGNIS, 2);
        putExplicit("sake_kasu", HERBA, 5, VICTUS, 3, ALKIMIA, 2);
        putExplicit("sakura_coin", METALLUM, 10, DESIDERIUM, 5, FABRICO, 3, PRAECANTATIO, 2, AURAM, 1);
        putExplicit("sakura_diamond", VITREUS, 15, DESIDERIUM, 10, PRAECANTATIO, 5, LUX, 2, AURAM, 2);
        putExplicit("sakura_diamond_block", VITREUS, 30, DESIDERIUM, 20, PRAECANTATIO, 10, LUX, 4);
        putExplicit("salt", TERRA, 5, AQUA, 3, ORDO, 1);
        putExplicit("shaker", VITREUS, 8, METALLUM, 5, FABRICO, 3, VACUOS, 3);
        putExplicit("sheath", BESTIA, 5, FABRICO, 5, PRAEMUNIO, 3);
        putExplicit("shoji", HERBA, 10, FABRICO, 4, LUX, 3, COGNITIO, 1);
        putExplicit("soybean", HERBA, 5, VICTUS, 3, TERRA, 1);
        putExplicit("soysauce", HERBA, 5, AQUA, 4, VICTUS, 3, ALKIMIA, 2);
        putExplicit("stone_mortar", TERRA, 10, FABRICO, 5, INSTRUMENTUM, 3, VACUOS, 2);
        putExplicit("straw", HERBA, 5, FABRICO, 2);
        putExplicit("straw_block", HERBA, 12, FABRICO, 4);
        putExplicit("straw_hat", HERBA, 8, FABRICO, 5, PRAEMUNIO, 2);
        putExplicit("taiko", BESTIA, 10, SENSUS, 15, FABRICO, 5, AER, 5);
        putExplicit("tamahagane", METALLUM, 15, IGNIS, 3, ORDO, 3);
        putExplicit("tatami", HERBA, 10, FABRICO, 4, ORDO, 2);
        putExplicit("tatara", TERRA, 10, IGNIS, 12, METALLUM, 8, MACHINA, 5, FABRICO, 5);
        putExplicit("tempura_batter", HERBA, 6, BESTIA, 3, VICTUS, 3, AQUA, 2);
        putExplicit("tofu", HERBA, 5, VICTUS, 4, AQUA, 2);
        putExplicit("umeboshi", HERBA, 5, VICTUS, 3, AQUA, 2, ALKIMIA, 1);
        putExplicit("vanilla", HERBA, 5, SENSUS, 5, DESIDERIUM, 3);
        putExplicit("vanilla_roast", HERBA, 4, SENSUS, 6, DESIDERIUM, 4, IGNIS, 1);
        putExplicit("vanilla_splint", HERBA, 8, FABRICO, 3, SENSUS, 2);
        putExplicit("vinegar", AQUA, 5, ALKIMIA, 4, PERDITIO, 1);
        putExplicit("red_vinegar", AQUA, 5, ALKIMIA, 4, PERDITIO, 1, IGNIS, 1);
        putExplicit("wall_light", LUX, 8, TERRA, 5, FABRICO, 3);
        putExplicit("windbell", METALLUM, 8, VITREUS, 6, AER, 5, SENSUS, 3);
        putExplicit("worcester_sauce", HERBA, 6, AQUA, 4, VICTUS, 4, ALKIMIA, 2, IGNIS, 1);
        putExplicit("yata_no_kagami", METALLUM, 20, LUX, 15, PRAECANTATIO, 15, SPIRITUS, 10, ORDO, 10, AURAM, 8);
        putExplicit("yeast", VICTUS, 3, ALKIMIA, 3, HERBA, 2);
        putExplicit("zuku", METALLUM, 10, TERRA, 4);
        putExplicit("zuku_ingot", METALLUM, 15, ORDO, 2, IGNIS, 2);
        putExplicit("steel_ingot", METALLUM, 15, ORDO, 3, IGNIS, 2);
        putExplicit("music_disc_miko", SENSUS, 20, AER, 15, COGNITIO, 10, PRAECANTATIO, 5, AURAM, 2);
        putExplicit("music_disc_shoegaze", SENSUS, 20, AER, 15, COGNITIO, 10, TENEBRAE, 3);
        putExplicit("sakura_guide", COGNITIO, 10, HERBA, 3, PRAECANTATIO, 2);

        /* ---- Reference aspects for vanilla / external ingredients used by Tsuki recipes ---- */
        putReference("minecraft:iron_ingot", METALLUM, 10, ORDO, 2);
        putReference("minecraft:gold_ingot", METALLUM, 10, DESIDERIUM, 3, ORDO, 2);
        putReference("minecraft:copper_block", METALLUM, 20, PERMUTATIO, 5);
        putReference("minecraft:exposed_copper", METALLUM, 20, PERMUTATIO, 5, PERDITIO, 2);
        putReference("minecraft:weathered_copper", METALLUM, 20, PERMUTATIO, 5, PERDITIO, 3);
        putReference("minecraft:oxidized_copper", METALLUM, 20, PERMUTATIO, 5, PERDITIO, 5);
        putReference("minecraft:raw_iron", METALLUM, 8, TERRA, 5);
        putReference("minecraft:netherite_ingot", METALLUM, 25, IGNIS, 5, PRAEMUNIO, 10);
        putReference("minecraft:diamond", VITREUS, 15, DESIDERIUM, 10);
        putReference("minecraft:lapis_lazuli", VITREUS, 8, COGNITIO, 5, DESIDERIUM, 3);
        putReference("minecraft:redstone", POTENTIA, 8, MACHINA, 5);
        putReference("minecraft:glowstone", LUX, 20, SENSUS, 10);
        putReference("minecraft:glowstone_dust", LUX, 10, SENSUS, 3);
        putReference("minecraft:brick", TERRA, 5, IGNIS, 1);
        putReference("minecraft:clay_ball", TERRA, 5, AQUA, 5);
        putReference("minecraft:cobblestone", TERRA, 5, PERDITIO, 1);
        putReference("minecraft:stone", TERRA, 5);
        putReference("minecraft:dirt", TERRA, 5);
        putReference("minecraft:glass", VITREUS, 5);
        putReference("minecraft:glass_bottle", VITREUS, 3, VACUOS, 5);
        putReference("minecraft:ice", GELUM, 10, AQUA, 2);
        putReference("minecraft:sugar", DESIDERIUM, 2, POTENTIA, 1);
        putReference("minecraft:paper", COGNITIO, 2, HERBA, 1);
        putReference("minecraft:book", COGNITIO, 8, HERBA, 2);
        putReference("minecraft:torch", LUX, 5, IGNIS, 1);
        putReference("minecraft:lantern", LUX, 8, METALLUM, 3);
        putReference("minecraft:jack_o_lantern", LUX, 10, HERBA, 8);
        putReference("minecraft:bone_meal", MORTUUS, 2, VICTUS, 2);
        putReference("minecraft:string", BESTIA, 5, FABRICO, 1);
        putReference("minecraft:leather", BESTIA, 5, PRAEMUNIO, 5);
        putReference("minecraft:rotten_flesh", HUMANUS, 3, VICTUS, 2, PERDITIO, 3);
        putReference("minecraft:cod", AQUA, 5, BESTIA, 5, VICTUS, 5);
        putReference("minecraft:salmon", AQUA, 5, BESTIA, 5, VICTUS, 5);
        putReference("minecraft:tropical_fish", AQUA, 5, BESTIA, 5, VICTUS, 5);
        putReference("minecraft:dried_kelp", HERBA, 3, AQUA, 1);
        putReference("minecraft:short_grass", HERBA, 3, AER, 1);
        putReference("minecraft:vine", HERBA, 5);
        putReference("minecraft:honeycomb", BESTIA, 5, DESIDERIUM, 2);
        putReference("minecraft:bucket", VACUOS, 5, METALLUM, 3);
        putReference("minecraft:red_dye", SENSUS, 2, IGNIS, 1);
        putReference("minecraft:white_wool", BESTIA, 10, FABRICO, 3, ORDO, 1);
        putReference("minecraft:red_wool", BESTIA, 10, FABRICO, 3, IGNIS, 1);
        putReference("minecraft:pink_wool", BESTIA, 10, FABRICO, 3, SENSUS, 1);
        putReference("minecraft:blue_wool", BESTIA, 10, FABRICO, 3, AQUA, 1);
        putReference("minecraft:carrot", HERBA, 5, VICTUS, 5, SENSUS, 5);
        putReference("minecraft:potato", HERBA, 5, VICTUS, 5, TERRA, 5);
        putReference("minecraft:beetroot", HERBA, 5, VICTUS, 5, DESIDERIUM, 1);
        putReference("minecraft:pumpkin", HERBA, 10);
        putReference("minecraft:cocoa_beans", HERBA, 5, DESIDERIUM, 2);
        putReference("minecraft:sugar_cane", HERBA, 5, AQUA, 3, AER, 2);
        putReference("minecraft:cactus", HERBA, 5, AQUA, 5, AVERSIO, 1);
        putReference("minecraft:kelp", HERBA, 3, AQUA, 2);
        putReference("minecraft:sweet_berries", HERBA, 5, VICTUS, 5, AVERSIO, 1);
        putReference("minecraft:wheat", HERBA, 5, VICTUS, 5);
        putReference("minecraft:wheat_seeds", HERBA, 5, VICTUS, 1);
        putReference("minecraft:bread", HERBA, 5, VICTUS, 5);
        putReference("minecraft:bowl", VACUOS, 5);
        putReference("minecraft:stick", HERBA, 1);
        putReference("minecraft:oak_fence", HERBA, 5, FABRICO, 1);
        putReference("minecraft:glass_pane", VITREUS, 5);
        putReference("minecraft:iron_axe", METALLUM, 8, INSTRUMENTUM, 4);
        putReference("minecraft:brown_mushroom", HERBA, 5, TENEBRAE, 2, TERRA, 2);
        putReference("minecraft:obsidian", TERRA, 10, TENEBRAE, 5);
        putReference("minecraft:iron_ore", TERRA, 10, METALLUM, 10);
        putReference("minecraft:gravel", TERRA, 5);
        putReference("minecraft:beef", BESTIA, 5, VICTUS, 5, TERRA, 3);
        putReference("minecraft:chicken", BESTIA, 5, VICTUS, 5, AER, 3);
        putReference("minecraft:mutton", BESTIA, 5, VICTUS, 5, TERRA, 3);
        putReference("minecraft:porkchop", BESTIA, 5, VICTUS, 5, TERRA, 3);
        putReference("minecraft:cooked_beef", BESTIA, 5, VICTUS, 5, IGNIS, 2);
        putReference("minecraft:egg", BESTIA, 5, VICTUS, 5);
        putReference("minecraft:milk_bucket", AQUA, 6, BESTIA, 4, VICTUS, 3);
        putReference("minecraft:water_bucket", AQUA, 10, VACUOS, 3, METALLUM, 4);
        putReference("minecraft:bamboo", HERBA, 5);
        putReference("minecraft:oak_log", HERBA, 20);
        putReference("minecraft:oak_planks", HERBA, 10, FABRICO, 2);
        putReference("minecraft:oak_leaves", HERBA, 5);
        putReference("minecraft:oak_sapling", HERBA, 10, VICTUS, 3);
        putReference("farmersdelight:canvas", BESTIA, 5, FABRICO, 3);
        putReference("farmersdelight:rice_panicle", HERBA, 5, VICTUS, 3);
        putReference("farmersdelight:tree_bark", HERBA, 8, TERRA, 2);

        /* ---- Tag hints: choose a canonical member for tags whose member order is misleading ---- */
        TAG_HINTS.put("c:lumber", "tsuki:lumber_sakura");
        TAG_HINTS.put("c:lumber/bamboo", "tsuki:lumber_bamboo");
        TAG_HINTS.put("c:lumber/maple", "tsuki:lumber_maple");
        TAG_HINTS.put("c:lumber/sakura", "tsuki:lumber_sakura");
        TAG_HINTS.put("c:lumber/ume", "tsuki:lumber_ume");
        TAG_HINTS.put("c:sugar", "minecraft:sugar");
        TAG_HINTS.put("c:sugar/sugar", "minecraft:sugar");
        TAG_HINTS.put("c:straw", "tsuki:straw");
        TAG_HINTS.put("c:water", "minecraft:water_bucket");
        TAG_HINTS.put("c:water/water", "minecraft:water_bucket");
        TAG_HINTS.put("c:milk", "minecraft:milk_bucket");
        TAG_HINTS.put("c:eggs", "minecraft:egg");
        TAG_HINTS.put("c:grain", "minecraft:wheat");
        TAG_HINTS.put("c:grain/wheat", "minecraft:wheat");
        TAG_HINTS.put("c:grain/rice", "tsuki:rice");
        TAG_HINTS.put("c:grain/buckwheat", "tsuki:buckwheat");
        TAG_HINTS.put("c:flour", "tsuki:flour");
        TAG_HINTS.put("c:flour/wheat", "tsuki:flour");
        TAG_HINTS.put("c:flour/buckwheat", "tsuki:flour_buckwheat");
        TAG_HINTS.put("c:flour/rice", "tsuki:flour_rice");
        TAG_HINTS.put("c:dough", "tsuki:dough");
        TAG_HINTS.put("c:dough/rice", "tsuki:dough_rice");
        TAG_HINTS.put("c:raw_fishes", "minecraft:cod");
        TAG_HINTS.put("c:cooked_fishes", "minecraft:cooked_cod");
        TAG_HINTS.put("c:fishes", "minecraft:cod");
        TAG_HINTS.put("c:slices/raw_fishes", "minecraft:cod");
        TAG_HINTS.put("c:shrimp", "tsuki:shrimp");
        TAG_HINTS.put("c:raw_beef", "minecraft:beef");
        TAG_HINTS.put("c:raw_chicken", "minecraft:chicken");
        TAG_HINTS.put("c:raw_mutton", "minecraft:mutton");
        TAG_HINTS.put("c:raw_pork", "minecraft:porkchop");
        TAG_HINTS.put("c:foods/raw_meat", "minecraft:beef");
        TAG_HINTS.put("c:foods/cooked_meat", "minecraft:cooked_beef");
        TAG_HINTS.put("c:bread", "minecraft:bread");
        TAG_HINTS.put("c:cheese", "tsuki:cheese");
        TAG_HINTS.put("c:tofu", "tsuki:tofu");
        TAG_HINTS.put("c:mushrooms", "minecraft:brown_mushroom");
        TAG_HINTS.put("c:mushrooms/brownmushroom", "minecraft:brown_mushroom");
        TAG_HINTS.put("c:vegetables", "minecraft:carrot");
        TAG_HINTS.put("c:fruits", "minecraft:apple");
        TAG_HINTS.put("c:fruits/apple", "minecraft:apple");
        TAG_HINTS.put("c:fruits/berries", "minecraft:sweet_berries");
        TAG_HINTS.put("c:salad_ingredients/cabbage", "tsuki:cabbage");
        TAG_HINTS.put("c:salt", "tsuki:salt");
        TAG_HINTS.put("c:soysauce", "tsuki:soysauce");
        TAG_HINTS.put("c:miso", "tsuki:miso");
        TAG_HINTS.put("c:natto", "tsuki:natto");
        TAG_HINTS.put("c:yeast", "tsuki:yeast");
        TAG_HINTS.put("c:kouji", "tsuki:kouji");
        TAG_HINTS.put("c:vinegar", "tsuki:vinegar");
        TAG_HINTS.put("c:dashi", "tsuki:dashi");
        TAG_HINTS.put("c:tomatosauce", "tsuki:tomato_sauce");
        TAG_HINTS.put("c:strings", "minecraft:string");
        TAG_HINTS.put("c:bones", "minecraft:bone");
        TAG_HINTS.put("c:rods/wooden", "minecraft:stick");
        TAG_HINTS.put("c:fences/wooden", "minecraft:oak_fence");
        TAG_HINTS.put("c:glass_blocks", "minecraft:glass");
        TAG_HINTS.put("c:glass_panes", "minecraft:glass_pane");
        TAG_HINTS.put("c:axes", "minecraft:iron_axe");
        TAG_HINTS.put("minecraft:axes", "minecraft:iron_axe");
        TAG_HINTS.put("c:tools/hammers", "tsuki:iron_hammer");
        TAG_HINTS.put("minecraft:logs", "minecraft:oak_log");
        TAG_HINTS.put("minecraft:leaves", "minecraft:oak_leaves");
        TAG_HINTS.put("minecraft:saplings", "minecraft:oak_sapling");
        TAG_HINTS.put("minecraft:wool", "minecraft:white_wool");
        TAG_HINTS.put("c:obsidians", "minecraft:obsidian");
        TAG_HINTS.put("c:ores/iron", "minecraft:iron_ore");
        TAG_HINTS.put("c:gravels", "minecraft:gravel");
        TAG_HINTS.put("c:stones", "minecraft:stone");
        TAG_HINTS.put("c:cobblestones", "minecraft:cobblestone");
        TAG_HINTS.put("c:bamboo", "minecraft:bamboo");
        TAG_HINTS.put("c:dyes", "minecraft:red_dye");
        TAG_HINTS.put("c:dyes/black", "minecraft:black_dye");
        TAG_HINTS.put("c:dyes/blue", "minecraft:blue_dye");
        TAG_HINTS.put("c:dyes/green", "minecraft:green_dye");
        TAG_HINTS.put("c:dyes/lime", "minecraft:lime_dye");
        TAG_HINTS.put("c:dyes/orange", "minecraft:orange_dye");
        TAG_HINTS.put("c:dyes/pink", "minecraft:pink_dye");
        TAG_HINTS.put("c:dyes/red", "minecraft:red_dye");
        TAG_HINTS.put("c:dyes/yellow", "minecraft:yellow_dye");
        TAG_HINTS.put("c:seeds/rice", "tsuki:rice_seeds");
        TAG_HINTS.put("c:seeds/rapeseed", "tsuki:rapeseeds");
        TAG_HINTS.put("c:crops/beetroot", "minecraft:beetroot");
        TAG_HINTS.put("c:crops/cactus", "minecraft:cactus");
        TAG_HINTS.put("c:crops/carrot", "minecraft:carrot");
        TAG_HINTS.put("c:crops/cocoa_bean", "minecraft:cocoa_beans");
        TAG_HINTS.put("c:crops/eggplant", "tsuki:eggplant");
        TAG_HINTS.put("c:crops/grape", "tsuki:grape");
        TAG_HINTS.put("c:crops/onion", "tsuki:onion");
        TAG_HINTS.put("c:crops/potato", "minecraft:potato");
        TAG_HINTS.put("c:crops/pumpkin", "minecraft:pumpkin");
        TAG_HINTS.put("c:crops/radish", "tsuki:radish");
        TAG_HINTS.put("c:crops/redbean", "tsuki:red_bean");
        TAG_HINTS.put("c:crops/soybean", "tsuki:soybean");
        TAG_HINTS.put("c:crops/sugar_cane", "minecraft:sugar_cane");
        TAG_HINTS.put("c:crops/taro", "tsuki:taro");
        TAG_HINTS.put("c:crops/tomato", "tsuki:tomato");
        TAG_HINTS.put("c:crops/vanilla", "tsuki:vanilla");
        TAG_HINTS.put("c:crops/rice", "tsuki:rice");
        TAG_HINTS.put("c:crops/buckwheat", "tsuki:buckwheat");
        TAG_HINTS.put("c:crops/pepper", "tsuki:peppercorn_green");
        TAG_HINTS.put("tsuki:rice/brown", "tsuki:brown_rice");
        TAG_HINTS.put("tsuki:soups", "tsuki:noodle_soup");
        TAG_HINTS.put("tsuki:tools/knives/fish", "tsuki:knife_fish");
        TAG_HINTS.put("tsuki:tools/knives/noodle", "tsuki:knife_noodle");
        TAG_HINTS.put("tsuki:kawara_block", "tsuki:kawara_block");
        TAG_HINTS.put("tsuki:fishcake", "tsuki:fishcake");
        TAG_HINTS.put("tsuki:black_tea_leaves", "tsuki:black_tea_leaves");
        TAG_HINTS.put("tsuki:green_tea_leaves", "tsuki:green_tea_leaves");
    }

    private TsukiAspectRules() {}

    /** Semantic baseline for one Tsuki item. */
    public static Map<String, Integer> forTsukiItem(Item item, String path) {
        String p = path.toLowerCase(Locale.ROOT);
        Map<String, Integer> pinned = PINNED.get(p);
        if (pinned != null) {
            return new TreeMap<>(pinned);
        }
        Map<String, Integer> a = new TreeMap<>();

        Map<String, Integer> explicit = EXPLICIT.get(p);
        if (explicit != null) {
            mergeMax(a, explicit);
        }

        if (p.contains("magatama")) {
            put(a, PRAECANTATIO, 12);
            put(a, POTENTIA, 6);
            put(a, LUX, 4);
            put(a, ORDO, 3);
            put(a, AURAM, 3);
            put(a, SPIRITUS, 2);
            colorAspects(p, a);
        }

        boolean cocktail = p.startsWith("glass_") && !p.equals("glass_cup");
        if (cocktail) {
            put(a, AQUA, 8);
            put(a, ALKIMIA, 5);
            put(a, VITREUS, 5);
            put(a, SENSUS, 3);
            put(a, HERBA, 3);
            put(a, VICTUS, 2);
        }
        if (p.equals("glass_cup") || p.equals("collins_glass")) {
            put(a, VITREUS, 8);
            put(a, VACUOS, 5);
        }
        if (p.equals("cup")) {
            put(a, VITREUS, 3);
            put(a, VACUOS, 4);
            put(a, FABRICO, 1);
        }
        if (p.equals("wine_bottle")) {
            put(a, VITREUS, 8);
            put(a, VACUOS, 4);
            put(a, FABRICO, 2);
        } else if (p.endsWith("_bottle")) {
            put(a, VITREUS, 5);
            put(a, VACUOS, 2);
        }
        if (p.endsWith("_bucket")) {
            put(a, METALLUM, 6);
            put(a, VACUOS, 5);
        }

        if (isAlcohol(p)) {
            put(a, AQUA, 8);
            put(a, ALKIMIA, 5);
            put(a, HERBA, 3);
            put(a, VICTUS, 3);
            put(a, DESIDERIUM, 2);
        }
        if (p.contains("tea")) {
            put(a, HERBA, 5);
            put(a, AQUA, 4);
            put(a, SENSUS, 2);
        }
        if (p.contains("juice")) {
            put(a, AQUA, 6);
            put(a, HERBA, 5);
            put(a, VICTUS, 4);
            put(a, DESIDERIUM, 1);
        }
        if (p.contains("soda") || p.contains("cola")) {
            put(a, AQUA, 6);
            put(a, AER, 3);
            put(a, PERMUTATIO, 2);
        }
        if (p.contains("milk")) {
            put(a, AQUA, 5);
            put(a, BESTIA, 4);
            put(a, VICTUS, 3);
        }
        if (p.contains("syrup")) {
            put(a, HERBA, 5);
            put(a, AQUA, 3);
            put(a, VICTUS, 3);
            put(a, DESIDERIUM, 2);
        }
        if (p.contains("water") && !p.contains("watermelon")) {
            put(a, AQUA, 8);
            if (p.contains("hot_spring")) {
                put(a, IGNIS, 2);
            }
        }

        if (containsAny(p, "rice", "bread", "dough", "flour", "noodle", "pasta", "cake", "dango",
                "mochi", "manju", "bun", "onigiri", "sushi", "ramen", "udon", "soba", "bento",
                "teishoku", "curry", "bowl", "soup", "stew", "oden", "nabe", "chawanmushi",
                "tamagoyaki", "tempura", "katsu", "croquette", "chikuwa", "kamaboko", "hanpen",
                "satsumaage", "fishcake", "surimi", "yakiniku", "omurice", "chikuzenni", "nikujaga",
                "imotaki", "noppei", "zosui", "sashimi", "natto", "tofu", "umeboshi", "pickled")) {
            put(a, HERBA, 5);
            put(a, VICTUS, 4);
        }
        if (p.startsWith("raw_") || p.endsWith("_raw")) {
            put(a, BESTIA, 5);
            put(a, VICTUS, 4);
        }
        if (containsAny(p, "cooked", "baked", "roast", "grilled", "fried", "yaki", "tempura",
                "katsu", "croquette")) {
            put(a, IGNIS, 3);
            put(a, FABRICO, 2);
        }
        if (containsAny(p, "cheese", "butter", "cream", "mayo")) {
            put(a, BESTIA, 4);
            put(a, AQUA, 2);
            put(a, VICTUS, 3);
        }
        if (containsAny(p, "fish", "shrimp", "crab", "clam", "squid", "tuna", "bonito")) {
            put(a, AQUA, 5);
            put(a, BESTIA, 4);
            put(a, VICTUS, 4);
        }
        if (containsAny(p, "beef", "pork", "chicken", "mutton", "meat")) {
            put(a, BESTIA, 5);
            put(a, VICTUS, 4);
        }
        if (p.contains("egg") && !p.contains("eggplant")) {
            put(a, BESTIA, 5);
            put(a, VICTUS, 4);
        }

        if (p.contains("stripped")) {
            put(a, HERBA, 18);
            put(a, TERRA, 2);
        } else if (p.endsWith("_log") || p.endsWith("_wood") || p.equals("log") || p.equals("wood")) {
            put(a, HERBA, 20);
            put(a, TERRA, 2);
        }
        if (p.contains("plank") || p.contains("lumber")) {
            put(a, HERBA, 5);
            put(a, FABRICO, 1);
        }
        if (p.contains("leaves")) {
            put(a, HERBA, 5);
            put(a, AER, 2);
        }
        if (p.contains("sapling")) {
            put(a, HERBA, 10);
            put(a, VICTUS, 3);
        }
        if (p.contains("seed")) {
            put(a, HERBA, 4);
            put(a, VICTUS, 2);
        }
        if (p.contains("bamboo")) {
            put(a, HERBA, 5);
        }
        if (p.contains("bamboo_block")) {
            put(a, HERBA, 10);
            put(a, FABRICO, 2);
        }
        if (p.contains("bamboo_shoot")) {
            put(a, HERBA, 5);
            put(a, VICTUS, 3);
        }
        if (p.contains("straw")) {
            put(a, HERBA, 5);
            put(a, FABRICO, 2);
        }
        if (p.contains("pepper") && !p.contains("splint") && !p.contains("seed")) {
            put(a, HERBA, 5);
            put(a, IGNIS, 2);
            put(a, SENSUS, 2);
        }
        if (p.contains("food_oil")) {
            put(a, HERBA, 5);
            put(a, VICTUS, 5);
            put(a, AQUA, 1);
        }
        if (p.contains("cauldron")) {
            put(a, METALLUM, 8);
            put(a, AQUA, 4);
            put(a, IGNIS, 2);
        }
        if (p.contains("flower") && !p.contains("seed")) {
            put(a, HERBA, 5);
            put(a, SENSUS, 5);
            put(a, AER, 2);
        }
        if (containsAny(p, "matsutake", "shimeji", "edodes", "mushroom")) {
            put(a, HERBA, 5);
            put(a, TENEBRAE, 2);
            put(a, TERRA, 2);
        }
        if (containsAny(p, "grape", "lemon", "lime", "orange", "blackcurrant")) {
            put(a, HERBA, 5);
            put(a, VICTUS, 4);
            put(a, AQUA, 2);
            put(a, DESIDERIUM, 1);
        }
        if (containsAny(p, "cabbage", "onion", "radish", "tomato", "eggplant", "taro", "edodes",
                "almond", "chestnut")) {
            put(a, HERBA, 5);
            put(a, VICTUS, 3);
        }

        if (containsAny(p, "stairs", "slab", "fence", "door", "trapdoor", "button", "pressure_plate")) {
            put(a, FABRICO, 2);
            put(a, ORDO, 1);
        }
        if (containsAny(p, "lantern", "light", "lamp", "illumination")) {
            put(a, LUX, 8);
            put(a, FABRICO, 2);
        }
        if (p.contains("torch")) {
            put(a, LUX, 5);
            put(a, IGNIS, 1);
        }
        if (p.contains("tatami")) {
            put(a, HERBA, 10);
            put(a, FABRICO, 4);
            put(a, ORDO, 2);
            if (p.contains("sunburnt")) {
                put(a, IGNIS, 2);
            }
            if (p.contains("waxed")) {
                put(a, VINCULUM, 1);
                put(a, AQUA, 1);
            }
        }
        if (p.contains("kawara")) {
            put(a, TERRA, 10);
            put(a, IGNIS, 4);
            put(a, ORDO, 3);
            put(a, FABRICO, 2);
        }
        if (p.contains("shoji")) {
            put(a, HERBA, 10);
            put(a, FABRICO, 4);
            put(a, LUX, 3);
            put(a, COGNITIO, 1);
        }

        if (containsAny(p, "ore")) {
            put(a, TERRA, 8);
            put(a, VITREUS, 8);
            put(a, DESIDERIUM, 5);
        } else if (p.contains("ingot")) {
            put(a, METALLUM, 15);
            put(a, ORDO, 2);
        } else if (containsAny(p, "diamond", "gem", "crystal", "jade")) {
            put(a, VITREUS, 15);
            put(a, DESIDERIUM, 10);
        } else if (containsAny(p, "dust", "powder")) {
            put(a, TERRA, 3);
            put(a, PERDITIO, 2);
        }
        if (containsAny(p, "charcoal", "coal")) {
            put(a, IGNIS, 5);
            put(a, POTENTIA, 5);
        }
        if (containsAny(p, "string", "silk", "thread", "fabric", "canvas", "wool")) {
            put(a, BESTIA, 5);
            put(a, FABRICO, 3);
        }
        if (p.contains("leather") || p.contains("hide")) {
            put(a, BESTIA, 5);
            put(a, PRAEMUNIO, 5);
        }
        if (p.contains("bone")) {
            put(a, MORTUUS, 5);
            put(a, VICTUS, 5);
        }
        if (p.contains("paper") || p.contains("book") || p.contains("scroll") || p.contains("guide")
                || p.equals("map") || p.endsWith("_map") || p.startsWith("map_")) {
            put(a, COGNITIO, 5);
            put(a, HERBA, 2);
        }
        if (p.contains("glass") && !cocktail) {
            put(a, VITREUS, 5);
        }
        if (p.contains("sprinkler")) {
            put(a, METALLUM, 10);
            put(a, MACHINA, 8);
            put(a, AQUA, 10);
            put(a, MOTUS, 3);
        }
        if (p.contains("tatara")) {
            put(a, TERRA, 10);
            put(a, IGNIS, 12);
            put(a, METALLUM, 8);
            put(a, MACHINA, 5);
            put(a, FABRICO, 5);
        }
        if (p.contains("spile")) {
            put(a, HERBA, 5);
            put(a, METALLUM, 3);
            put(a, INSTRUMENTUM, 2);
        }
        if (p.contains("coin")) {
            put(a, METALLUM, 10);
            put(a, DESIDERIUM, 5);
            put(a, FABRICO, 3);
        }

        if (p.contains("helmet") || p.contains("chestplate") || p.contains("leggings")
                || p.contains("boots")) {
            put(a, METALLUM, 8);
            put(a, PRAEMUNIO, 4);
            if (p.contains("samurai")) {
                put(a, METALLUM, 15);
                put(a, PRAEMUNIO, 8);
                put(a, ORDO, 3);
                put(a, INSTRUMENTUM, 3);
                colorAspects(p, a);
            } else if (p.contains("soldier")) {
                put(a, METALLUM, 10);
                put(a, PRAEMUNIO, 6);
                put(a, FABRICO, 2);
                colorAspects(p, a);
            }
        }
        if (containsAny(p, "kimono", "haori", "yukata")) {
            put(a, FABRICO, 10);
            put(a, BESTIA, 5);
            put(a, HERBA, 2);
            put(a, SENSUS, 2);
            colorAspects(p, a);
        }
        if (containsAny(p, "katana", "tachi", "kodachi", "shinai")) {
            put(a, METALLUM, 8);
            put(a, INSTRUMENTUM, 4);
            put(a, AVERSIO, 4);
            if (p.contains("sakura")) {
                put(a, VITREUS, 5);
                put(a, PRAECANTATIO, 3);
            }
        } else if (p.contains("knife")) {
            put(a, METALLUM, 5);
            put(a, INSTRUMENTUM, 5);
            put(a, FABRICO, 3);
        } else if (p.contains("hammer")) {
            put(a, METALLUM, 10);
            put(a, INSTRUMENTUM, 5);
            put(a, FABRICO, 3);
        } else if (p.contains("pickaxe") || p.contains("shovel") || p.contains("hoe")
                || p.contains("_axe")) {
            put(a, METALLUM, 8);
            put(a, INSTRUMENTUM, 4);
            if (p.contains("sakura")) {
                put(a, VITREUS, 5);
                put(a, PRAECANTATIO, 2);
            }
        } else if (p.equals("bow") || p.endsWith("_bow") || p.startsWith("bow_")
                || p.contains("arrow")) {
            put(a, AVERSIO, 5);
            put(a, INSTRUMENTUM, 3);
            put(a, HERBA, 3);
        }
        if (p.contains("sheath")) {
            put(a, BESTIA, 5);
            put(a, FABRICO, 5);
            put(a, PRAEMUNIO, 3);
        }
        if (p.contains("spawn_egg")) {
            put(a, BESTIA, 5);
            put(a, VICTUS, 3);
            put(a, PRAECANTATIO, 2);
        }

        if (item instanceof IFoodLike foodLike) {
            FoodInfo info = foodLike.getFoodInfo();
            if (info != null) {
                put(a, HERBA, 3);
                put(a, VICTUS, 4);
                float[] nutrients = info.getNutrients();
                if (nutrients.length > 0 && nutrients[0] > 0) {
                    put(a, HERBA, 5);
                }
                if (nutrients.length > 1 && nutrients[1] > 0) {
                    put(a, AQUA, 2);
                }
                if (nutrients.length > 2 && nutrients[2] > 0) {
                    put(a, HERBA, 4);
                }
                if (nutrients.length > 3 && nutrients[3] > 0) {
                    put(a, BESTIA, 5);
                }
                if (nutrients.length > 4 && nutrients[4] > 0) {
                    put(a, BESTIA, 3);
                }
            }
        }

        if (a.isEmpty()) {
            if (item instanceof BlockItem) {
                put(a, TERRA, 3);
                put(a, ORDO, 1);
            } else {
                put(a, FABRICO, 2);
                put(a, SENSUS, 1);
            }
        }
        return a;
    }

    /** Aspects for an item from another mod (or a vanilla ingredient). */
    public static Map<String, Integer> forExternalItem(ResourceLocation id) {
        Map<String, Integer> direct = REFERENCE.get(id.toString());
        if (direct != null) {
            return new TreeMap<>(direct);
        }
        return genericPathAspects(id.getPath().toLowerCase(Locale.ROOT));
    }

    /** Fallback when a tag cannot be resolved to a concrete item. */
    public static Map<String, Integer> forTag(String tagId) {
        String path = tagId;
        int colon = path.indexOf(':');
        if (colon >= 0) {
            path = path.substring(colon + 1);
        }
        path = path.toLowerCase(Locale.ROOT);
        Map<String, Integer> a = genericPathAspects(path);
        if (a.isEmpty() && path.contains("food")) {
            put(a, HERBA, 3);
            put(a, VICTUS, 3);
        }
        return a;
    }

    /** Aspects of a fluid, used as a pseudo-ingredient. */
    public static Map<String, Integer> forFluid(ResourceLocation id) {
        String path = id.getPath().toLowerCase(Locale.ROOT);
        Map<String, Integer> a = new TreeMap<>();
        if (path.equals("water") || path.endsWith("_water") || path.contains("water")) {
            put(a, AQUA, 8);
        } else if (path.equals("milk")) {
            put(a, AQUA, 5);
            put(a, BESTIA, 3);
        } else if (path.equals("lava")) {
            put(a, IGNIS, 10);
            put(a, TERRA, 5);
        } else if (id.getNamespace().equals("tsuki")) {
            put(a, AQUA, 5);
            put(a, ALKIMIA, 2);
            put(a, HERBA, 2);
            put(a, VICTUS, 2);
        }
        return a;
    }

    /** Canonical item id for a tag when member order is misleading, or {@code null}. */
    public static String tagHint(String tagId) {
        return TAG_HINTS.get(tagId);
    }

    /** Common path-based rules shared by external items and unresolved tags. */
    private static Map<String, Integer> genericPathAspects(String path) {
        String p = path.toLowerCase(Locale.ROOT);
        Map<String, Integer> a = new TreeMap<>();
        if (p.endsWith("_ingot")) {
            put(a, METALLUM, 12);
            put(a, ORDO, 2);
        } else if (p.endsWith("_nugget")) {
            put(a, METALLUM, 3);
        } else if (p.endsWith("_ore")) {
            put(a, TERRA, 5);
            put(a, METALLUM, 8);
        } else if (p.contains("plank") || p.startsWith("lumber") || p.endsWith("/lumber")
                || p.equals("lumber")) {
            put(a, HERBA, 5);
            put(a, FABRICO, 1);
        } else if (p.endsWith("_log") || p.endsWith("_wood") || p.endsWith("logs")
                || p.endsWith("wood")) {
            put(a, HERBA, 20);
        } else if (p.endsWith("leaves") || p.contains("leaves")) {
            put(a, HERBA, 5);
            put(a, AER, 1);
        } else if (p.contains("sapling")) {
            put(a, HERBA, 10);
            put(a, VICTUS, 3);
        } else if (p.contains("seed")) {
            put(a, HERBA, 4);
            put(a, VICTUS, 2);
        } else if (p.contains("bread")) {
            put(a, HERBA, 5);
            put(a, VICTUS, 5);
        } else if (p.contains("dough") || p.contains("flour")) {
            put(a, HERBA, 5);
            put(a, VICTUS, 3);
        } else if (p.contains("raw_fish") || p.equals("fish") || p.endsWith("_fish")
                || p.equals("cod") || p.equals("salmon") || p.equals("tropical_fish")) {
            put(a, AQUA, 5);
            put(a, BESTIA, 5);
            put(a, VICTUS, 5);
        } else if (p.contains("raw_") && (p.contains("beef") || p.contains("chicken")
                || p.contains("mutton") || p.contains("pork"))) {
            put(a, BESTIA, 5);
            put(a, VICTUS, 5);
            put(a, TERRA, 3);
        } else if (p.contains("cooked_")) {
            put(a, IGNIS, 3);
            put(a, BESTIA, 4);
            put(a, VICTUS, 4);
        } else if (p.contains("cheese") || p.contains("milk")) {
            put(a, BESTIA, 4);
            put(a, AQUA, 3);
            put(a, VICTUS, 3);
        } else if (p.contains("mushroom")) {
            put(a, HERBA, 5);
            put(a, TENEBRAE, 2);
            put(a, TERRA, 2);
        } else if (p.contains("carrot") || p.contains("potato") || p.contains("beetroot")
                || p.contains("onion") || p.contains("tomato") || p.contains("cabbage")
                || p.contains("radish") || p.contains("pumpkin") || p.contains("cocoa")
                || p.contains("kelp") || p.contains("cane") || p.contains("vegetable")
                || p.contains("crop") || p.contains("fruit") || p.contains("berry")) {
            put(a, HERBA, 5);
            put(a, VICTUS, 3);
        } else if (p.contains("slime")) {
            put(a, AQUA, 5);
            put(a, VICTUS, 5);
            put(a, ALKIMIA, 1);
        } else if (p.contains("gunpowder")) {
            put(a, IGNIS, 10);
            put(a, PERDITIO, 10);
            put(a, ALKIMIA, 5);
        } else if (p.contains("bone")) {
            put(a, MORTUUS, 5);
            put(a, VICTUS, 5);
        } else if (p.contains("wool") || p.contains("string") || p.contains("silk")) {
            put(a, BESTIA, 5);
            put(a, FABRICO, 3);
        } else if (p.contains("leather") || p.contains("hide")) {
            put(a, BESTIA, 5);
            put(a, PRAEMUNIO, 5);
        } else if (p.contains("glass")) {
            put(a, VITREUS, 5);
        } else if (p.contains("stone") || p.contains("cobblestone") || p.contains("gravel")
                || p.contains("sand") || p.contains("clay") || p.contains("dirt")
                || p.contains("brick") || p.contains("terracotta")) {
            put(a, TERRA, 5);
            if (p.contains("gravel") || p.contains("sand") || p.contains("clay")) {
                put(a, PERDITIO, 1);
            }
        } else if (p.contains("obsidian")) {
            put(a, TERRA, 10);
            put(a, TENEBRAE, 5);
        } else if (p.contains("coal") || p.contains("charcoal")) {
            put(a, IGNIS, 5);
            put(a, POTENTIA, 5);
        } else if (p.contains("dye")) {
            put(a, SENSUS, 2);
        } else if (p.contains("axis") || p.contains("axe")) {
            put(a, METALLUM, 5);
            put(a, INSTRUMENTUM, 3);
        } else if (p.contains("stick") || p.contains("rod")) {
            put(a, HERBA, 2);
        }
        return a;
    }

    private static void colorAspects(String p, Map<String, Integer> a) {
        if (p.contains("black")) {
            put(a, TENEBRAE, 2);
        } else if (p.contains("white") || p.contains("gray") || p.contains("silver")) {
            put(a, ORDO, 2);
        } else if (p.contains("red") || p.contains("crimson")) {
            put(a, IGNIS, 2);
        } else if (p.contains("orange") || p.contains("yellow") || p.contains("gold")) {
            put(a, LUX, 2);
        } else if (p.contains("green") || p.contains("lime")) {
            put(a, HERBA, 2);
        } else if (p.contains("blue") || p.contains("cyan")) {
            put(a, AQUA, 2);
        } else if (p.contains("purple") || p.contains("magenta") || p.contains("pink")) {
            put(a, SENSUS, 2);
        } else if (p.contains("brown")) {
            put(a, TERRA, 2);
        }
    }

    private static boolean isAlcohol(String p) {
        if (p.equals("wine_bottle") || p.endsWith("_kasu")) {
            return false;
        }
        return p.contains("beer") || p.contains("sake") || p.contains("shouchu")
                || p.contains("doburoku") || p.contains("brandy") || p.startsWith("gin_")
                || p.contains("rum") || p.contains("vodka") || p.contains("whiskey")
                || p.contains("tequila") || p.contains("liqueur") || p.contains("champagne")
                || p.contains("wine") || p.contains("cider");
    }

    private static boolean containsAny(String value, String... needles) {
        for (String needle : needles) {
            if (value.contains(needle)) {
                return true;
            }
        }
        return false;
    }

    /** Fixed aspects for an item path, or {@code null} when the item is not pinned. */
    public static Map<String, Integer> pinnedAspects(String path) {
        Map<String, Integer> pinned = PINNED.get(path.toLowerCase(Locale.ROOT));
        return pinned == null ? null : new TreeMap<>(pinned);
    }

    private static void putPinned(String path, Object... pairs) {
        PINNED.put(path, mapOf(pairs));
    }

    private static void putExplicit(String path, Object... pairs) {
        EXPLICIT.put(path, mapOf(pairs));
    }

    private static void putReference(String id, Object... pairs) {
        REFERENCE.put(id, mapOf(pairs));
    }

    private static Map<String, Integer> mapOf(Object... pairs) {
        if (pairs.length % 2 != 0) {
            throw new IllegalArgumentException("aspect pairs must be even");
        }
        Map<String, Integer> map = new TreeMap<>();
        for (int i = 0; i < pairs.length; i += 2) {
            map.put((String) pairs[i], (Integer) pairs[i + 1]);
        }
        return map;
    }

    public static void put(Map<String, Integer> aspects, String aspect, int amount) {
        if (amount <= 0) {
            return;
        }
        aspects.merge(aspect, amount, Math::max);
    }

    public static void mergeMax(Map<String, Integer> target, Map<String, Integer> source) {
        source.forEach((aspect, amount) -> put(target, aspect, amount));
    }
}
