package dev.ae2souls.data;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

import com.buuz135.industrial.module.ModuleCore;
import com.buuz135.industrial.recipe.DissolutionChamberRecipe;
import com.buuz135.industrial.utils.IndustrialTags;
import com.buuz135.industrialforegoingsouls.IndustrialForegoingSouls;

import net.minecraft.advancements.AdvancementRequirements;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.critereon.RecipeUnlockedTrigger;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.registries.DeferredItem;

import appeng.core.definitions.AEBlocks;
import appeng.core.definitions.AEItems;
import appeng.recipes.game.StorageCellDisassemblyRecipe;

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
        var soulPipe = IndustrialForegoingSouls.SOUL_PIPE_BLOCK.block().get();
        var soulSurge = IndustrialForegoingSouls.SOUL_SURGE_BLOCK.block().get();
        var pinkSlimeIngot = ModuleCore.PINK_SLIME_INGOT.get();

        // Housing requires Dissolution Chamber with Simple Machine Frame, Pink Slime Ingots, Soul Pipes, and Pink Slime
        dissolutionRecipe(
                output,
                "soul_cell_housing",
                List.of(
                        Ingredient.of(AEBlocks.QUARTZ_GLASS),
                        Ingredient.of(IndustrialTags.Items.PLASTIC),
                        Ingredient.of(AEBlocks.QUARTZ_GLASS),
                        Ingredient.of(pinkSlimeIngot),
                        Ingredient.of(pinkSlimeIngot),
                        Ingredient.of(soulPipe),
                        Ingredient.of(IndustrialTags.Items.MACHINE_FRAME_SIMPLE),
                        Ingredient.of(soulPipe)),
                new FluidStack(ModuleCore.PINK_SLIME.getSourceFluid().get(), 500),
                300,
                new ItemStack(housing));

        // 1k cell: Plastic + Soul Pipe + Iron Gear + Echo Shard + Housing + 1k Component
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AE2SoulsItems.SOUL_STORAGE_CELL_1K.get())
                .pattern("PSP")
                .pattern("GCG")
                .pattern("EHE")
                .define('P', IndustrialTags.Items.PLASTIC)
                .define('S', soulPipe)
                .define('G', IndustrialTags.Items.GEAR_IRON)
                .define('C', AEItems.CELL_COMPONENT_1K)
                .define('E', Items.ECHO_SHARD)
                .define('H', housing)
                .unlockedBy("has_soul_cell_housing", has(housing))
                .unlockedBy("has_cell_component_1k", has(AEItems.CELL_COMPONENT_1K))
                .save(output, AE2Souls.id("soul_storage_cell_1k"));

        // 4k cell: Plastic + Soul Pipe + Gold Gear + Pink Slime Ingot + Housing + 4k Component
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AE2SoulsItems.SOUL_STORAGE_CELL_4K.get())
                .pattern("PSP")
                .pattern("GCG")
                .pattern("IHI")
                .define('P', IndustrialTags.Items.PLASTIC)
                .define('S', soulPipe)
                .define('G', IndustrialTags.Items.GEAR_GOLD)
                .define('C', AEItems.CELL_COMPONENT_4K)
                .define('I', pinkSlimeIngot)
                .define('H', housing)
                .unlockedBy("has_soul_cell_housing", has(housing))
                .unlockedBy("has_cell_component_4k", has(AEItems.CELL_COMPONENT_4K))
                .save(output, AE2Souls.id("soul_storage_cell_4k"));

        // 16k cell: Plastic + Simple Machine Frame + Diamond Gear + Soul Surge + Housing + 16k Component
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, AE2SoulsItems.SOUL_STORAGE_CELL_16K.get())
                .pattern("PFP")
                .pattern("GCG")
                .pattern("UHU")
                .define('P', IndustrialTags.Items.PLASTIC)
                .define('F', IndustrialTags.Items.MACHINE_FRAME_SIMPLE)
                .define('G', IndustrialTags.Items.GEAR_DIAMOND)
                .define('C', AEItems.CELL_COMPONENT_16K)
                .define('U', soulSurge)
                .define('H', housing)
                .unlockedBy("has_soul_cell_housing", has(housing))
                .unlockedBy("has_cell_component_16k", has(AEItems.CELL_COMPONENT_16K))
                .save(output, AE2Souls.id("soul_storage_cell_16k"));

        // 64k cell: Dissolution Chamber with Advanced Machine Frame, Pink Slime Ingots, Soul Surge, Sculk Catalyst, and Pink Slime
        dissolutionRecipe(
                output,
                "soul_storage_cell_64k",
                List.of(
                        Ingredient.of(soulSurge),
                        Ingredient.of(IndustrialTags.Items.MACHINE_FRAME_ADVANCED),
                        Ingredient.of(Blocks.SCULK_CATALYST),
                        Ingredient.of(pinkSlimeIngot),
                        Ingredient.of(pinkSlimeIngot),
                        Ingredient.of(IndustrialTags.Items.GEAR_DIAMOND),
                        Ingredient.of(housing),
                        Ingredient.of(AEItems.CELL_COMPONENT_64K.asItem())),
                new FluidStack(ModuleCore.PINK_SLIME.getSourceFluid().get(), 1000),
                400,
                new ItemStack(AE2SoulsItems.SOUL_STORAGE_CELL_64K.get()));

        // 256k cell: Dissolution Chamber with Supreme Machine Frame, Soul Surges, Pink Slime Ingots, Diamond Gear, and Ether Gas
        dissolutionRecipe(
                output,
                "soul_storage_cell_256k",
                List.of(
                        Ingredient.of(soulSurge),
                        Ingredient.of(IndustrialTags.Items.MACHINE_FRAME_SUPREME),
                        Ingredient.of(soulSurge),
                        Ingredient.of(pinkSlimeIngot),
                        Ingredient.of(pinkSlimeIngot),
                        Ingredient.of(IndustrialTags.Items.GEAR_DIAMOND),
                        Ingredient.of(housing),
                        Ingredient.of(AEItems.CELL_COMPONENT_256K.asItem())),
                new FluidStack(ModuleCore.ETHER.getSourceFluid().get(), 500),
                600,
                new ItemStack(AE2SoulsItems.SOUL_STORAGE_CELL_256K.get()));

        // Keep disassembly so inserted AE2 components can be reclaimed without bypassing IF tier crafting
        var tiers = List.of(
                new CellTier(AE2SoulsItems.SOUL_STORAGE_CELL_1K, AEItems.CELL_COMPONENT_1K),
                new CellTier(AE2SoulsItems.SOUL_STORAGE_CELL_4K, AEItems.CELL_COMPONENT_4K),
                new CellTier(AE2SoulsItems.SOUL_STORAGE_CELL_16K, AEItems.CELL_COMPONENT_16K),
                new CellTier(AE2SoulsItems.SOUL_STORAGE_CELL_64K, AEItems.CELL_COMPONENT_64K),
                new CellTier(AE2SoulsItems.SOUL_STORAGE_CELL_256K, AEItems.CELL_COMPONENT_256K));
        for (var tier : tiers) {
            var inputCell = tier.cell().get();
            var inputId = tier.cell().getId();
            var returnedComponent = tier.component().asItem();
            output.accept(
                    inputId.withPrefix("cell_upgrade/"),
                    new StorageCellDisassemblyRecipe(
                            inputCell,
                            List.of(new ItemStack(housing), new ItemStack(returnedComponent))),
                    null);
        }
    }

    private static void dissolutionRecipe(
            RecipeOutput output,
            String name,
            List<Ingredient> inputs,
            FluidStack inputFluid,
            int processingTime,
            ItemStack result) {
        var recipeId = AE2Souls.id("dissolution_chamber/" + name);
        var advancement = output.advancement()
                .addCriterion("has_the_recipe", RecipeUnlockedTrigger.unlocked(recipeId))
                .rewards(AdvancementRewards.Builder.recipe(recipeId))
                .requirements(AdvancementRequirements.Strategy.OR)
                .build(recipeId);
        output.accept(
                recipeId,
                new DissolutionChamberRecipe(inputs, inputFluid, processingTime, Optional.of(result), Optional.empty()),
                advancement);
    }

    private record CellTier(DeferredItem<SoulStorageCell> cell, ItemLike component) {
    }
}
