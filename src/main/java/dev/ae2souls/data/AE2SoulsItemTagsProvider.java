package dev.ae2souls.data;

import java.util.concurrent.CompletableFuture;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import dev.ae2souls.AE2Souls;
import dev.ae2souls.registry.AE2SoulsItems;
import dev.ae2souls.registry.AE2SoulsTags;

public class AE2SoulsItemTagsProvider extends ItemTagsProvider {
    public AE2SoulsItemTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider,
            CompletableFuture<TagLookup<Block>> blockTags, ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, blockTags, AE2Souls.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        var modCellTag = tag(AE2SoulsTags.Items.SOUL_STORAGE_CELLS);
        var commonCellTag = tag(AE2SoulsTags.Items.COMMON_STORAGE_CELLS);

        for (var cell : AE2SoulsItems.cells()) {
            modCellTag.add(cell.get());
            commonCellTag.add(cell.get());
        }
    }
}
