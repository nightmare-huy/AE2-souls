package dev.ae2souls.ae2;

import com.buuz135.industrialforegoingsouls.capabilities.ISoulHandler;
import com.google.common.primitives.Ints;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;

import appeng.api.behaviors.StackExportStrategy;
import appeng.api.behaviors.StackTransferContext;
import appeng.api.config.Actionable;
import appeng.api.stacks.AEKey;
import appeng.api.storage.StorageHelper;

public class SoulStackExportStrategy implements StackExportStrategy {
    private static final Logger LOGGER = LoggerFactory.getLogger(SoulStackExportStrategy.class);
    private final SoulTargetAccessor targetAccessor;

    public SoulStackExportStrategy(ServerLevel level, BlockPos fromPos, Direction fromSide) {
        this.targetAccessor = new SoulTargetAccessor(level, fromPos, fromSide);
    }

    @Override
    public long transfer(StackTransferContext context, AEKey what, long amount) {
        if (!(what instanceof SoulKey) || amount <= 0) {
            return 0;
        }

        var target = targetAccessor.resolve();
        if (target == null) {
            return 0;
        }

        var inv = context.getInternalStorage();
        long simulatedAvailable = StorageHelper.poweredExtraction(
                context.getEnergySource(),
                inv.getInventory(),
                what,
                amount,
                context.getActionSource(),
                Actionable.SIMULATE);

        if (simulatedAvailable <= 0) {
            return 0;
        }

        int simulatedAccepted = target.insert(Ints.saturatedCast(simulatedAvailable), ISoulHandler.Action.SIMULATE);
        if (simulatedAccepted <= 0) {
            return 0;
        }

        long extracted = StorageHelper.poweredExtraction(
                context.getEnergySource(),
                inv.getInventory(),
                what,
                simulatedAccepted,
                context.getActionSource(),
                Actionable.MODULATE);

        if (extracted <= 0) {
            return 0;
        }

        int inserted = target.insert(Ints.saturatedCast(extracted), ISoulHandler.Action.EXECUTE);
        if (inserted < extracted) {
            long leftover = extracted - inserted;
            long returned = inv.getInventory().insert(what, leftover, Actionable.MODULATE, context.getActionSource());
            if (returned < leftover) {
                LOGGER.error("Soul export: target unexpectedly rejected souls and {}x{} could not be returned to ME",
                        leftover - returned, what);
            }
        }

        return inserted;
    }

    @Override
    public long push(AEKey what, long amount, Actionable mode) {
        if (!(what instanceof SoulKey) || amount <= 0) {
            return 0;
        }

        var target = targetAccessor.resolve();
        if (target == null) {
            return 0;
        }

        var action = mode.isSimulate() ? ISoulHandler.Action.SIMULATE : ISoulHandler.Action.EXECUTE;
        return target.insert(Ints.saturatedCast(amount), action);
    }
}
