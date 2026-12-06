package dev.ae2souls.screenshot;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

import com.buuz135.industrial.block.core.tile.DissolutionChamberTile;
import com.buuz135.industrial.module.ModuleCore;
import com.buuz135.industrialforegoingsouls.IndustrialForegoingSouls;
import com.buuz135.industrialforegoingsouls.block.SoulSurgeBlock;
import com.buuz135.industrialforegoingsouls.block.tile.SoulLaserBaseBlockEntity;
import com.buuz135.industrialforegoingsouls.block_network.SoulNetwork;
import com.hrznstudio.titanium.block.RotatableBlock;
import com.hrznstudio.titanium.block_network.NetworkManager;
import com.hrznstudio.titanium.client.screen.container.BasicAddonScreen;
import com.mojang.blaze3d.platform.NativeImage;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.minecraft.client.CloudStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.inventory.CraftingScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.tutorial.TutorialSteps;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.GlowItemFrame;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.phys.AABB;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.gui.CreativeTabsScreenPage;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

import appeng.api.config.Actionable;
import appeng.api.parts.PartHelper;
import appeng.api.storage.StorageCells;
import appeng.api.util.AEColor;
import appeng.blockentity.storage.DriveBlockEntity;
import appeng.client.gui.implementations.DriveScreen;
import appeng.client.gui.me.common.MEStorageScreen;
import appeng.core.definitions.AEBlocks;
import appeng.core.definitions.AEItems;
import appeng.core.definitions.AEParts;
import appeng.me.helpers.BaseActionSource;
import appeng.menu.MenuOpener;
import appeng.menu.implementations.DriveMenu;
import appeng.menu.locator.MenuLocators;
import appeng.menu.me.common.MEStorageMenu;
import appeng.parts.reporting.ItemTerminalPart;

import dev.ae2souls.ae2.SoulKey;
import dev.ae2souls.registry.AE2SoulsCreativeTab;
import dev.ae2souls.registry.AE2SoulsItems;

@Mod(value = AE2SoulsScreenshotMod.MOD_ID, dist = Dist.CLIENT)
public final class AE2SoulsScreenshotMod {
    public static final String MOD_ID = "ae2souls_screenshot";
    private static final Logger LOGGER = LoggerFactory.getLogger(AE2SoulsScreenshotMod.class);
    private static final String WORLD_ID = "ae2souls_showcase";
    private static final int MAX_TOTAL_TICKS = 1500;
    private static final BaseActionSource SOURCE = new BaseActionSource();

    private enum Phase {
        INIT_OPTIONS,
        WAIT_TITLE,
        WAIT_WORLD_JOIN,
        BUILD_SCENE,
        WAIT_SCENE_READY,
        CAPTURE_WORLD_SHOWCASE,
        OPEN_CREATIVE_TAB,
        CAPTURE_CREATIVE_TAB,
        OPEN_DRIVE_SCREEN,
        CAPTURE_DRIVE_SCREEN,
        OPEN_TERMINAL_SCREEN,
        CAPTURE_TERMINAL_SCREEN,
        OPEN_RECIPE_16K,
        CAPTURE_RECIPE_16K,
        OPEN_RECIPE_256K_DISSOLUTION,
        CAPTURE_RECIPE_256K_DISSOLUTION,
        DONE
    }

    private Phase phase = Phase.INIT_OPTIONS;
    private int totalTicks = 0;
    private int phaseTicks = 0;
    private boolean phaseActionDispatched = false;
    private boolean sceneBuilt = false;

    private BlockPos sceneCenter;
    private BlockPos dissolutionPos;
    private BlockPos drivePos;
    private BlockPos terminalCablePos;
    private BlockPos craftingTablePos;
    private double camX;
    private double camY;
    private double camZ;
    private float camYaw;
    private float camPitch;

    private String pendingCaptureName;
    private int pendingCaptureDelayFrames = -1;
    private final Path outputDir;

    public AE2SoulsScreenshotMod() {
        if (!Boolean.getBoolean("ae2souls.screenshot.enabled")) {
            this.outputDir = Path.of("build/screenshots");
            return;
        }
        this.outputDir = Path.of(System.getProperty("ae2souls.screenshot.dir", "build/screenshots"));
        LOGGER.info("AE2: Souls screenshot runner active. Output directory: {}", this.outputDir.toAbsolutePath());
        NeoForge.EVENT_BUS.addListener(this::onClientTick);
        NeoForge.EVENT_BUS.addListener(this::onRenderFramePost);
    }

    private void transition(Phase next) {
        LOGGER.info("Screenshot phase {} -> {} (totalTicks={}, phaseTicks={})",
                this.phase, next, this.totalTicks, this.phaseTicks);
        this.phase = next;
        this.phaseTicks = 0;
        this.phaseActionDispatched = false;
    }

    private void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        this.totalTicks++;

        if (this.totalTicks > MAX_TOTAL_TICKS) {
            LOGGER.error("Timed out at phase {} (screen={}, level={})",
                    this.phase,
                    mc.screen != null ? mc.screen.getClass().getName() : "null",
                    mc.level != null);
            abortAndExit(mc, 1);
            return;
        }

        if (mc.level != null) {
            mc.getToasts().clear();
            mc.gui.getChat().clearMessages(false);
        }

        if (this.pendingCaptureName != null) {
            return;
        }

        this.phaseTicks++;

        if (this.phase == Phase.INIT_OPTIONS) {
            configureOptions(mc);
            transition(Phase.WAIT_TITLE);
            return;
        }

        if (mc.getOverlay() != null) {
            return;
        }

        switch (this.phase) {
            case WAIT_TITLE -> handleWaitTitle(mc);
            case WAIT_WORLD_JOIN -> handleWaitWorldJoin(mc);
            case BUILD_SCENE -> handleBuildScene(mc);
            case WAIT_SCENE_READY -> handleWaitSceneReady(mc);
            case CAPTURE_WORLD_SHOWCASE -> handleCaptureWorldShowcase(mc);
            case OPEN_CREATIVE_TAB -> handleOpenCreativeTab(mc);
            case CAPTURE_CREATIVE_TAB -> handleCaptureCreativeTab(mc);
            case OPEN_DRIVE_SCREEN -> handleOpenDriveScreen(mc);
            case CAPTURE_DRIVE_SCREEN -> handleCaptureDriveScreen(mc);
            case OPEN_TERMINAL_SCREEN -> handleOpenTerminalScreen(mc);
            case CAPTURE_TERMINAL_SCREEN -> handleCaptureTerminalScreen(mc);
            case OPEN_RECIPE_16K -> handleOpenRecipe16k(mc);
            case CAPTURE_RECIPE_16K -> handleCaptureSimple(mc, "05_recipe_cell_16k.png", Phase.OPEN_RECIPE_256K_DISSOLUTION);
            case OPEN_RECIPE_256K_DISSOLUTION -> handleOpenDissolution256k(mc);
            case CAPTURE_RECIPE_256K_DISSOLUTION -> handleCaptureSimple(mc, "06_recipe_cell_256k_dissolution.png", Phase.DONE);
            case DONE -> finishSuccessfully(mc);
            default -> {
            }
        }
    }

    private void onRenderFramePost(RenderFrameEvent.Post event) {
        if (this.pendingCaptureName == null) {
            return;
        }
        if (this.pendingCaptureDelayFrames > 0) {
            this.pendingCaptureDelayFrames--;
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        String fileName = this.pendingCaptureName;
        this.pendingCaptureName = null;
        this.pendingCaptureDelayFrames = -1;

        try {
            Files.createDirectories(this.outputDir);
            Path outFile = this.outputDir.resolve(fileName);
            try (NativeImage image = Screenshot.takeScreenshot(mc.getMainRenderTarget())) {
                image.writeToFile(outFile);
            }
            long size = Files.size(outFile);
            LOGGER.info("Captured screenshot {} ({} bytes)", outFile.toAbsolutePath(), size);
        } catch (IOException ex) {
            LOGGER.error("Failed to save screenshot {}", fileName, ex);
            abortAndExit(mc, 1);
        }
    }

    private void scheduleCapture(String fileName, int delayFrames) {
        Minecraft mc = Minecraft.getInstance();
        mc.getToasts().clear();
        mc.gui.getChat().clearMessages(false);
        this.pendingCaptureName = fileName;
        this.pendingCaptureDelayFrames = delayFrames;
    }

    private void configureOptions(Minecraft mc) {
        mc.options.onboardAccessibility = false;
        mc.options.pauseOnLostFocus = false;
        mc.options.tutorialStep = TutorialSteps.NONE;
        mc.options.cloudStatus().set(CloudStatus.OFF);
        mc.options.enableVsync().set(false);
        mc.options.renderDistance().set(8);
        mc.options.fov().set(60);
        mc.options.guiScale().set(2);
        mc.resizeDisplay();
    }

    private void handleWaitTitle(Minecraft mc) {
        if (mc.screen != null) {
            String simpleName = mc.screen.getClass().getSimpleName();
            if (simpleName.contains("Accessibility")) {
                mc.options.onboardAccessibility = false;
                mc.setScreen(new TitleScreen());
                return;
            }
            if (mc.screen instanceof ConfirmScreen confirm) {
                confirmScreenProceed(confirm);
                return;
            }
        }

        if (!(mc.screen instanceof TitleScreen)) {
            return;
        }

        Path saveDir = mc.gameDirectory.toPath().resolve("saves").resolve(WORLD_ID);
        deleteRecursively(saveDir);

        var levelSettings = new LevelSettingsAdapter().createSettings();
        var worldOptions = new WorldOptions(0L, false, false);
        LOGGER.info("Creating flat singleplayer showcase world '{}'", WORLD_ID);
        mc.createWorldOpenFlows().createFreshLevel(
                WORLD_ID,
                levelSettings,
                worldOptions,
                registries -> {
                    var preset = registries.registryOrThrow(Registries.WORLD_PRESET)
                            .getHolderOrThrow(WorldPresets.FLAT);
                    return preset.value().createWorldDimensions();
                },
                mc.screen);
        transition(Phase.WAIT_WORLD_JOIN);
    }

    private static final class LevelSettingsAdapter {
        net.minecraft.world.level.LevelSettings createSettings() {
            return new net.minecraft.world.level.LevelSettings(
                    WORLD_ID,
                    GameType.CREATIVE,
                    false,
                    Difficulty.PEACEFUL,
                    true,
                    new GameRules(),
                    WorldDataConfiguration.DEFAULT);
        }
    }

    private void handleWaitWorldJoin(Minecraft mc) {
        if (mc.screen instanceof ConfirmScreen confirm) {
            confirmScreenProceed(confirm);
            return;
        }
        if (mc.screen != null && mc.screen.getClass().getSimpleName().contains("Experimental")) {
            confirmScreenProceed(mc.screen);
            return;
        }
        if (mc.level != null && mc.player != null && mc.getSingleplayerServer() != null && mc.screen == null) {
            transition(Phase.BUILD_SCENE);
        }
    }

    private void handleBuildScene(Minecraft mc) {
        if (!this.phaseActionDispatched) {
            MinecraftServer server = Objects.requireNonNull(mc.getSingleplayerServer());
            this.phaseActionDispatched = true;
            server.execute(() -> buildShowcaseOnServer(server));
            return;
        }
        if (this.sceneBuilt) {
            lockCamera(mc);
            transition(Phase.WAIT_SCENE_READY);
        }
    }

    private void buildShowcaseOnServer(MinecraftServer server) {
        ServerLevel level = server.overworld();
        var players = server.getPlayerList().getPlayers();
        if (players.isEmpty()) {
            this.phaseActionDispatched = false;
            return;
        }
        ServerPlayer player = players.get(0);

        var rules = level.getGameRules();
        rules.getRule(GameRules.RULE_DAYLIGHT).set(false, server);
        rules.getRule(GameRules.RULE_DOMOBSPAWNING).set(false, server);
        rules.getRule(GameRules.RULE_WEATHER_CYCLE).set(false, server);
        level.setDayTime(6000L);
        level.setWeatherParameters(100000, 0, false, false);

        BlockPos playerPos = player.blockPosition();
        int groundTopY = level.getHeight(Heightmap.Types.WORLD_SURFACE, playerPos.getX(), playerPos.getZ()) - 1;
        this.sceneCenter = new BlockPos(playerPos.getX(), groundTopY, playerPos.getZ());

        int cx = this.sceneCenter.getX();
        int baseY = this.sceneCenter.getY();
        int cz = this.sceneCenter.getZ();

        // Clear area and any ambient mobs around the showcase
        for (int dx = -8; dx <= 9; dx++) {
            for (int dz = -6; dz <= 10; dz++) {
                for (int dy = 1; dy <= 8; dy++) {
                    level.setBlock(new BlockPos(cx + dx, baseY + dy, cz + dz), Blocks.AIR.defaultBlockState(), 3);
                }
            }
        }
        for (Entity entity : level.getEntities(player, new AABB(cx - 24, baseY - 2, cz - 24, cx + 24, baseY + 16, cz + 24))) {
            if (!(entity instanceof Player)) {
                entity.discard();
            }
        }

        // Stylish deepslate platform + accent trim + edge sea lanterns for crisp lighting
        for (int dx = -5; dx <= 6; dx++) {
            for (int dz = -3; dz <= 4; dz++) {
                boolean border = dx == -5 || dx == 6 || dz == -3 || dz == 4;
                boolean lantern = (dx == -4 || dx == 5) && (dz == -2 || dz == 3);
                var block = lantern
                        ? Blocks.SEA_LANTERN
                        : (border ? Blocks.POLISHED_DEEPSLATE : Blocks.DEEPSLATE_TILES);
                level.setBlock(new BlockPos(cx + dx, baseY, cz + dz), block.defaultBlockState(), 3);
            }
        }

        // Hidden crafting table flush in floor behind camera target for valid CraftingMenu access
        this.craftingTablePos = new BlockPos(cx, baseY, cz + 4);
        level.setBlock(this.craftingTablePos, Blocks.CRAFTING_TABLE.defaultBlockState(), 3);

        // Backdrop wall at z = cz - 2 (height baseY+1..baseY+4)
        for (int dx = -4; dx <= 5; dx++) {
            for (int dy = 1; dy <= 4; dy++) {
                var wallBlock = (dy == 4 || dx == -4 || dx == 5) ? Blocks.POLISHED_DEEPSLATE : Blocks.DEEPSLATE_BRICKS;
                level.setBlock(new BlockPos(cx + dx, baseY + dy, cz - 2), wallBlock.defaultBlockState(), 3);
            }
        }
        // Subtle sculk trim line on top of backdrop
        for (int dx = -4; dx <= 5; dx++) {
            level.setBlock(new BlockPos(cx + dx, baseY + 5, cz - 2), Blocks.SCULK.defaultBlockState(), 3);
        }

        // Glow Item Frames displaying all 6 redesigned items along y = baseY + 3 on wall z = cz - 1
        List<ItemStack> displayItems = List.of(
                new ItemStack(AE2SoulsItems.SOUL_CELL_HOUSING.get()),
                makeFilledCell(AE2SoulsItems.SOUL_STORAGE_CELL_1K.get(), 512),
                makeFilledCell(AE2SoulsItems.SOUL_STORAGE_CELL_4K.get(), 32512),
                makeFilledCell(AE2SoulsItems.SOUL_STORAGE_CELL_16K.get(), 24576),
                makeFilledCell(AE2SoulsItems.SOUL_STORAGE_CELL_64K.get(), 98304),
                makeFilledCell(AE2SoulsItems.SOUL_STORAGE_CELL_256K.get(), 350000));

        for (int i = 0; i < displayItems.size(); i++) {
            BlockPos framePos = new BlockPos(cx - 2 + i, baseY + 3, cz - 1);
            GlowItemFrame frame = new GlowItemFrame(level, framePos, Direction.SOUTH);
            frame.setItem(displayItems.get(i).copy(), false);
            level.addFreshEntity(frame);
        }

        // Machine line along z = cz, y = baseY + 1:
        // [Dissolution Chamber] [Creative Energy Cell] [ME Controller] [ME Drive] [Cable+Terminal] [Cable+StorageBus] [Soul Pipe] [Soul Pipe + Surge above] [Soul Laser Base]
        this.dissolutionPos = new BlockPos(cx - 4, baseY + 1, cz);
        BlockPos energyPos = new BlockPos(cx - 3, baseY + 1, cz);
        BlockPos controllerPos = new BlockPos(cx - 2, baseY + 1, cz);
        this.drivePos = new BlockPos(cx - 1, baseY + 1, cz);
        this.terminalCablePos = new BlockPos(cx, baseY + 1, cz);
        BlockPos storageBusCablePos = new BlockPos(cx + 1, baseY + 1, cz);
        BlockPos pipe1Pos = new BlockPos(cx + 2, baseY + 1, cz);
        BlockPos pipe2Pos = new BlockPos(cx + 3, baseY + 1, cz);
        BlockPos surgePos = new BlockPos(cx + 3, baseY + 2, cz);
        BlockPos laserPos = new BlockPos(cx + 4, baseY + 1, cz);

        var dissolutionState = ModuleCore.DISSOLUTION_CHAMBER.getBlock()
                .defaultBlockState()
                .setValue(RotatableBlock.FACING_HORIZONTAL, Direction.SOUTH);
        level.setBlock(this.dissolutionPos, dissolutionState, 3);
        level.setBlock(energyPos, AEBlocks.CREATIVE_ENERGY_CELL.block().defaultBlockState(), 3);
        level.setBlock(controllerPos, AEBlocks.CONTROLLER.block().defaultBlockState(), 3);

        var driveBlock = AEBlocks.DRIVE.block();
        var driveState = driveBlock.getOrientationStrategy()
                .setOrientation(driveBlock.defaultBlockState(), Direction.SOUTH, Direction.UP);
        level.setBlock(this.drivePos, driveState, 3);

        if (level.getBlockEntity(this.drivePos) instanceof DriveBlockEntity drive) {
            var inv = drive.getInternalInventory();
            inv.setItemDirect(0, makeFilledCell(AE2SoulsItems.SOUL_STORAGE_CELL_1K.get(), 512));      // orange
            inv.setItemDirect(1, makeFilledCell(AE2SoulsItems.SOUL_STORAGE_CELL_4K.get(), 32512));    // red FULL
            inv.setItemDirect(2, makeFilledCell(AE2SoulsItems.SOUL_STORAGE_CELL_16K.get(), 24576));   // orange
            inv.setItemDirect(3, makeFilledCell(AE2SoulsItems.SOUL_STORAGE_CELL_64K.get(), 98304));   // orange
            inv.setItemDirect(4, new ItemStack(AE2SoulsItems.SOUL_STORAGE_CELL_256K.get()));          // green EMPTY
            inv.setItemDirect(5, makeFilledCell(AE2SoulsItems.SOUL_STORAGE_CELL_256K.get(), 350000)); // orange
        }

        // AE2 Fluix cables and parts
        var cableItem = AEParts.GLASS_CABLE.item(AEColor.TRANSPARENT);
        PartHelper.setPart(level, this.terminalCablePos, null, null, cableItem);
        PartHelper.setPart(level, this.terminalCablePos, Direction.SOUTH, null, AEParts.TERMINAL.asItem());

        PartHelper.setPart(level, storageBusCablePos, null, null, cableItem);
        PartHelper.setPart(level, storageBusCablePos, Direction.EAST, null, AEParts.STORAGE_BUS.asItem());

        // Cable bridge behind at z = cz - 1 connecting main cable to Import Bus above Soul Laser Base
        BlockPos backCable1 = new BlockPos(cx, baseY + 1, cz - 1);
        BlockPos backCable2 = new BlockPos(cx + 1, baseY + 1, cz - 1);
        BlockPos backCable3 = new BlockPos(cx + 2, baseY + 1, cz - 1);
        BlockPos backCable4 = new BlockPos(cx + 3, baseY + 1, cz - 1);
        BlockPos backCable5 = new BlockPos(cx + 4, baseY + 1, cz - 1);
        BlockPos importCablePos = new BlockPos(cx + 4, baseY + 2, cz);
        BlockPos backCable5Top = new BlockPos(cx + 4, baseY + 2, cz - 1);
        for (BlockPos cablePos : List.of(backCable1, backCable2, backCable3, backCable4, backCable5, backCable5Top, importCablePos)) {
            PartHelper.setPart(level, cablePos, null, null, cableItem);
        }
        PartHelper.setPart(level, importCablePos, Direction.DOWN, null, AEParts.IMPORT_BUS.asItem());

        // Industrial Foregoing: Souls blocks
        level.setBlock(pipe1Pos, IndustrialForegoingSouls.SOUL_PIPE_BLOCK.block().get().defaultBlockState(), 3);
        level.setBlock(pipe2Pos, IndustrialForegoingSouls.SOUL_PIPE_BLOCK.block().get().defaultBlockState(), 3);
        var surgeState = IndustrialForegoingSouls.SOUL_SURGE_BLOCK.block().get()
                .defaultBlockState()
                .setValue(RotatableBlock.FACING_ALL, Direction.NORTH)
                .setValue(SoulSurgeBlock.ENABLED, true);
        level.setBlock(surgePos, surgeState, 3);
        level.setBlock(laserPos, IndustrialForegoingSouls.SOUL_LASER_BLOCK.block().get().defaultBlockState(), 3);
        if (level.getBlockEntity(laserPos) instanceof SoulLaserBaseBlockEntity laserBase) {
            laserBase.useSoul(-640);
        }

        // Populate player hotbar with our 6 items while keeping selected slot 8 empty so hand doesn't block world view
        for (int i = 0; i < displayItems.size(); i++) {
            player.getInventory().setItem(i, displayItems.get(i).copy());
        }
        player.getInventory().selected = 8;
        player.getInventory().setChanged();

        // Calculate ideal 3/4 isometric-like camera position looking at the entire showcase (including Dissolution Chamber)
        this.camX = cx + 1.8;
        this.camY = baseY + 3.25;
        this.camZ = cz + 7.7;
        double targetX = cx + 0.2;
        double targetY = baseY + 2.15;
        double targetZ = cz - 0.4;
        double dx = targetX - this.camX;
        double dy = targetY - this.camY;
        double dz = targetZ - this.camZ;
        double horiz = Math.sqrt(dx * dx + dz * dz);
        this.camYaw = (float) (Math.atan2(-dx, dz) * 180.0 / Math.PI);
        this.camPitch = (float) (-Math.atan2(dy, horiz) * 180.0 / Math.PI);

        player.getAbilities().flying = true;
        player.onUpdateAbilities();
        double feetY = this.camY - player.getEyeHeight();
        player.teleportTo(level, this.camX, feetY, this.camZ, this.camYaw, this.camPitch);

        this.sceneBuilt = true;
    }

    private ItemStack makeFilledCell(Item item, long souls) {
        ItemStack stack = new ItemStack(item);
        if (souls > 0) {
            var inv = StorageCells.getCellInventory(stack, null);
            if (inv != null) {
                inv.insert(SoulKey.INSTANCE, souls, Actionable.MODULATE, SOURCE);
            }
        }
        return stack;
    }

    private void handleWaitSceneReady(Minecraft mc) {
        lockCamera(mc);

        // Seed SoulNetwork after tick 1 onLoad has created it, and top up before capture
        if ((this.phaseTicks == 10 || this.phaseTicks == 45) && mc.getSingleplayerServer() != null) {
            mc.getSingleplayerServer().execute(() -> {
                ServerLevel level = mc.getSingleplayerServer().overworld();
                BlockPos pipePos = this.sceneCenter.offset(2, 1, 0);
                var element = NetworkManager.get(level).getElement(pipePos);
                if (element != null && element.getNetwork() instanceof SoulNetwork soulNetwork) {
                    int missing = soulNetwork.getMaxSouls() - soulNetwork.getSoulAmount();
                    if (missing > 0) {
                        soulNetwork.addSouls(level, missing);
                    }
                }
            });
        }

        if (this.phaseTicks >= 60) {
            transition(Phase.CAPTURE_WORLD_SHOWCASE);
            scheduleCapture("01_world_showcase.png", 4);
        }
    }

    private void handleCaptureWorldShowcase(Minecraft mc) {
        transition(Phase.OPEN_CREATIVE_TAB);
    }

    private void handleOpenCreativeTab(Minecraft mc) {
        if (mc.player == null) {
            return;
        }
        var creativeScreen = new CreativeModeInventoryScreen(
                mc.player,
                mc.player.connection.enabledFeatures(),
                mc.options.operatorItemsTab().get());
        mc.setScreen(creativeScreen);
        selectCreativeTab(creativeScreen, AE2SoulsCreativeTab.MAIN.get());
        moveCursorToGui(mc, mc.getWindow().getGuiScaledWidth() / 2.0, 4.0);
        transition(Phase.CAPTURE_CREATIVE_TAB);
    }

    private void handleCaptureCreativeTab(Minecraft mc) {
        if (!(mc.screen instanceof CreativeModeInventoryScreen)) {
            return;
        }
        if (this.phaseTicks == 2) {
            moveCursorToGui(mc, mc.getWindow().getGuiScaledWidth() / 2.0, 4.0);
        }
        if (this.phaseTicks < 4) {
            return;
        }
        transition(Phase.OPEN_DRIVE_SCREEN);
        scheduleCapture("02_creative_tab.png", 4);
    }

    private void handleOpenDriveScreen(Minecraft mc) {
        if (!this.phaseActionDispatched) {
            this.phaseActionDispatched = true;
            mc.setScreen(null);
            MinecraftServer server = Objects.requireNonNull(mc.getSingleplayerServer());
            server.execute(() -> {
                ServerPlayer sp = server.getPlayerList().getPlayers().get(0);
                if (server.overworld().getBlockEntity(this.drivePos) instanceof DriveBlockEntity drive) {
                    MenuOpener.open(DriveMenu.TYPE, sp, MenuLocators.forBlockEntity(drive));
                }
            });
            return;
        }
        if (mc.screen instanceof DriveScreen driveScreen && this.phaseTicks >= 5) {
            Slot targetSlot = driveScreen.getMenu().slots.get(5);
            double gx = driveScreen.getGuiLeft() + targetSlot.x + 8.0;
            double gy = driveScreen.getGuiTop() + targetSlot.y + 8.0;
            moveCursorToGui(mc, gx, gy);
            transition(Phase.CAPTURE_DRIVE_SCREEN);
        }
    }

    private void handleCaptureDriveScreen(Minecraft mc) {
        if (this.phaseTicks >= 4) {
            transition(Phase.OPEN_TERMINAL_SCREEN);
            scheduleCapture("03_me_drive.png", 4);
        }
    }

    private void handleOpenTerminalScreen(Minecraft mc) {
        if (!this.phaseActionDispatched) {
            this.phaseActionDispatched = true;
            mc.setScreen(null);
            MinecraftServer server = Objects.requireNonNull(mc.getSingleplayerServer());
            server.execute(() -> {
                ServerPlayer sp = server.getPlayerList().getPlayers().get(0);
                sp.closeContainer();
                var part = PartHelper.getPart(server.overworld(), this.terminalCablePos, Direction.SOUTH);
                if (part instanceof ItemTerminalPart terminal) {
                    MenuOpener.open(MEStorageMenu.TYPE, sp, MenuLocators.forPart(terminal));
                }
            });
            return;
        }
        if (mc.screen instanceof MEStorageScreen<?> terminalScreen && this.phaseTicks >= 12) {
            // First terminal slot position in AE2 TerminalStyle is (7, 17); hover near bottom of slot so tooltip doesn't cover the header
            double gx = terminalScreen.getGuiLeft() + 7.0 + 8.0;
            double gy = terminalScreen.getGuiTop() + 17.0 + 14.0;
            moveCursorToGui(mc, gx, gy);
            transition(Phase.CAPTURE_TERMINAL_SCREEN);
        }
    }

    private void handleCaptureTerminalScreen(Minecraft mc) {
        if (this.phaseTicks >= 4) {
            transition(Phase.OPEN_RECIPE_16K);
            scheduleCapture("04_me_terminal.png", 4);
        }
    }

    private void handleOpenRecipe16k(Minecraft mc) {
        if (!this.phaseActionDispatched) {
            this.phaseActionDispatched = true;
            mc.setScreen(null);
            MinecraftServer server = Objects.requireNonNull(mc.getSingleplayerServer());
            server.execute(() -> {
                ServerPlayer sp = server.getPlayerList().getPlayers().get(0);
                sp.closeContainer();
                ServerLevel level = server.overworld();
                sp.openMenu(new SimpleMenuProvider(
                        (id, inv, p) -> new CraftingMenu(id, inv, ContainerLevelAccess.create(level, this.craftingTablePos)),
                        Component.translatable("container.crafting")));
                if (sp.containerMenu instanceof CraftingMenu menu) {
                    menu.getSlot(1).set(new ItemStack(ModuleCore.PLASTIC.get()));
                    menu.getSlot(2).set(new ItemStack(ModuleCore.SIMPLE.get()));
                    menu.getSlot(3).set(new ItemStack(ModuleCore.PLASTIC.get()));
                    menu.getSlot(4).set(new ItemStack(ModuleCore.DIAMOND_GEAR.get()));
                    menu.getSlot(5).set(new ItemStack(AEItems.CELL_COMPONENT_16K.asItem()));
                    menu.getSlot(6).set(new ItemStack(ModuleCore.DIAMOND_GEAR.get()));
                    menu.getSlot(7).set(new ItemStack(IndustrialForegoingSouls.SOUL_SURGE_BLOCK.block().get()));
                    menu.getSlot(8).set(new ItemStack(AE2SoulsItems.SOUL_CELL_HOUSING.get()));
                    menu.getSlot(9).set(new ItemStack(IndustrialForegoingSouls.SOUL_SURGE_BLOCK.block().get()));
                    menu.slotsChanged(menu.getSlot(1).container);
                    menu.broadcastChanges();
                }
            });
            return;
        }
        if (mc.screen instanceof CraftingScreen craftingScreen
                && !craftingScreen.getMenu().getSlot(0).getItem().isEmpty()
                && this.phaseTicks >= 4) {
            Slot resultSlot = craftingScreen.getMenu().getSlot(0);
            double gx = craftingScreen.getGuiLeft() + resultSlot.x + 8.0;
            double gy = craftingScreen.getGuiTop() + resultSlot.y + 8.0;
            moveCursorToGui(mc, gx, gy);
            transition(Phase.CAPTURE_RECIPE_16K);
        }
    }

    private void handleOpenDissolution256k(Minecraft mc) {
        if (!this.phaseActionDispatched) {
            this.phaseActionDispatched = true;
            mc.setScreen(null);
            MinecraftServer server = Objects.requireNonNull(mc.getSingleplayerServer());
            server.execute(() -> {
                ServerPlayer sp = server.getPlayerList().getPlayers().get(0);
                if (sp.containerMenu instanceof CraftingMenu prevMenu) {
                    for (int i = 1; i <= 9; i++) {
                        prevMenu.getSlot(i).set(ItemStack.EMPTY);
                    }
                }
                sp.closeContainer();
                ServerLevel level = server.overworld();
                if (level.getBlockEntity(this.dissolutionPos) instanceof DissolutionChamberTile tile) {
                    var fluidHandler = tile.getFluidHandler(Direction.UP);
                    if (fluidHandler != null) {
                        fluidHandler.fill(
                                new FluidStack(ModuleCore.ETHER.getSourceFluid().get(), 4000),
                                IFluidHandler.FluidAction.EXECUTE);
                    }
                    var itemHandler = tile.getItemHandler(Direction.UP);
                    if (itemHandler != null) {
                        var inputs = List.of(
                                new ItemStack(IndustrialForegoingSouls.SOUL_SURGE_BLOCK.block().get()),
                                new ItemStack(ModuleCore.SUPREME.get()),
                                new ItemStack(IndustrialForegoingSouls.SOUL_SURGE_BLOCK.block().get()),
                                new ItemStack(ModuleCore.PINK_SLIME_INGOT.get()),
                                new ItemStack(ModuleCore.PINK_SLIME_INGOT.get()),
                                new ItemStack(ModuleCore.DIAMOND_GEAR.get()),
                                new ItemStack(AE2SoulsItems.SOUL_CELL_HOUSING.get()),
                                new ItemStack(AEItems.CELL_COMPONENT_256K.asItem()));
                        for (int i = 0; i < inputs.size(); i++) {
                            itemHandler.insertItem(i, inputs.get(i), false);
                        }
                    }
                    for (var handler : tile.getMultiInventoryComponent().getInventoryHandlers()) {
                        if ("output".equals(handler.getName())) {
                            handler.setStackInSlot(0, new ItemStack(AE2SoulsItems.SOUL_STORAGE_CELL_256K.get()));
                            break;
                        }
                    }
                    tile.getEnergyStorage().receiveEnergy(10000, false);
                    tile.setChanged();
                    tile.markForUpdate();
                    tile.openGui(sp);
                }
            });
            return;
        }
        if (mc.screen instanceof BasicAddonScreen basicScreen && this.phaseTicks >= 8) {
            Slot outputSlot = null;
            for (Slot slot : basicScreen.getMenu().slots) {
                if (!(slot.container instanceof Inventory)
                        && slot.getItem().is(AE2SoulsItems.SOUL_STORAGE_CELL_256K.get())) {
                    outputSlot = slot;
                    break;
                }
            }
            if (outputSlot != null) {
                double gx = basicScreen.getGuiLeft() + outputSlot.x + 8.0;
                double gy = basicScreen.getGuiTop() + outputSlot.y + 8.0;
                moveCursorToGui(mc, gx, gy);
                transition(Phase.CAPTURE_RECIPE_256K_DISSOLUTION);
            }
        }
    }

    private void handleCaptureSimple(Minecraft mc, String fileName, Phase nextPhase) {
        if (this.phaseTicks >= 4) {
            transition(nextPhase);
            scheduleCapture(fileName, 4);
        }
    }

    private void finishSuccessfully(Minecraft mc) {
        LOGGER.info("All 6 screenshots captured successfully, shutting down cleanly.");
        mc.setScreen(null);
        if (mc.getSingleplayerServer() != null) {
            mc.getSingleplayerServer().halt(false);
        }
        mc.stop();
    }

    private void abortAndExit(Minecraft mc, int code) {
        if (mc.getSingleplayerServer() != null) {
            mc.getSingleplayerServer().halt(false);
        }
        mc.stop();
        if (code != 0) {
            System.exit(code);
        }
    }

    private void lockCamera(Minecraft mc) {
        if (mc.player == null) {
            return;
        }
        mc.options.hideGui = false;
        mc.player.getInventory().selected = 8;
        double feetY = this.camY - mc.player.getEyeHeight();
        mc.player.getAbilities().flying = true;
        mc.player.absMoveTo(this.camX, feetY, this.camZ, this.camYaw, this.camPitch);
        mc.player.setYHeadRot(this.camYaw);
        mc.player.setYBodyRot(this.camYaw);
        mc.player.yRotO = this.camYaw;
        mc.player.xRotO = this.camPitch;
    }

    @SuppressWarnings("unchecked")
    private static void selectCreativeTab(CreativeModeInventoryScreen screen, CreativeModeTab tab) {
        try {
            for (Field field : CreativeModeInventoryScreen.class.getDeclaredFields()) {
                if (List.class.isAssignableFrom(field.getType())) {
                    field.setAccessible(true);
                    Object value = field.get(screen);
                    if (value instanceof List<?> list && !list.isEmpty() && list.get(0) instanceof CreativeTabsScreenPage) {
                        for (CreativeTabsScreenPage page : (List<CreativeTabsScreenPage>) list) {
                            if (page.getVisibleTabs().contains(tab)) {
                                screen.setCurrentPage(page);
                                break;
                            }
                        }
                        break;
                    }
                }
            }
            for (Method method : CreativeModeInventoryScreen.class.getDeclaredMethods()) {
                if (method.getParameterCount() == 1
                        && method.getParameterTypes()[0] == CreativeModeTab.class
                        && method.getReturnType() == void.class) {
                    method.setAccessible(true);
                    method.invoke(screen, tab);
                    return;
                }
            }
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException("Failed to select AE2: Souls creative tab", ex);
        }
    }

    private static void moveCursorToGui(Minecraft mc, double guiX, double guiY) {
        try {
            double winX = guiX * mc.getWindow().getScreenWidth() / mc.getWindow().getGuiScaledWidth();
            double winY = guiY * mc.getWindow().getScreenHeight() / mc.getWindow().getGuiScaledHeight();
            Method onMove = null;
            for (Method method : MouseHandler.class.getDeclaredMethods()) {
                Class<?>[] params = method.getParameterTypes();
                if (params.length == 3
                        && params[0] == long.class
                        && params[1] == double.class
                        && params[2] == double.class
                        && method.getReturnType() == void.class
                        && method.getName().equals("onMove")) {
                    onMove = method;
                    break;
                }
            }
            if (onMove != null) {
                onMove.setAccessible(true);
                onMove.invoke(mc.mouseHandler, mc.getWindow().getWindow(), winX, winY);
            }
        } catch (ReflectiveOperationException ex) {
            LOGGER.warn("Failed to move cursor to ({}, {})", guiX, guiY, ex);
        }
    }

    private static void confirmScreenProceed(Screen screen) {
        for (var listener : screen.children()) {
            if (listener instanceof Button btn) {
                String label = btn.getMessage().getString().toLowerCase();
                if (!label.contains("back") && !label.contains("cancel") && !label.equals("no")) {
                    btn.onPress();
                    return;
                }
            }
        }
    }

    private static void deleteRecursively(Path dir) {
        if (!Files.exists(dir)) {
            return;
        }
        try (var walk = Files.walk(dir)) {
            walk.sorted(Comparator.reverseOrder()).forEach(path -> {
                try {
                    Files.deleteIfExists(path);
                } catch (IOException ignored) {
                }
            });
        } catch (IOException ignored) {
        }
    }
}
