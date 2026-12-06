package dev.ae2souls.registry;

import java.util.List;

import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import appeng.items.storage.StorageTier;

import dev.ae2souls.AE2Souls;
import dev.ae2souls.item.SoulStorageCell;

public final class AE2SoulsItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(AE2Souls.MOD_ID);

    public static final DeferredItem<Item> SOUL_CELL_HOUSING = ITEMS.registerSimpleItem("soul_cell_housing");

    public static final DeferredItem<SoulStorageCell> SOUL_STORAGE_CELL_1K = registerCell(
            "soul_storage_cell_1k", StorageTier.SIZE_1K);
    public static final DeferredItem<SoulStorageCell> SOUL_STORAGE_CELL_4K = registerCell(
            "soul_storage_cell_4k", StorageTier.SIZE_4K);
    public static final DeferredItem<SoulStorageCell> SOUL_STORAGE_CELL_16K = registerCell(
            "soul_storage_cell_16k", StorageTier.SIZE_16K);
    public static final DeferredItem<SoulStorageCell> SOUL_STORAGE_CELL_64K = registerCell(
            "soul_storage_cell_64k", StorageTier.SIZE_64K);
    public static final DeferredItem<SoulStorageCell> SOUL_STORAGE_CELL_256K = registerCell(
            "soul_storage_cell_256k", StorageTier.SIZE_256K);

    public static List<DeferredItem<SoulStorageCell>> cells() {
        return List.of(
                SOUL_STORAGE_CELL_1K,
                SOUL_STORAGE_CELL_4K,
                SOUL_STORAGE_CELL_16K,
                SOUL_STORAGE_CELL_64K,
                SOUL_STORAGE_CELL_256K);
    }

    private static DeferredItem<SoulStorageCell> registerCell(String name, StorageTier tier) {
        return ITEMS.registerItem(name, properties -> new SoulStorageCell(properties.stacksTo(1), tier));
    }

    public static void initialize(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }

    private AE2SoulsItems() {
    }
}
