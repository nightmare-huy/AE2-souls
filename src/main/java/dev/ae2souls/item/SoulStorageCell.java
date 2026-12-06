package dev.ae2souls.item;

import net.minecraft.world.item.ItemStack;

import appeng.api.stacks.AEKey;
import appeng.api.upgrades.IUpgradeInventory;
import appeng.api.upgrades.UpgradeInventories;
import appeng.items.storage.BasicStorageCell;
import appeng.items.storage.StorageTier;

import dev.ae2souls.SoulConstants;
import dev.ae2souls.ae2.SoulKey;
import dev.ae2souls.ae2.SoulKeyType;

public class SoulStorageCell extends BasicStorageCell {
    public SoulStorageCell(Properties properties, StorageTier tier) {
        super(
                properties,
                tier.idleDrain(),
                tier.bytes() / 1024,
                tier.bytes() / 128,
                SoulConstants.SOUL_STORAGE_CELL_TYPES,
                SoulKeyType.INSTANCE);
    }

    @Override
    public IUpgradeInventory getUpgrades(ItemStack is) {
        // Only Inverter Card and Overflow Destruction (Void) Card apply to single-type Soul storage.
        return UpgradeInventories.forItem(is, 2);
    }

    @Override
    public boolean isBlackListed(ItemStack cellItem, AEKey requestedAddition) {
        return !(requestedAddition instanceof SoulKey);
    }
}
