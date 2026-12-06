package dev.ae2souls.ae2;

import java.util.function.Supplier;

import com.buuz135.industrialforegoingsouls.capabilities.ISoulHandler;
import com.google.common.primitives.Ints;

import org.jetbrains.annotations.Nullable;

import net.minecraft.network.chat.Component;

import appeng.api.config.Actionable;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.KeyCounter;
import appeng.api.storage.MEStorage;
import appeng.core.localization.GuiText;

public final class SoulExternalStorage implements MEStorage {
    private static final long MAX_REPORTED_AMOUNT = 1L << 42;

    private final Supplier<@Nullable SoulTarget> targetSupplier;
    private final boolean extractableOnly;
    private final Runnable changeListener;

    public SoulExternalStorage(SoulTargetAccessor targetAccessor, boolean extractableOnly, Runnable changeListener) {
        this(targetAccessor::resolve, extractableOnly, changeListener);
    }

    SoulExternalStorage(Supplier<@Nullable SoulTarget> targetSupplier, boolean extractableOnly,
            Runnable changeListener) {
        this.targetSupplier = targetSupplier;
        this.extractableOnly = extractableOnly;
        this.changeListener = changeListener;
    }

    @Override
    public long insert(AEKey what, long amount, Actionable mode, IActionSource source) {
        if (!(what instanceof SoulKey) || amount <= 0) {
            return 0;
        }

        var target = targetSupplier.get();
        if (target == null) {
            return 0;
        }

        var action = mode.isSimulate() ? ISoulHandler.Action.SIMULATE : ISoulHandler.Action.EXECUTE;
        int inserted = target.insert(Ints.saturatedCast(amount), action);
        if (inserted > 0 && mode == Actionable.MODULATE) {
            changeListener.run();
        }
        return inserted;
    }

    @Override
    public long extract(AEKey what, long amount, Actionable mode, IActionSource source) {
        if (!(what instanceof SoulKey) || amount <= 0) {
            return 0;
        }

        var target = targetSupplier.get();
        if (target == null) {
            return 0;
        }

        var action = mode.isSimulate() ? ISoulHandler.Action.SIMULATE : ISoulHandler.Action.EXECUTE;
        int extracted = target.extract(Ints.saturatedCast(amount), action);
        if (extracted > 0 && mode == Actionable.MODULATE) {
            changeListener.run();
        }
        return extracted;
    }

    @Override
    public void getAvailableStacks(KeyCounter out) {
        var target = targetSupplier.get();
        if (target == null) {
            return;
        }

        long stored = target.getStoredSouls();
        if (stored <= 0) {
            return;
        }

        if (extractableOnly && !target.isExtractable()) {
            return;
        }

        out.add(SoulKey.INSTANCE, Math.min(stored, MAX_REPORTED_AMOUNT));
    }

    @Override
    public Component getDescription() {
        return GuiText.ExternalStorage.text(SoulKeyType.INSTANCE.getDescription());
    }
}
