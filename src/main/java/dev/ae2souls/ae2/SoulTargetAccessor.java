package dev.ae2souls.ae2;

import com.buuz135.industrialforegoingsouls.block.SoulSurgeBlock;
import com.buuz135.industrialforegoingsouls.block_network.SoulNetwork;
import com.buuz135.industrialforegoingsouls.capabilities.ISoulHandler;
import com.buuz135.industrialforegoingsouls.capabilities.SoulCapabilities;
import com.hrznstudio.titanium.block.RotatableBlock;
import com.hrznstudio.titanium.block_network.NetworkManager;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;

/**
 * Resolves an IF: Souls target at {@code (targetPos, targetSide)} via public APIs only:
 * <ol>
 *     <li>{@link SoulCapabilities#BLOCK} ({@link ISoulHandler}) on the target side.</li>
 *     <li>Titanium {@link NetworkManager} element belonging to an IF: Souls {@link SoulNetwork}
 *     (e.g. {@code SoulPipeBlock} or non-nozzle faces of {@code SoulSurgeBlock}).</li>
 * </ol>
 */
public final class SoulTargetAccessor {
    private final ServerLevel level;
    private final BlockPos targetPos;
    private final Direction targetSide;
    private final BlockCapabilityCache<ISoulHandler, Direction> capabilityCache;

    public SoulTargetAccessor(ServerLevel level, BlockPos targetPos, Direction targetSide) {
        this.level = level;
        this.targetPos = targetPos;
        this.targetSide = targetSide;
        this.capabilityCache = BlockCapabilityCache.create(SoulCapabilities.BLOCK, level, targetPos, targetSide);
    }

    @Nullable
    public SoulTarget resolve() {
        var capabilityHandler = capabilityCache.getCapability();
        if (capabilityHandler != null) {
            return new CapabilityTarget(capabilityHandler);
        }

        if (!level.isLoaded(targetPos)) {
            return null;
        }

        var state = level.getBlockState(targetPos);
        if (state.getBlock() instanceof SoulSurgeBlock && state.hasProperty(RotatableBlock.FACING_ALL)) {
            // The front nozzle points into the accelerated block and cannot accept external pipes/buses.
            if (targetSide == state.getValue(RotatableBlock.FACING_ALL).getOpposite()) {
                return null;
            }
        }

        var networkManager = NetworkManager.get(level);
        var element = networkManager.getElement(targetPos);
        if (element != null && element.getNetwork() instanceof SoulNetwork soulNetwork) {
            return new NetworkTarget(level, soulNetwork);
        }

        return null;
    }

    public static SoulTarget fromCapability(ISoulHandler handler) {
        return new CapabilityTarget(handler);
    }

    private record CapabilityTarget(ISoulHandler handler) implements SoulTarget {
        @Override
        public int insert(int amount, ISoulHandler.Action action) {
            if (amount <= 0) {
                return 0;
            }
            return Math.max(0, handler.fill(amount, action));
        }

        @Override
        public int extract(int maxDrain, ISoulHandler.Action action) {
            if (maxDrain <= 0) {
                return 0;
            }
            return Math.max(0, handler.drain(maxDrain, action));
        }

        @Override
        public long getStoredSouls() {
            long total = 0;
            int tanks = handler.getSoulTanks();
            for (int i = 0; i < tanks; i++) {
                total += Math.max(0, handler.getSoulInTank(i));
            }
            return total;
        }

        @Override
        public boolean isExtractable() {
            return handler.drain(1, ISoulHandler.Action.SIMULATE) > 0;
        }
    }

    private record NetworkTarget(ServerLevel level, SoulNetwork network) implements SoulTarget {
        @Override
        public int insert(int amount, ISoulHandler.Action action) {
            if (amount <= 0) {
                return 0;
            }
            int max = Math.max(0, network.getMaxSouls());
            int current = Math.max(0, network.getSoulAmount());
            int accepted = Math.min(amount, Math.max(0, max - current));
            if (accepted <= 0) {
                return 0;
            }
            if (action == ISoulHandler.Action.SIMULATE) {
                return accepted;
            }
            return Math.max(0, network.addSouls(level, accepted));
        }

        @Override
        public int extract(int maxDrain, ISoulHandler.Action action) {
            if (maxDrain <= 0) {
                return 0;
            }
            int current = Math.max(0, network.getSoulAmount());
            int extracted = Math.min(maxDrain, current);
            if (extracted <= 0) {
                return 0;
            }
            if (action == ISoulHandler.Action.SIMULATE) {
                return extracted;
            }
            return Math.max(0, network.drainSouls(level, extracted));
        }

        @Override
        public long getStoredSouls() {
            return Math.max(0L, network.getSoulAmount());
        }

        @Override
        public boolean isExtractable() {
            return network.getSoulAmount() > 0;
        }
    }
}
