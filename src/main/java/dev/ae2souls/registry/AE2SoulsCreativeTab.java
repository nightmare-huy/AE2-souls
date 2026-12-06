package dev.ae2souls.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import dev.ae2souls.AE2Souls;

public final class AE2SoulsCreativeTab {
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(
            Registries.CREATIVE_MODE_TAB, AE2Souls.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN = TABS.register("main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.ae2souls"))
                    .icon(() -> AE2SoulsItems.SOUL_STORAGE_CELL_1K.get().getDefaultInstance())
                    .displayItems((params, output) -> {
                        output.accept(AE2SoulsItems.SOUL_CELL_HOUSING.get());
                        for (var cell : AE2SoulsItems.cells()) {
                            output.accept(cell.get());
                        }
                    })
                    .build());

    public static void initialize(IEventBus modEventBus) {
        TABS.register(modEventBus);
    }

    private AE2SoulsCreativeTab() {
    }
}
