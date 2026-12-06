package dev.ae2souls.ae2;

import com.buuz135.industrialforegoingsouls.capabilities.ISoulHandler;
import com.google.common.primitives.Ints;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;

import appeng.api.behaviors.StackImportStrategy;
import appeng.api.behaviors.StackTransferContext;
import appeng.api.config.Actionable;

public class SoulStackImportStrategy implements StackImportStrategy {
    private static final Logger LOGGER = LoggerFactory.getLogger(SoulStackImportStrategy.class);
    private final SoulTargetAccessor targetAccessor;

    public SoulStackImportStrategy(ServerLevel level, BlockPos fromPos, Direction fromSide) {
        this.targetAccessor = new SoulTargetAccessor(level, fromPos, fromSide);
    }

    @Override
    public boolean transfer(StackTransferContext context) {
        if (!context.isKeyTypeEnabled(SoulKeyType.INSTANCE)) {
            return false;
        }

        if (context.isInFilter(SoulKey.INSTANCE) == context.isInverted()) {
            return false;
        }

        var target = targetAccessor.resolve();
        if (target == null) {
            return false;
        }

        long amountPerOperation = Math.max(1L, SoulKeyType.INSTANCE.getAmountPerOperation());
        long remainingTransferAmount = context.getOperationsRemaining() * amountPerOperation;
        if (remainingTransferAmount <= 0) {
            return false;
        }

        var inv = context.getInternalStorage();
        long spaceInNetwork = inv.getInventory().insert(
                SoulKey.INSTANCE,
                remainingTransferAmount,
                Actionable.SIMULATE,
                context.getActionSource());

        if (spaceInNetwork <= 0) {
            return false;
        }

        int simulatedExtract = target.extract(Ints.saturatedCast(spaceInNetwork), ISoulHandler.Action.SIMULATE);
        if (simulatedExtract <= 0) {
            return false;
        }

        int extracted = target.extract(simulatedExtract, ISoulHandler.Action.EXECUTE);
        if (extracted > 0) {
            long inserted = inv.getInventory().insert(
                    SoulKey.INSTANCE,
                    extracted,
                    Actionable.MODULATE,
                    context.getActionSource());

            if (inserted < extracted) {
                int leftover = Ints.saturatedCast(extracted - inserted);
                int returned = target.insert(leftover, ISoulHandler.Action.EXECUTE);
                if (returned < leftover) {
                    LOGGER.warn("Extracted {}x{} from adjacent target and could not return {} overflow",
                            extracted, SoulKey.INSTANCE, leftover - returned);
                }
            }

            if (inserted > 0) {
                long opsUsed = Math.max(1L, inserted / amountPerOperation);
                context.reduceOperationsRemaining(opsUsed);
            }
        }

        return false;
    }
}
