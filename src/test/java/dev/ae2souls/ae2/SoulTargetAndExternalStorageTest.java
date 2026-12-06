package dev.ae2souls.ae2;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.concurrent.atomic.AtomicInteger;

import com.buuz135.industrialforegoingsouls.capabilities.ISoulHandler;

import org.junit.jupiter.api.Test;

import net.minecraft.world.item.Items;

import appeng.api.config.Actionable;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.KeyCounter;
import appeng.me.helpers.BaseActionSource;

class SoulTargetAndExternalStorageTest {
    private static final BaseActionSource SOURCE = new BaseActionSource();

    @Test
    void capabilityTargetAndExternalStorageHandleOverflowSimulateAndExtractableOnly() {
        var fakeHandler = new FakeSoulHandler(100, 30, true);
        var target = SoulTargetAccessor.fromCapability(fakeHandler);
        var changeCalls = new AtomicInteger();
        var storage = new SoulExternalStorage(() -> target, false, changeCalls::incrementAndGet);

        // Ignores non-soul keys and non-positive amounts
        assertEquals(0, storage.insert(AEItemKey.of(Items.ECHO_SHARD), 10, Actionable.MODULATE, SOURCE));
        assertEquals(0, storage.insert(SoulKey.INSTANCE, 0, Actionable.MODULATE, SOURCE));
        assertEquals(0, storage.extract(SoulKey.INSTANCE, -5, Actionable.MODULATE, SOURCE));

        // Simulate does not mutate or notify listener
        assertEquals(70, storage.insert(SoulKey.INSTANCE, Long.MAX_VALUE, Actionable.SIMULATE, SOURCE));
        assertEquals(30, fakeHandler.souls);
        assertEquals(0, changeCalls.get());

        // Modulate inserts remaining capacity and notifies listener
        assertEquals(70, storage.insert(SoulKey.INSTANCE, Long.MAX_VALUE, Actionable.MODULATE, SOURCE));
        assertEquals(100, fakeHandler.souls);
        assertEquals(1, changeCalls.get());

        // Extract simulate vs modulate
        assertEquals(25, storage.extract(SoulKey.INSTANCE, 25, Actionable.SIMULATE, SOURCE));
        assertEquals(100, fakeHandler.souls);
        assertEquals(1, changeCalls.get());

        assertEquals(25, storage.extract(SoulKey.INSTANCE, 25, Actionable.MODULATE, SOURCE));
        assertEquals(75, fakeHandler.souls);
        assertEquals(2, changeCalls.get());

        var counter = new KeyCounter();
        storage.getAvailableStacks(counter);
        assertEquals(75, counter.get(SoulKey.INSTANCE));
    }

    @Test
    void extractableOnlyHidesInsertOnlyTargetAndNullTargetIsSafe() {
        var insertOnlyHandler = new FakeSoulHandler(100, 40, false);
        var target = SoulTargetAccessor.fromCapability(insertOnlyHandler);

        var extractOnlyStorage = new SoulExternalStorage(() -> target, true, () -> {
        });
        var counter1 = new KeyCounter();
        extractOnlyStorage.getAvailableStacks(counter1);
        assertEquals(0, counter1.get(SoulKey.INSTANCE));

        var allStorage = new SoulExternalStorage(() -> target, false, () -> {
        });
        var counter2 = new KeyCounter();
        allStorage.getAvailableStacks(counter2);
        assertEquals(40, counter2.get(SoulKey.INSTANCE));

        var missingStorage = new SoulExternalStorage(() -> null, false, () -> {
        });
        assertEquals(0, missingStorage.insert(SoulKey.INSTANCE, 10, Actionable.MODULATE, SOURCE));
        assertEquals(0, missingStorage.extract(SoulKey.INSTANCE, 10, Actionable.MODULATE, SOURCE));
        var counter3 = new KeyCounter();
        missingStorage.getAvailableStacks(counter3);
        assertEquals(0, counter3.get(SoulKey.INSTANCE));
    }

    private static final class FakeSoulHandler implements ISoulHandler {
        private final int capacity;
        private final boolean allowDrain;
        private int souls;

        private FakeSoulHandler(int capacity, int initialSouls, boolean allowDrain) {
            this.capacity = capacity;
            this.souls = initialSouls;
            this.allowDrain = allowDrain;
        }

        @Override
        public int getSoulTanks() {
            return 1;
        }

        @Override
        public int getSoulInTank(int tank) {
            return tank == 0 ? souls : 0;
        }

        @Override
        public int getTankCapacity(int tank) {
            return tank == 0 ? capacity : 0;
        }

        @Override
        public int fill(int amount, Action action) {
            if (amount <= 0) {
                return 0;
            }
            int accepted = Math.min(amount, Math.max(0, capacity - souls));
            if (action.execute()) {
                souls += accepted;
            }
            return accepted;
        }

        @Override
        public int drain(int maxDrain, Action action) {
            if (!allowDrain || maxDrain <= 0) {
                return 0;
            }
            int drained = Math.min(maxDrain, souls);
            if (action.execute()) {
                souls -= drained;
            }
            return drained;
        }
    }
}
