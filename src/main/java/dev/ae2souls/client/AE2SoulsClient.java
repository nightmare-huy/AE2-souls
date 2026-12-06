package dev.ae2souls.client;

import net.minecraft.client.color.item.ItemColor;
import net.minecraft.util.FastColor;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;

import appeng.api.client.AEKeyRendering;
import appeng.items.storage.BasicStorageCell;

import dev.ae2souls.ae2.SoulKey;
import dev.ae2souls.ae2.SoulKeyType;
import dev.ae2souls.registry.AE2SoulsItems;

@OnlyIn(Dist.CLIENT)
public final class AE2SoulsClient {
    private AE2SoulsClient() {
    }

    public static void initialize(IEventBus modEventBus) {
        modEventBus.addListener(AE2SoulsClient::onClientSetup);
        modEventBus.addListener(AE2SoulsClient::onRegisterItemColors);
    }

    private static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> AEKeyRendering.register(
                SoulKeyType.INSTANCE,
                SoulKey.class,
                new SoulKeyRenderHandler()));
    }

    private static void onRegisterItemColors(RegisterColorHandlersEvent.Item event) {
        ItemColor cellLedColor = (stack, tintIndex) -> FastColor.ARGB32.opaque(BasicStorageCell.getColor(stack, tintIndex));
        for (var cell : AE2SoulsItems.cells()) {
            event.register(cellLedColor, cell.get());
        }
    }
}
