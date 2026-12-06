package dev.ae2souls.ae2;

import org.jetbrains.annotations.Nullable;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

import appeng.api.behaviors.ContainerItemStrategy;
import appeng.api.config.Actionable;
import appeng.api.stacks.GenericStack;
import appeng.api.storage.StorageCells;
import appeng.me.helpers.BaseActionSource;

import dev.ae2souls.item.SoulStorageCell;

/**
 * Allows {@link SoulStorageCell}s to interact with AE2 filter slots (right-click to set Soul filter)
 * and ME Terminal container filling/emptying without creating or duplicating souls.
 */
public class SoulContainerItemStrategy implements ContainerItemStrategy<SoulKey, ItemStack> {
    @Override
    @Nullable
    public GenericStack getContainedStack(ItemStack stack) {
        if (stack.isEmpty() || !(stack.getItem() instanceof SoulStorageCell) || stack.getCount() != 1) {
            return null;
        }

        var cellInv = StorageCells.getCellInventory(stack, null);
        if (cellInv == null) {
            return null;
        }

        long amount = cellInv.getAvailableStacks().get(SoulKey.INSTANCE);
        return amount > 0 ? new GenericStack(SoulKey.INSTANCE, amount) : null;
    }

    @Override
    @Nullable
    public ItemStack findCarriedContext(Player player, AbstractContainerMenu menu) {
        var carried = menu.getCarried();
        if (!carried.isEmpty() && carried.getItem() instanceof SoulStorageCell && carried.getCount() == 1) {
            return carried;
        }
        return null;
    }

    @Override
    @Nullable
    public ItemStack findPlayerSlotContext(Player player, int slot) {
        var stack = player.getInventory().getItem(slot);
        if (!stack.isEmpty() && stack.getItem() instanceof SoulStorageCell && stack.getCount() == 1) {
            return stack;
        }
        return null;
    }

    @Override
    public long extract(ItemStack context, SoulKey what, long amount, Actionable mode) {
        if (amount <= 0 || !(context.getItem() instanceof SoulStorageCell)) {
            return 0;
        }

        var cellInv = StorageCells.getCellInventory(context, null);
        if (cellInv == null) {
            return 0;
        }

        return cellInv.extract(what, amount, mode, new BaseActionSource());
    }

    @Override
    public long insert(ItemStack context, SoulKey what, long amount, Actionable mode) {
        if (amount <= 0 || !(context.getItem() instanceof SoulStorageCell)) {
            return 0;
        }

        var cellInv = StorageCells.getCellInventory(context, null);
        if (cellInv == null) {
            return 0;
        }

        return cellInv.insert(what, amount, mode, new BaseActionSource());
    }

    @Override
    public void playFillSound(Player player, SoulKey what) {
        player.playNotifySound(SoundEvents.BUCKET_FILL, SoundSource.PLAYERS, 1.0F, 1.0F);
    }

    @Override
    public void playEmptySound(Player player, SoulKey what) {
        player.playNotifySound(SoundEvents.BUCKET_EMPTY, SoundSource.PLAYERS, 1.0F, 1.0F);
    }

    @Override
    @Nullable
    public GenericStack getExtractableContent(ItemStack context) {
        return getContainedStack(context);
    }
}
