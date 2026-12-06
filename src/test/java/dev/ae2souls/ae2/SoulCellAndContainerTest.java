package dev.ae2souls.ae2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluids;

import appeng.api.config.Actionable;
import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.GenericStack;
import appeng.api.storage.StorageCells;
import appeng.api.storage.cells.CellState;
import appeng.core.definitions.AEItems;
import appeng.me.helpers.BaseActionSource;

import dev.ae2souls.SoulConstants;
import dev.ae2souls.item.SoulStorageCell;
import dev.ae2souls.registry.AE2SoulsItems;

class SoulCellAndContainerTest {
    private static final BaseActionSource SOURCE = new BaseActionSource();

    @Test
    void cellTiersCalculateCapacityAndRejectNonSoulKeys() {
        for (var cellHolder : AE2SoulsItems.cells()) {
            SoulStorageCell cellItem = cellHolder.get();
            var stack = new ItemStack(cellItem);
            var cellInv = StorageCells.getCellInventory(stack, null);
            assertNotNull(cellInv);
            assertEquals(CellState.EMPTY, cellInv.getStatus());
            assertEquals(1, cellItem.getTotalTypes(stack));

            // Non-soul keys are blacklisted.
            assertEquals(0, cellInv.insert(AEItemKey.of(Items.DIAMOND), 10, Actionable.MODULATE, SOURCE));
            assertEquals(0, cellInv.insert(AEFluidKey.of(Fluids.WATER), 1000, Actionable.MODULATE, SOURCE));

            long expectedMaxSouls = (long) (cellItem.getBytes(stack) - cellItem.getBytesPerType(stack))
                    * SoulConstants.DEFAULT_SOULS_PER_BYTE;

            assertEquals(expectedMaxSouls,
                    cellInv.insert(SoulKey.INSTANCE, expectedMaxSouls + 500L, Actionable.SIMULATE, SOURCE));
            assertEquals(CellState.EMPTY, cellInv.getStatus());

            assertEquals(expectedMaxSouls,
                    cellInv.insert(SoulKey.INSTANCE, expectedMaxSouls + 500L, Actionable.MODULATE, SOURCE));
            assertEquals(CellState.FULL, cellInv.getStatus());
            assertEquals(expectedMaxSouls, cellInv.getAvailableStacks().get(SoulKey.INSTANCE));

            assertEquals(100L, cellInv.extract(SoulKey.INSTANCE, 100L, Actionable.MODULATE, SOURCE));
            assertEquals(CellState.TYPES_FULL, cellInv.getStatus());
            assertEquals(expectedMaxSouls - 100L, cellInv.getAvailableStacks().get(SoulKey.INSTANCE));

            assertEquals(expectedMaxSouls - 100L,
                    cellInv.extract(SoulKey.INSTANCE, expectedMaxSouls, Actionable.MODULATE, SOURCE));
            assertEquals(CellState.EMPTY, cellInv.getStatus());
        }
    }

    @Test
    void voidCardDiscardsExcessSoulsWhenCellIsFull() {
        var cellItem = AE2SoulsItems.SOUL_STORAGE_CELL_1K.get();
        var stack = new ItemStack(cellItem);
        cellItem.getUpgrades(stack).addItems(AEItems.VOID_CARD.stack());

        var cellInv = StorageCells.getCellInventory(stack, null);
        assertNotNull(cellInv);

        long expectedMax = (long) (cellItem.getBytes(stack) - cellItem.getBytesPerType(stack))
                * SoulConstants.DEFAULT_SOULS_PER_BYTE;
        assertEquals(expectedMax + 250L,
                cellInv.insert(SoulKey.INSTANCE, expectedMax + 250L, Actionable.MODULATE, SOURCE));
        assertEquals(expectedMax, cellInv.getAvailableStacks().get(SoulKey.INSTANCE));
    }

    @Test
    void containerStrategyReadsInsertsAndExtractsWithoutDuplicating() {
        var strategy = new SoulContainerItemStrategy();
        var cellStack = new ItemStack(AE2SoulsItems.SOUL_STORAGE_CELL_1K.get());

        assertNull(strategy.getContainedStack(cellStack));
        assertNull(strategy.getExtractableContent(cellStack));
        assertNull(strategy.getContainedStack(new ItemStack(Items.ECHO_SHARD)));

        assertEquals(40L, strategy.insert(cellStack, SoulKey.INSTANCE, 40L, Actionable.SIMULATE));
        assertNull(strategy.getContainedStack(cellStack));

        assertEquals(40L, strategy.insert(cellStack, SoulKey.INSTANCE, 40L, Actionable.MODULATE));
        var contained = strategy.getContainedStack(cellStack);
        assertNotNull(contained);
        assertSame(SoulKey.INSTANCE, contained.what());
        assertEquals(40L, contained.amount());
        assertEquals(contained, strategy.getExtractableContent(cellStack));

        assertEquals(15L, strategy.extract(cellStack, SoulKey.INSTANCE, 15L, Actionable.SIMULATE));
        assertEquals(40L, strategy.getContainedStack(cellStack).amount());

        assertEquals(15L, strategy.extract(cellStack, SoulKey.INSTANCE, 15L, Actionable.MODULATE));
        assertEquals(25L, strategy.getContainedStack(cellStack).amount());

        assertEquals(25L, strategy.extract(cellStack, SoulKey.INSTANCE, 100L, Actionable.MODULATE));
        assertNull(strategy.getContainedStack(cellStack));
    }
}
