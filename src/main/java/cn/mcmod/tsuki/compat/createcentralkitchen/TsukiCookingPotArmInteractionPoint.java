package cn.mcmod.tsuki.compat.createcentralkitchen;

import com.simibubi.create.content.kinetics.mechanicalArm.ArmBlockEntity;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmInteractionPoint;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmInteractionPointType;

import cn.mcmod.tsuki.block.entity.CookingPotBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.Nullable;

/**
 * Lets Create mechanical arms insert ingredients into and extract finished
 * meals from the Tsuki cooking pot, using Central Kitchen's arm point registry.
 */
public final class TsukiCookingPotArmInteractionPoint extends ArmInteractionPoint {
    public TsukiCookingPotArmInteractionPoint(ArmInteractionPointType type, Level level, BlockPos pos,
            BlockState state) {
        super(type, level, pos, state);
    }

    @Override
    public ItemStack insert(ArmBlockEntity armBlockEntity, ItemStack stack, boolean simulate) {
        if (level.getBlockEntity(pos) instanceof CookingPotBlockEntity pot) {
            IItemHandler inputs = pot.getItemHandler(Direction.UP);
            ItemStack remainder = stack;
            for (int i = 0; i < inputs.getSlots() && !remainder.isEmpty(); i++) {
                remainder = inputs.insertItem(i, remainder, simulate);
            }
            return remainder;
        }
        return stack;
    }

    @Override
    public ItemStack extract(ArmBlockEntity armBlockEntity, int slot, int amount, boolean simulate) {
        if (level.getBlockEntity(pos) instanceof CookingPotBlockEntity pot) {
            return pot.getInventory().extractItem(CookingPotBlockEntity.SLOT_OUTPUT, amount, simulate);
        }
        return ItemStack.EMPTY;
    }

    @Override
    public int getSlotCount(ArmBlockEntity armBlockEntity) {
        return 1;
    }

    public static class Type extends ArmInteractionPointType {
        @Override
        public boolean canCreatePoint(Level level, BlockPos pos, BlockState state) {
            return level.getBlockEntity(pos) instanceof CookingPotBlockEntity;
        }

        @Nullable
        @Override
        public ArmInteractionPoint createPoint(Level level, BlockPos pos, BlockState state) {
            return new TsukiCookingPotArmInteractionPoint(this, level, pos, state);
        }
    }
}
