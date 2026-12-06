package dev.ae2souls.data;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import com.buuz135.industrial.utils.IndustrialTags;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.registries.DeferredItem;

import appeng.core.definitions.AEBlocks;
import appeng.core.definitions.AEItems;
import appeng.recipes.game.StorageCellDisassemblyRecipe;
import appeng.recipes.game.StorageCellUpgradeRecipe;

import dev.ae2souls.AE2Souls;
import dev.ae2souls.item.SoulStorageCell;
import dev.ae2souls.registry.AE2SoulsItems;

public class AE2SoulsRecipeProvider extends RecipeProvider {
    public AE2SoulsRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected void buildRecipes(RecipeOutput output) {
        var housing = AE2SoulsItems.SOUL_CELL_HOUSING.get();

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, housing)
                .pattern("QRQ")
                .pattern("R R")
                .pattern("PEP")
                .define('Q', AEBlocks.QUARTZ_GLASS)
                .define('R', Tags.Items.DUSTS_REDSTONE)
                .define('P', IndustrialTags.Items.PLASTIC)
                .define('E', Items.ECHO_SHARD)
                .unlockedBy("has_echo_shard", has(Items.ECHO_SHARD))
                .unlockedBy("has_dusts/redstone", has(Tags.Items.DUSTS_REDSTONE))
                .save(output, AE2Souls.id("soul_cell_housing"));

        var tiers = List.of(
                new CellTier("1k", AE2SoulsItems.SOUL_STORAGE_CELL_1K, AEItems.CELL_COMPONENT_1K),
                new CellTier("4k", AE2SoulsItems.SOUL_STORAGE_CELL_4K, AEItems.CELL_COMPONENT_4K),
                new CellTier("16k", AE2SoulsItems.SOUL_STORAGE_CELL_16K, AEItems.CELL_COMPONENT_16K),
                new CellTier("64k", AE2SoulsItems.SOUL_STORAGE_CELL_64K, AEItems.CELL_COMPONENT_64K),
                new CellTier("256k", AE2SoulsItems.SOUL_STORAGE_CELL_256K, AEItems.CELL_COMPONENT_256K));

        for (var tier : tiers) {
            var cellItem = tier.cell().get();
            var componentItem = tier.component().asItem();
            var cellPath = tier.cell().getId().getPath();

            ShapedRecipeBuilder.shaped(RecipeCategory.MISC, cellItem)
                    .pattern("QRQ")
                    .pattern("RCR")
                    .pattern("PEP")
                    .define('Q', AEBlocks.QUARTZ_GLASS)
                    .define('R', Tags.Items.DUSTS_REDSTONE)
                    .define('C', componentItem)
                    .define('P', IndustrialTags.Items.PLASTIC)
                    .define('E', Items.ECHO_SHARD)
                    .unlockedBy("has_cell_component_" + tier.suffix(), has(componentItem))
                    .save(output, AE2Souls.id(cellPath));

            ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, cellItem)
                    .requires(housing)
                    .requires(componentItem)
                    .unlockedBy("has_soul_cell_housing", has(housing))
                    .unlockedBy("has_cell_component_" + tier.suffix(), has(componentItem))
                    .save(output, AE2Souls.id(cellPath + "_from_housing"));
        }

        buildUpgradeAndDisassemblyRecipes(output, tiers, housing);
    }

    private void buildUpgradeAndDisassemblyRecipes(RecipeOutput output, List<CellTier> tiers, Item housing) {
        for (int i = 0; i < tiers.size(); i++) {
            var fromTier = tiers.get(i);
            var inputCell = fromTier.cell().get();
            var inputId = fromTier.cell().getId();
            var returnedComponent = fromTier.component().asItem();

            output.accept(
                    inputId.withPrefix("cell_upgrade/"),
                    new StorageCellDisassemblyRecipe(
                            inputCell,
                            List.of(new ItemStack(housing), new ItemStack(returnedComponent))),
                    null);

            for (int j = i + 1; j < tiers.size(); j++) {
                var toTier = tiers.get(j);
                var resultCell = toTier.cell().get();
                var inputComponent = toTier.component().asItem();

                var recipeId = inputId.withPath(path -> "upgrade/" + path + "_to_" + toTier.suffix());
                output.accept(
                        recipeId,
                        new StorageCellUpgradeRecipe(inputCell, inputComponent, resultCell, returnedComponent),
                        null);
            }
        }
    }

    private record CellTier(String suffix, DeferredItem<SoulStorageCell> cell, ItemLike component) {
    }
}
