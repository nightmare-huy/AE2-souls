package dev.ae2souls.ae2;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;

import appeng.api.behaviors.ExternalStorageStrategy;
import appeng.api.storage.MEStorage;

public class SoulExternalStorageStrategy implements ExternalStorageStrategy {
    private final SoulTargetAccessor targetAccessor;

    public SoulExternalStorageStrategy(ServerLevel level, BlockPos fromPos, Direction fromSide) {
        this.targetAccessor = new SoulTargetAccessor(level, fromPos, fromSide);
    }

    @Nullable
    @Override
    public MEStorage createWrapper(boolean extractableOnly, Runnable injectOrExtractCallback) {
        if (targetAccessor.resolve() == null) {
            return null;
        }

        return new SoulExternalStorage(targetAccessor, extractableOnly, injectOrExtractCallback);
    }
}
