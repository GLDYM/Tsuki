package cn.mcmod.tsuki.item.magatama;

import cn.mcmod.tsuki.compat.curios.CuriosCompat;
import cn.mcmod.tsuki.init.item.ArmorToolRegistry;
import cn.mcmod.tsuki.tag.TsukiItemTags;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Per-player cache of equipped magatama stacks.
 * <p>
 * The hotbar, off-hand and Curios inventory are scanned once per player tick; later calls in the
 * same tick reuse the result. The scan lives here instead of {@link Item#inventoryTick} on purpose:
 * {@code Player#aiStep} calls {@code Inventory#tick()} only after its own head, so an item-driven
 * marker would be too late for hooks such as the Yata no Kagami {@code aiStep} patch.
 */
public final class MagatamaEquipmentCache {
    private static final int HOTBAR_SIZE = 9;
    private static final Map<Player, State> STATES = new WeakHashMap<>();

    private MagatamaEquipmentCache() {
    }

    public static boolean isActive(Player player, Item item) {
        return !getActiveStack(player, item).isEmpty();
    }

    public static ItemStack getActiveStack(Player player, Item item) {
        if (player == null) {
            return ItemStack.EMPTY;
        }
        State state = stateForTick(player);
        ItemStack stack = state.inventory.get(item);
        if (stack != null && !stack.isEmpty()) {
            return stack;
        }
        return state.curios.getOrDefault(item, ItemStack.EMPTY);
    }

    private static State stateForTick(Player player) {
        int tick = player.tickCount;
        synchronized (STATES) {
            State state = STATES.get(player);
            if (state != null && state.tick == tick) {
                return state;
            }
        }

        State refreshed = new State(tick);
        for (int slot = 0; slot < HOTBAR_SIZE; slot++) {
            addTracked(refreshed.inventory, player.getInventory().getItem(slot));
        }
        addTracked(refreshed.inventory, player.getOffhandItem());
        CuriosCompat.findEquippedStacks(player, MagatamaEquipmentCache::isTracked)
                .forEach(refreshed.curios::putIfAbsent);
        synchronized (STATES) {
            STATES.put(player, refreshed);
        }
        return refreshed;
    }

    private static void addTracked(Map<Item, ItemStack> target, ItemStack stack) {
        if (isTracked(stack)) {
            target.putIfAbsent(stack.getItem(), stack);
        }
    }

    private static boolean isTracked(ItemStack stack) {
        return !stack.isEmpty()
                && (stack.is(TsukiItemTags.MAGATAMAS) || stack.is(ArmorToolRegistry.YATA_NO_KAGAMI.get()));
    }

    private static final class State {
        private final int tick;
        private final Map<Item, ItemStack> inventory = new LinkedHashMap<>();
        private final Map<Item, ItemStack> curios = new LinkedHashMap<>();

        private State(int tick) {
            this.tick = tick;
        }
    }
}
