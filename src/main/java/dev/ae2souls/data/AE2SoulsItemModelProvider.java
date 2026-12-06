package dev.ae2souls.data;

import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import appeng.core.AppEng;

import dev.ae2souls.AE2Souls;
import dev.ae2souls.registry.AE2SoulsItems;

public class AE2SoulsItemModelProvider extends ItemModelProvider {
    private static final ResourceLocation STORAGE_CELL_LED = AppEng.makeId("item/storage_cell_led");

    public AE2SoulsItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, AE2Souls.MOD_ID, existingFileHelper);
        existingFileHelper.trackGenerated(STORAGE_CELL_LED, TEXTURE);
    }

    @Override
    protected void registerModels() {
        var housingPath = AE2SoulsItems.SOUL_CELL_HOUSING.getId().getPath();
        withExistingParent(housingPath, mcLoc("item/generated"))
                .texture("layer0", AE2Souls.id("item/" + housingPath));

        for (var cell : AE2SoulsItems.cells()) {
            var path = cell.getId().getPath();
            withExistingParent(path, mcLoc("item/generated"))
                    .texture("layer0", AE2Souls.id("item/" + path))
                    .texture("layer1", STORAGE_CELL_LED);
        }
    }
}
