package cn.mcmod.tsuki.compat.everycomp;

import static net.mehvahdjukaar.moonlight.api.set.wood.VanillaWoodChildKeys.BUTTON;
import static net.mehvahdjukaar.moonlight.api.set.wood.VanillaWoodChildKeys.FENCE;
import static net.mehvahdjukaar.moonlight.api.set.wood.VanillaWoodChildKeys.FENCE_GATE;
import static net.mehvahdjukaar.moonlight.api.set.wood.VanillaWoodChildKeys.LEAVES;
import static net.mehvahdjukaar.moonlight.api.set.wood.VanillaWoodChildKeys.PRESSURE_PLATE;
import static net.mehvahdjukaar.moonlight.api.set.wood.VanillaWoodChildKeys.SAPLING;
import static net.mehvahdjukaar.moonlight.api.set.wood.VanillaWoodChildKeys.SLAB;
import static net.mehvahdjukaar.moonlight.api.set.wood.VanillaWoodChildKeys.STAIRS;
import static net.mehvahdjukaar.moonlight.api.set.wood.VanillaWoodChildKeys.STRIPPED_LOG;
import static net.mehvahdjukaar.moonlight.api.set.wood.VanillaWoodChildKeys.STRIPPED_WOOD;
import static net.mehvahdjukaar.moonlight.api.set.wood.VanillaWoodChildKeys.WOOD;

import net.mehvahdjukaar.every_compat.api.ECPlugin;
import net.mehvahdjukaar.every_compat.api.EveryCompatPlugin;
import net.mehvahdjukaar.every_compat.api.PluginEvent;
import net.mehvahdjukaar.moonlight.api.set.leaves.LeavesTypeRegistry;
import net.mehvahdjukaar.moonlight.api.set.wood.WoodTypeRegistry;
import net.minecraft.resources.ResourceLocation;

/**
 * Teaches Every Compat (Wood Good) about Tsuki's unconventional wood IDs:
 * planks are {@code plank_<wood>} and stairs/slabs/fences are prefixed with
 * their block kind instead of suffixed with the wood name.
 */
@ECPlugin
public final class TsukiEveryCompatPlugin implements EveryCompatPlugin {
    private static final String MOD_ID = "tsuki";

    @Override
    public String getModId() {
        return MOD_ID;
    }

    @Override
    public void register(PluginEvent registrar) {
        registerWood("sakura", "plank_sakura", "sakura_log", "stripped_sakura_log",
                "sakura_wood", "stripped_sakura_wood", "sakuraleaves", "sakura_sapling",
                "stairs_plank_sakura", "slab_plank_sakura", "fence_plank_sakura",
                "fence_gate_plank_sakura", "pressure_plate_plank_sakura", "button_plank_sakura");
        registerWood("maple", "plank_maple", "maple_log", "stripped_maple_log",
                "maple_wood", "stripped_maple_wood", "mapleleaves_red", "maple_sapling_red",
                "stairs_plank_maple", "slab_plank_maple", "fence_plank_maple",
                "fence_gate_plank_maple", "pressure_plate_plank_maple", "button_plank_maple");
        registerWood("ume", "plank_ume", "ume_log", "stripped_ume_log",
                "ume_wood", "stripped_ume_wood", "umeleaves", "ume_sapling",
                "stairs_plank_ume", "slab_plank_ume", "fence_plank_ume",
                "fence_gate_plank_ume", "pressure_plate_plank_ume", "button_plank_ume");

        registerLeaves("sakura", "sakuraleaves", "sakura_sapling", "sakura");
        registerLeaves("maple_red", "mapleleaves_red", "maple_sapling_red", "maple");
        registerLeaves("maple_green", "mapleleaves_green", "maple_sapling_green", "maple");
        registerLeaves("maple_yellow", "mapleleaves_yellow", "maple_sapling_yellow", "maple");
        registerLeaves("maple_orange", "mapleleaves_orange", "maple_sapling_orange", "maple");
        registerLeaves("ume", "umeleaves", "ume_sapling", "ume");

        registerBamboo();
    }

    /**
     * Tsuki has a full bamboo plank family but no "log" named like the other woods.
     * Registering {@code tsuki:bamboo} with {@code bamboo_block} as its log lets Every
     * Compat modules use the bamboo planks/fence/stairs family as well.
     */
    private static void registerBamboo() {
        var finder = WoodTypeRegistry.INSTANCE.addSimpleFinder(MOD_ID, "bamboo")
                .planks(id("plank_bamboo"))
                .log(id("bamboo_block"))
                .bambooLike(true)
                .childBlock(STAIRS, id("stairs_plank_bamboo"))
                .childBlock(SLAB, id("slab_plank_bamboo"))
                .childBlock(FENCE, id("fence_plank_bamboo"))
                .childBlock(FENCE_GATE, id("fence_gate_plank_bamboo"))
                .childBlock(PRESSURE_PLATE, id("pressure_plate_plank_bamboo"))
                .childBlock(BUTTON, id("button_plank_bamboo"));
        finder.build();
    }

    private static void registerWood(String wood, String planks, String log, String strippedLog,
            String woodBlock, String strippedWood, String leaves, String sapling,
            String stairs, String slab, String fence, String fenceGate, String pressurePlate,
            String button) {
        var finder = WoodTypeRegistry.INSTANCE.addSimpleFinder(MOD_ID, wood)
                .planks(id(planks))
                .log(id(log))
                .childBlock(STRIPPED_LOG, id(strippedLog))
                .childBlock(WOOD, id(woodBlock))
                .childBlock(STRIPPED_WOOD, id(strippedWood))
                .childBlock(LEAVES, id(leaves))
                .childItem(SAPLING, id(sapling))
                .childBlock(STAIRS, id(stairs))
                .childBlock(SLAB, id(slab))
                .childBlock(FENCE, id(fence))
                .childBlock(FENCE_GATE, id(fenceGate))
                .childBlock(PRESSURE_PLATE, id(pressurePlate))
                .childBlock(BUTTON, id(button));
        finder.build();
    }

    private static void registerLeaves(String leavesType, String leavesBlock, String sapling, String woodType) {
        var finder = LeavesTypeRegistry.INSTANCE.addSimpleFinder(MOD_ID, leavesType)
                .leaves(id(leavesBlock))
                .equivalentWood(MOD_ID + ":" + woodType);
        finder.childItem(SAPLING, id(sapling));
        finder.build();
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
