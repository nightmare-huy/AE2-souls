package dev.ae2souls.ae2;

import com.buuz135.industrialforegoingsouls.capabilities.ISoulHandler;
import com.google.common.primitives.Ints;

import appeng.api.behaviors.GenericInternalInventory;
import appeng.api.config.Actionable;

/**
 * Exposes an AE2 {@link GenericInternalInventory} (such as an ME Interface or Pattern Provider)
 * as an IF: Souls {@link ISoulHandler} capability.
 */
public class GenericStackSoulStorage implements ISoulHandler {
    private final GenericInternalInventory inv;

    public GenericStackSoulStorage(GenericInternalInventory inv) {
        this.inv = inv;
    }

    @Override
    public int getSoulTanks() {
        return inv.size();
    }

    @Override
    public int getSoulInTank(int tank) {
        if (tank < 0 || tank >= inv.size()) {
            return 0;
        }
        if (inv.getKey(tank) instanceof SoulKey) {
            return Ints.saturatedCast(Math.max(0L, inv.getAmount(tank)));
        }
        return 0;
    }

    @Override
    public int getTankCapacity(int tank) {
        return Ints.saturatedCast(Math.max(0L, inv.getCapacity(SoulKeyType.INSTANCE)));
    }

    @Override
    public int fill(int amount, Action action) {
        if (amount <= 0) {
            return 0;
        }

        var mode = action == Action.SIMULATE ? Actionable.SIMULATE : Actionable.MODULATE;
        int inserted = 0;
        for (int i = 0; i < inv.size() && inserted < amount; i++) {
            inserted += Ints.saturatedCast(inv.insert(i, SoulKey.INSTANCE, amount - inserted, mode));
        }
        return inserted;
    }

    @Override
    public int drain(int maxDrain, Action action) {
        if (maxDrain <= 0) {
            return 0;
        }

        var mode = action == Action.SIMULATE ? Actionable.SIMULATE : Actionable.MODULATE;
        int extracted = 0;
        for (int i = 0; i < inv.size() && extracted < maxDrain; i++) {
            if (inv.getKey(i) instanceof SoulKey) {
                extracted += Ints.saturatedCast(inv.extract(i, SoulKey.INSTANCE, maxDrain - extracted, mode));
            }
        }
        return extracted;
    }
}
