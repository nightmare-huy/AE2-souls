package dev.ae2souls.ae2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.buuz135.industrialforegoingsouls.capabilities.ISoulHandler;

import org.junit.jupiter.api.Test;

import net.minecraft.world.item.Items;

import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.GenericStack;
import appeng.helpers.externalstorage.GenericStackInv;

import dev.ae2souls.SoulConstants;

class GenericStackSoulStorageTest {
    @Test
    void exposesSoulTanksRespectsSlotCapsAndPreservesItems() {
        var inv = new GenericStackInv(null, 2);
        inv.useRegisteredCapacities();
        inv.setStack(0, new GenericStack(AEItemKey.of(Items.STICK), 12));

        var handler = new GenericStackSoulStorage(inv);
        assertEquals(2, handler.getSoulTanks());
        assertEquals(SoulConstants.DEFAULT_SOUL_SLOT_CAPACITY, handler.getTankCapacity(0));
        assertEquals(0, handler.getSoulInTank(0));
        assertEquals(0, handler.getSoulInTank(-1));
        assertEquals(0, handler.getSoulInTank(99));

        // Slot 0 has sticks, so only slot 1 (capacity 4096) can accept souls.
        assertEquals(0, handler.fill(-5, ISoulHandler.Action.EXECUTE));
        assertEquals(4096, handler.fill(5000, ISoulHandler.Action.SIMULATE));
        assertEquals(0, handler.getSoulInTank(1));

        assertEquals(4096, handler.fill(5000, ISoulHandler.Action.EXECUTE));
        assertEquals(4096, handler.getSoulInTank(1));
        assertEquals(12, inv.getAmount(0));

        assertEquals(0, handler.drain(-1, ISoulHandler.Action.EXECUTE));
        assertEquals(1000, handler.drain(1000, ISoulHandler.Action.SIMULATE));
        assertEquals(4096, handler.getSoulInTank(1));

        assertEquals(1000, handler.drain(1000, ISoulHandler.Action.EXECUTE));
        assertEquals(3096, handler.getSoulInTank(1));
        assertEquals(12, inv.getAmount(0));
    }
}
