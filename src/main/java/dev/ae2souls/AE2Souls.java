package dev.ae2souls;

import java.util.Arrays;

import com.buuz135.industrialforegoingsouls.capabilities.SoulCapabilities;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

import appeng.api.AECapabilities;
import appeng.api.behaviors.ContainerItemStrategy;
import appeng.api.behaviors.GenericSlotCapacities;
import appeng.api.client.StorageCellModels;
import appeng.api.stacks.AEKeyTypes;
import appeng.api.upgrades.Upgrades;
import appeng.core.definitions.AEItems;
import appeng.core.localization.GuiText;
import appeng.parts.automation.StackWorldBehaviors;

import dev.ae2souls.ae2.GenericStackSoulStorage;
import dev.ae2souls.ae2.SoulContainerItemStrategy;
import dev.ae2souls.ae2.SoulExternalStorageStrategy;
import dev.ae2souls.ae2.SoulKey;
import dev.ae2souls.ae2.SoulKeyType;
import dev.ae2souls.ae2.SoulStackExportStrategy;
import dev.ae2souls.ae2.SoulStackImportStrategy;
import dev.ae2souls.client.AE2SoulsClient;
import dev.ae2souls.data.AE2SoulsDataGenerators;
import dev.ae2souls.registry.AE2SoulsCreativeTab;
import dev.ae2souls.registry.AE2SoulsItems;
import dev.ae2souls.test.AE2SoulsGameTests;

@Mod(AE2Souls.MOD_ID)
public class AE2Souls {
    public static final String MOD_ID = "ae2souls";

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    public AE2Souls(IEventBus modEventBus, ModContainer container) {
        AE2SoulsItems.initialize(modEventBus);
        AE2SoulsCreativeTab.initialize(modEventBus);
        container.registerConfig(ModConfig.Type.SERVER, AE2SoulsConfig.SERVER_SPEC);

        modEventBus.addListener(AE2SoulsDataGenerators::onGatherData);
        modEventBus.addListener(AE2Souls::onRegister);
        modEventBus.addListener(EventPriority.LOWEST, AE2Souls::registerGenericAdapters);
        modEventBus.addListener(AE2Souls::onCommonSetup);
        modEventBus.addListener(AE2Souls::onRegisterGameTests);

        StackWorldBehaviors.registerImportStrategy(SoulKeyType.INSTANCE, SoulStackImportStrategy::new);
        StackWorldBehaviors.registerExportStrategy(SoulKeyType.INSTANCE, SoulStackExportStrategy::new);
        StackWorldBehaviors.registerExternalStorageStrategy(SoulKeyType.INSTANCE, SoulExternalStorageStrategy::new);

        ContainerItemStrategy.register(SoulKeyType.INSTANCE, SoulKey.class, new SoulContainerItemStrategy());
        GenericSlotCapacities.register(SoulKeyType.INSTANCE, SoulConstants.DEFAULT_SOUL_SLOT_CAPACITY);

        if (FMLEnvironment.dist == Dist.CLIENT) {
            AE2SoulsClient.initialize(modEventBus);
        }
    }

    private static void onRegister(RegisterEvent event) {
        if (event.getRegistryKey().equals(Registries.BLOCK)) {
            AEKeyTypes.register(SoulKeyType.INSTANCE);
        }
    }

    private static void registerGenericAdapters(RegisterCapabilitiesEvent event) {
        for (var block : BuiltInRegistries.BLOCK) {
            if (event.isBlockRegistered(AECapabilities.GENERIC_INTERNAL_INV, block)) {
                event.registerBlock(SoulCapabilities.BLOCK, (level, pos, state, blockEntity, context) -> {
                    var genericInv = level.getCapability(
                            AECapabilities.GENERIC_INTERNAL_INV, pos, state, blockEntity, context);
                    return genericInv != null ? new GenericStackSoulStorage(genericInv) : null;
                }, block);
            }
        }
    }

    private static void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            initializeModels();
            initializeUpgrades();
        });
    }

    private static void initializeModels() {
        for (var cell : AE2SoulsItems.cells()) {
            var path = cell.getId().getPath();
            StorageCellModels.registerModel(cell.get(), id("block/drive/cells/" + path));
        }
    }

    private static void initializeUpgrades() {
        var storageCellGroup = GuiText.StorageCells.getTranslationKey();
        for (var cell : AE2SoulsItems.cells()) {
            Upgrades.add(AEItems.INVERTER_CARD, cell::get, 1, storageCellGroup);
            Upgrades.add(AEItems.VOID_CARD, cell::get, 1, storageCellGroup);
        }
    }

    private static void onRegisterGameTests(RegisterGameTestsEvent event) {
        var enabledNamespaces = System.getProperty("neoforge.enabledGameTestNamespaces", "");
        if (Boolean.getBoolean("neoforge.enableGameTest")
                || Arrays.asList(enabledNamespaces.split(",")).contains(MOD_ID)) {
            event.register(AE2SoulsGameTests.class);
        }
    }
}
