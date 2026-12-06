package dev.ae2souls.test;

import java.util.concurrent.atomic.AtomicBoolean;

import com.buuz135.industrialforegoingsouls.IndustrialForegoingSouls;
import com.buuz135.industrialforegoingsouls.block.SoulSurgeBlock;
import com.buuz135.industrialforegoingsouls.block.tile.SoulLaserBaseBlockEntity;
import com.buuz135.industrialforegoingsouls.block_network.SoulNetwork;
import com.buuz135.industrialforegoingsouls.capabilities.ISoulHandler;
import com.buuz135.industrialforegoingsouls.capabilities.SoulCapabilities;
import com.hrznstudio.titanium.block.RotatableBlock;
import com.hrznstudio.titanium.block_network.NetworkManager;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import appeng.api.config.Actionable;
import appeng.api.networking.IGrid;
import appeng.api.parts.PartHelper;
import appeng.api.stacks.GenericStack;
import appeng.api.storage.StorageCells;
import appeng.api.util.AEColor;
import appeng.blockentity.crafting.PatternProviderBlockEntity;
import appeng.blockentity.misc.InterfaceBlockEntity;
import appeng.blockentity.storage.DriveBlockEntity;
import appeng.core.definitions.AEBlocks;
import appeng.core.definitions.AEItems;
import appeng.core.definitions.AEParts;
import appeng.me.helpers.BaseActionSource;

import dev.ae2souls.AE2Souls;
import dev.ae2souls.ae2.SoulKey;
import dev.ae2souls.registry.AE2SoulsItems;

@PrefixGameTestTemplate(false)
public final class AE2SoulsGameTests {
    private static final String TEMPLATE = "empty9x9x9";
    private static final BaseActionSource SOURCE = new BaseActionSource();

    private AE2SoulsGameTests() {
    }

    @GameTest(templateNamespace = AE2Souls.MOD_ID, template = TEMPLATE, timeoutTicks = 120)
    public static void importFromSoulLaserBaseToDrive(GameTestHelper helper) {
        buildStoneFloor(helper);

        var energyPos = new BlockPos(1, 2, 1);
        var drivePos = new BlockPos(2, 2, 1);
        var cablePos = new BlockPos(3, 2, 1);
        var laserPos = new BlockPos(3, 1, 1);

        helper.setBlock(energyPos, AEBlocks.CREATIVE_ENERGY_CELL.block());
        helper.setBlock(drivePos, AEBlocks.DRIVE.block());
        helper.setBlock(laserPos, IndustrialForegoingSouls.SOUL_LASER_BLOCK.block().get());

        var drive = (DriveBlockEntity) helper.getBlockEntity(drivePos);
        drive.getInternalInventory().addItems(new ItemStack(AE2SoulsItems.SOUL_STORAGE_CELL_1K.get()));

        var level = helper.getLevel();
        var cableAbs = helper.absolutePos(cablePos);
        PartHelper.setPart(level, cableAbs, null, null, AEParts.GLASS_CABLE.item(AEColor.TRANSPARENT));
        var importBus = PartHelper.setPart(level, cableAbs, Direction.DOWN, null, AEParts.IMPORT_BUS.asItem());
        check(importBus != null, "Import bus failed to attach");

        var laserBase = (SoulLaserBaseBlockEntity) helper.getBlockEntity(laserPos);
        laserBase.useSoul(-20);
        check(laserBase.getSoulAmount() == 20, "Failed to seed Soul Laser Base");

        helper.succeedWhen(() -> {
            var grid = getOnlineGrid(drive);
            long storedInGrid = grid.getStorageService().getInventory().getAvailableStacks().get(SoulKey.INSTANCE);
            check(laserBase.getSoulAmount() == 0,
                    "Expected laser base to be drained, remaining=" + laserBase.getSoulAmount());
            check(storedInGrid == 20, "Expected 20 souls in ME Drive, got " + storedInGrid);
        });
    }

    @GameTest(templateNamespace = AE2Souls.MOD_ID, template = TEMPLATE, timeoutTicks = 120)
    public static void exportToSoulPipeNetworkCapsAtCapacityWithoutLoss(GameTestHelper helper) {
        buildStoneFloor(helper);

        var energyPos = new BlockPos(1, 1, 1);
        var drivePos = new BlockPos(2, 1, 1);
        var cablePos = new BlockPos(3, 1, 1);
        var pipe1Pos = new BlockPos(4, 1, 1);
        var pipe2Pos = new BlockPos(5, 1, 1);

        helper.setBlock(energyPos, AEBlocks.CREATIVE_ENERGY_CELL.block());
        helper.setBlock(drivePos, AEBlocks.DRIVE.block());
        helper.setBlock(pipe1Pos, IndustrialForegoingSouls.SOUL_PIPE_BLOCK.block().get());
        helper.setBlock(pipe2Pos, IndustrialForegoingSouls.SOUL_PIPE_BLOCK.block().get());

        var cell = new ItemStack(AE2SoulsItems.SOUL_STORAGE_CELL_1K.get());
        var cellInv = StorageCells.getCellInventory(cell, null);
        check(cellInv != null, "Cell inventory null");
        cellInv.insert(SoulKey.INSTANCE, 16, Actionable.MODULATE, SOURCE);

        var drive = (DriveBlockEntity) helper.getBlockEntity(drivePos);
        drive.getInternalInventory().addItems(cell);

        var level = helper.getLevel();
        var cableAbs = helper.absolutePos(cablePos);
        PartHelper.setPart(level, cableAbs, null, null, AEParts.GLASS_CABLE.item(AEColor.TRANSPARENT));
        var exportBus = PartHelper.setPart(level, cableAbs, Direction.EAST, null, AEParts.EXPORT_BUS.asItem());
        check(exportBus != null, "Export bus failed to attach");
        exportBus.getConfig().setStack(0, new GenericStack(SoulKey.INSTANCE, 1));

        helper.succeedWhen(() -> {
            var network = getSoulNetwork(helper, pipe1Pos);
            check(network.getMaxSouls() == 8, "Expected 2-pipe max souls == 8, got " + network.getMaxSouls());
            check(network.getSoulAmount() == 8, "Expected soul network filled to 8, got " + network.getSoulAmount());

            var grid = getOnlineGrid(drive);
            long remainingInGrid = grid.getStorageService().getInventory().getAvailableStacks().get(SoulKey.INSTANCE);
            check(remainingInGrid == 8, "Expected exact remainder 8 in ME Drive, got " + remainingInGrid);
        });
    }

    @GameTest(templateNamespace = AE2Souls.MOD_ID, template = TEMPLATE, timeoutTicks = 120)
    public static void exportCannotFillSoulLaserBaseAndDoesNotLoseSouls(GameTestHelper helper) {
        buildStoneFloor(helper);

        var energyPos = new BlockPos(1, 2, 1);
        var drivePos = new BlockPos(2, 2, 1);
        var cablePos = new BlockPos(3, 2, 1);
        var laserPos = new BlockPos(3, 1, 1);

        helper.setBlock(energyPos, AEBlocks.CREATIVE_ENERGY_CELL.block());
        helper.setBlock(drivePos, AEBlocks.DRIVE.block());
        helper.setBlock(laserPos, IndustrialForegoingSouls.SOUL_LASER_BLOCK.block().get());

        var cell = new ItemStack(AE2SoulsItems.SOUL_STORAGE_CELL_1K.get());
        var cellInv = StorageCells.getCellInventory(cell, null);
        check(cellInv != null, "Cell inventory null");
        cellInv.insert(SoulKey.INSTANCE, 12, Actionable.MODULATE, SOURCE);

        var drive = (DriveBlockEntity) helper.getBlockEntity(drivePos);
        drive.getInternalInventory().addItems(cell);

        var level = helper.getLevel();
        var cableAbs = helper.absolutePos(cablePos);
        PartHelper.setPart(level, cableAbs, null, null, AEParts.GLASS_CABLE.item(AEColor.TRANSPARENT));
        var exportBus = PartHelper.setPart(level, cableAbs, Direction.DOWN, null, AEParts.EXPORT_BUS.asItem());
        check(exportBus != null, "Export bus failed to attach");
        exportBus.getConfig().setStack(0, new GenericStack(SoulKey.INSTANCE, 1));

        var laserBase = (SoulLaserBaseBlockEntity) helper.getBlockEntity(laserPos);

        helper.startSequence()
                .thenIdle(30)
                .thenExecute(() -> {
                    var grid = getOnlineGrid(drive);
                    long stored = grid.getStorageService().getInventory().getAvailableStacks().get(SoulKey.INSTANCE);
                    check(laserBase.getSoulAmount() == 0, "Laser base must not accept exported souls");
                    check(stored == 12, "Grid must not lose souls when export is rejected, got " + stored);
                })
                .thenSucceed();
    }

    @GameTest(templateNamespace = AE2Souls.MOD_ID, template = TEMPLATE, timeoutTicks = 120)
    public static void exportFeedsSoulSurgeBackFaceAndRejectsNozzleFace(GameTestHelper helper) {
        buildStoneFloor(helper);

        // Surge at (3, 1, 3) with FACING_ALL = NORTH: nozzle points SOUTH (to z=4), valid back face is NORTH (to z=2).
        // Adjacent redstone block at EAST keeps SoulSurge disabled even after neighborChanged runs.
        var surgePos = new BlockPos(3, 1, 3);
        helper.setBlock(surgePos.east(), Blocks.REDSTONE_BLOCK);
        var surgeState = IndustrialForegoingSouls.SOUL_SURGE_BLOCK.block().get()
                .defaultBlockState()
                .setValue(RotatableBlock.FACING_ALL, Direction.NORTH)
                .setValue(SoulSurgeBlock.ENABLED, false);
        helper.setBlock(surgePos, surgeState);

        // Grid 1 (NORTH / back face at (3, 1, 2)): SHOULD feed the surge.
        var energyNorth = new BlockPos(1, 1, 2);
        var driveNorth = new BlockPos(2, 1, 2);
        var cableNorth = new BlockPos(3, 1, 2);
        helper.setBlock(energyNorth, AEBlocks.CREATIVE_ENERGY_CELL.block());
        helper.setBlock(driveNorth, AEBlocks.DRIVE.block());

        var cell = new ItemStack(AE2SoulsItems.SOUL_STORAGE_CELL_1K.get());
        StorageCells.getCellInventory(cell, null).insert(SoulKey.INSTANCE, 10, Actionable.MODULATE, SOURCE);
        var drive = (DriveBlockEntity) helper.getBlockEntity(driveNorth);
        drive.getInternalInventory().addItems(cell);

        var level = helper.getLevel();
        var cableNorthAbs = helper.absolutePos(cableNorth);
        PartHelper.setPart(level, cableNorthAbs, null, null, AEParts.GLASS_CABLE.item(AEColor.TRANSPARENT));
        var exportBus = PartHelper.setPart(level, cableNorthAbs, Direction.SOUTH, null, AEParts.EXPORT_BUS.asItem());
        check(exportBus != null, "Export bus failed to attach");
        exportBus.getConfig().setStack(0, new GenericStack(SoulKey.INSTANCE, 1));

        // Separate Soul Surge at (3, 1, 6) with nozzle pointing NORTH (towards z=5) tested from nozzle side.
        var surge2Pos = new BlockPos(3, 1, 6);
        helper.setBlock(surge2Pos.east(), Blocks.REDSTONE_BLOCK);
        var surge2State = IndustrialForegoingSouls.SOUL_SURGE_BLOCK.block().get()
                .defaultBlockState()
                .setValue(RotatableBlock.FACING_ALL, Direction.SOUTH)
                .setValue(SoulSurgeBlock.ENABLED, false);
        helper.setBlock(surge2Pos, surge2State);

        var energyNozzle = new BlockPos(1, 1, 5);
        var driveNozzle = new BlockPos(2, 1, 5);
        var cableNozzle = new BlockPos(3, 1, 5);
        helper.setBlock(energyNozzle, AEBlocks.CREATIVE_ENERGY_CELL.block());
        helper.setBlock(driveNozzle, AEBlocks.DRIVE.block());

        var cell2 = new ItemStack(AE2SoulsItems.SOUL_STORAGE_CELL_1K.get());
        StorageCells.getCellInventory(cell2, null).insert(SoulKey.INSTANCE, 10, Actionable.MODULATE, SOURCE);
        var drive2 = (DriveBlockEntity) helper.getBlockEntity(driveNozzle);
        drive2.getInternalInventory().addItems(cell2);

        var cableNozzleAbs = helper.absolutePos(cableNozzle);
        PartHelper.setPart(level, cableNozzleAbs, null, null, AEParts.GLASS_CABLE.item(AEColor.TRANSPARENT));
        var nozzleExportBus = PartHelper.setPart(level, cableNozzleAbs, Direction.SOUTH, null, AEParts.EXPORT_BUS.asItem());
        check(nozzleExportBus != null, "Nozzle export bus failed to attach");
        nozzleExportBus.getConfig().setStack(0, new GenericStack(SoulKey.INSTANCE, 1));

        helper.startSequence()
                .thenIdle(35)
                .thenExecute(() -> {
                    var surge1Net = getSoulNetwork(helper, surgePos);
                    check(surge1Net.getSoulAmount() == 4,
                            "Expected non-nozzle face to fill Soul Surge to 4, got " + surge1Net.getSoulAmount());
                    long rem1 = getOnlineGrid(drive).getStorageService().getInventory().getAvailableStacks()
                            .get(SoulKey.INSTANCE);
                    check(rem1 == 6, "Expected 6 souls left after feeding 4 to surge, got " + rem1);

                    var surge2Net = getSoulNetwork(helper, surge2Pos);
                    check(surge2Net.getSoulAmount() == 0,
                            "Expected nozzle face to be rejected (0 souls), got " + surge2Net.getSoulAmount());
                    long rem2 = getOnlineGrid(drive2).getStorageService().getInventory().getAvailableStacks()
                            .get(SoulKey.INSTANCE);
                    check(rem2 == 10, "Expected nozzle grid to keep all 10 souls, got " + rem2);
                })
                .thenSucceed();
    }

    @GameTest(templateNamespace = AE2Souls.MOD_ID, template = TEMPLATE, timeoutTicks = 120)
    public static void storageBusExposesAndModifiesSoulNetwork(GameTestHelper helper) {
        buildStoneFloor(helper);

        var energyPos = new BlockPos(1, 1, 1);
        var cablePos = new BlockPos(2, 1, 1);
        var pipe1Pos = new BlockPos(3, 1, 1);
        var pipe2Pos = new BlockPos(4, 1, 1);

        helper.setBlock(energyPos, AEBlocks.CREATIVE_ENERGY_CELL.block());
        helper.setBlock(pipe1Pos, IndustrialForegoingSouls.SOUL_PIPE_BLOCK.block().get());
        helper.setBlock(pipe2Pos, IndustrialForegoingSouls.SOUL_PIPE_BLOCK.block().get());

        var level = helper.getLevel();
        var cableAbs = helper.absolutePos(cablePos);
        PartHelper.setPart(level, cableAbs, null, null, AEParts.GLASS_CABLE.item(AEColor.TRANSPARENT));
        var storageBus = PartHelper.setPart(level, cableAbs, Direction.EAST, null, AEParts.STORAGE_BUS.asItem());
        check(storageBus != null, "Storage bus failed to attach");

        var seeded = new AtomicBoolean(false);
        helper.succeedWhen(() -> {
            if (!seeded.get()) {
                var initialNetwork = getSoulNetwork(helper, pipe1Pos);
                check(initialNetwork.getMaxSouls() == 8,
                        "Expected 2-pipe network capacity 8, got " + initialNetwork.getMaxSouls());
                initialNetwork.addSouls(level, 3);
                seeded.set(true);
            }

            var grid = storageBus.getMainNode().getGrid();
            check(grid != null && storageBus.getMainNode().isOnline(), "Storage bus grid offline");

            var storage = grid.getStorageService().getInventory();
            long visible = storage.getAvailableStacks().get(SoulKey.INSTANCE);
            check(visible == 3, "Expected Storage Bus to report 3 souls, got " + visible);

            long extracted = storage.extract(SoulKey.INSTANCE, 2, Actionable.MODULATE, SOURCE);
            check(extracted == 2, "Expected to extract 2 souls via Storage Bus, got " + extracted);

            long inserted = storage.insert(SoulKey.INSTANCE, 10, Actionable.MODULATE, SOURCE);
            check(inserted == 7, "Expected Storage Bus insert to cap at 7 (1 + 7 = 8), got " + inserted);

            var network = getSoulNetwork(helper, pipe1Pos);
            check(network.getSoulAmount() == 8, "Expected SoulNetwork at 8, got " + network.getSoulAmount());
        });
    }

    @GameTest(templateNamespace = AE2Souls.MOD_ID, template = TEMPLATE, timeoutTicks = 120)
    public static void meInterfaceAndPatternProviderExposeSoulCapability(GameTestHelper helper) {
        buildStoneFloor(helper);

        var energyPos = new BlockPos(1, 1, 1);
        var drivePos = new BlockPos(2, 1, 1);
        var ifacePos = new BlockPos(3, 1, 1);
        var providerPos = new BlockPos(4, 1, 1);

        helper.setBlock(energyPos, AEBlocks.CREATIVE_ENERGY_CELL.block());
        helper.setBlock(drivePos, AEBlocks.DRIVE.block());
        helper.setBlock(ifacePos, AEBlocks.INTERFACE.block());
        helper.setBlock(providerPos, AEBlocks.PATTERN_PROVIDER.block());

        var drive = (DriveBlockEntity) helper.getBlockEntity(drivePos);
        drive.getInternalInventory().addItems(new ItemStack(AE2SoulsItems.SOUL_STORAGE_CELL_1K.get()));

        var iface = (InterfaceBlockEntity) helper.getBlockEntity(ifacePos);
        iface.getStorage().setStack(0, new GenericStack(SoulKey.INSTANCE, 100));

        var level = helper.getLevel();
        var ifaceCap = level.getCapability(SoulCapabilities.BLOCK, helper.absolutePos(ifacePos), Direction.UP);
        check(ifaceCap != null, "ME Interface must expose SoulCapabilities.BLOCK");
        check(ifaceCap.getSoulInTank(0) == 100, "Expected 100 souls in interface slot 0");
        check(ifaceCap.getTankCapacity(0) == 4096, "Expected 4096 slot capacity");
        check(ifaceCap.fill(50, ISoulHandler.Action.EXECUTE) == 50, "Expected interface fill 50");
        check(ifaceCap.getSoulInTank(0) == 150, "Expected 150 souls after fill");
        check(ifaceCap.drain(30, ISoulHandler.Action.EXECUTE) == 30, "Expected interface drain 30");
        check(ifaceCap.getSoulInTank(0) == 120, "Expected 120 souls after drain");

        var provider = (PatternProviderBlockEntity) helper.getBlockEntity(providerPos);
        var providerCap = level.getCapability(SoulCapabilities.BLOCK, helper.absolutePos(providerPos), Direction.UP);
        check(providerCap != null, "Pattern Provider must expose SoulCapabilities.BLOCK");
        check(providerCap.fill(25, ISoulHandler.Action.EXECUTE) == 25, "Expected pattern provider fill 25");

        helper.succeedWhen(() -> {
            var grid = getOnlineGrid(drive);
            long storedInGrid = grid.getStorageService().getInventory().getAvailableStacks().get(SoulKey.INSTANCE);
            check(storedInGrid >= 25, "Expected pattern provider to push 25 souls into grid, got " + storedInGrid);
            check(provider.getLogic().getReturnInv().isEmpty(), "Expected pattern provider return inv emptied");
        });
    }

    @GameTest(templateNamespace = AE2Souls.MOD_ID, template = TEMPLATE, timeoutTicks = 120)
    public static void creativeCellSuppliesInfiniteSouls(GameTestHelper helper) {
        buildStoneFloor(helper);

        var energyPos = new BlockPos(1, 1, 1);
        var drivePos = new BlockPos(2, 1, 1);
        var cablePos = new BlockPos(3, 1, 1);
        var pipePos = new BlockPos(4, 1, 1);

        helper.setBlock(energyPos, AEBlocks.CREATIVE_ENERGY_CELL.block());
        helper.setBlock(drivePos, AEBlocks.DRIVE.block());
        helper.setBlock(pipePos, IndustrialForegoingSouls.SOUL_PIPE_BLOCK.block().get());

        var creativeCell = AEItems.CREATIVE_CELL.stack();
        AEItems.CREATIVE_CELL.get().getConfigInventory(creativeCell).setStack(0, new GenericStack(SoulKey.INSTANCE, 1));

        var drive = (DriveBlockEntity) helper.getBlockEntity(drivePos);
        drive.getInternalInventory().addItems(creativeCell);

        var level = helper.getLevel();
        var cableAbs = helper.absolutePos(cablePos);
        PartHelper.setPart(level, cableAbs, null, null, AEParts.GLASS_CABLE.item(AEColor.TRANSPARENT));
        var exportBus = PartHelper.setPart(level, cableAbs, Direction.EAST, null, AEParts.EXPORT_BUS.asItem());
        check(exportBus != null, "Export bus failed to attach");
        exportBus.getConfig().setStack(0, new GenericStack(SoulKey.INSTANCE, 1));

        helper.succeedWhen(() -> {
            var network = getSoulNetwork(helper, pipePos);
            check(network.getSoulAmount() == 4,
                    "Expected creative cell export to fill soul pipe to 4, got " + network.getSoulAmount());
        });
    }

    private static void buildStoneFloor(GameTestHelper helper) {
        for (int x = 0; x < 9; x++) {
            for (int z = 0; z < 9; z++) {
                helper.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
            }
        }
    }

    private static IGrid getOnlineGrid(DriveBlockEntity drive) {
        var node = drive.getMainNode();
        var grid = node.getGrid();
        check(grid != null && node.isOnline(), "AE2 grid is not online yet");
        return grid;
    }

    private static SoulNetwork getSoulNetwork(GameTestHelper helper, BlockPos relPos) {
        var element = NetworkManager.get(helper.getLevel()).getElement(helper.absolutePos(relPos));
        check(element != null && element.getNetwork() instanceof SoulNetwork,
                "Expected SoulNetwork at " + relPos);
        return (SoulNetwork) element.getNetwork();
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new GameTestAssertException(message);
        }
    }
}
