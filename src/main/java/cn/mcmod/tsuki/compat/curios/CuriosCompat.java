package cn.mcmod.tsuki.compat.curios;

import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;

public final class CuriosCompat {
    private CuriosCompat() {
    }

    /** Lazily resolved once; Curios cannot be loaded later than the first gameplay call. */
    private static final class Loaded {
        private static final boolean CURIOS = ModList.get().isLoaded("curios");
    }

    private static boolean isLoaded() {
        return Loaded.CURIOS;
    }

    public static boolean isEquipped(Player player, Item item) {
        if (!isLoaded()) {
            return false;
        }
        return CuriosCompatImpl.isEquipped(player, item);
    }

    public static ItemStack findFirstEquippedStack(Player player, Item item) {
        if (!isLoaded()) {
            return ItemStack.EMPTY;
        }
        return CuriosCompatImpl.findFirstEquippedStack(player, item);
    }

    public static Map<Item, ItemStack> findEquippedStacks(Player player, Predicate<ItemStack> predicate) {
        if (!isLoaded()) {
            return Map.of();
        }
        return CuriosCompatImpl.findEquippedStacks(player, predicate);
    }

    public record RemovedCurioStack(String slotId, int slotIndex, ItemStack stack) {
    }

    public static List<ItemStack> removeStacks(Player player, Predicate<ItemStack> predicate) {
        if (!isLoaded()) {
            return List.of();
        }
        return CuriosCompatImpl.removeStacks(player, predicate);
    }

    public static List<RemovedCurioStack> removeStacksWithSlots(Player player, Predicate<ItemStack> predicate) {
        if (!isLoaded()) {
            return List.of();
        }
        return CuriosCompatImpl.removeStacksWithSlots(player, predicate);
    }

    public static boolean tryRestoreStack(Player player, String slotId, int slotIndex, ItemStack stack) {
        if (!isLoaded()) {
            return false;
        }
        return CuriosCompatImpl.tryRestoreStack(player, slotId, slotIndex, stack);
    }
}
