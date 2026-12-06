package dev.ae2souls.data;

import net.neoforged.neoforge.data.event.GatherDataEvent;

public final class AE2SoulsDataGenerators {
    private AE2SoulsDataGenerators() {
    }

    public static void onGatherData(GatherDataEvent event) {
        var generator = event.getGenerator();
        var packOutput = generator.getPackOutput();
        var lookupProvider = event.getLookupProvider();
        var existingFileHelper = event.getExistingFileHelper();

        var blockTagsProvider = new AE2SoulsBlockTagsProvider(packOutput, lookupProvider, existingFileHelper);
        generator.addProvider(event.includeServer(), blockTagsProvider);
        generator.addProvider(event.includeServer(), new AE2SoulsItemTagsProvider(
                packOutput, lookupProvider, blockTagsProvider.contentsGetter(), existingFileHelper));
        generator.addProvider(event.includeServer(), new AE2SoulsRecipeProvider(packOutput, lookupProvider));

        generator.addProvider(event.includeClient(), new AE2SoulsItemModelProvider(packOutput, existingFileHelper));
        generator.addProvider(event.includeClient(), new AE2SoulsLanguageProvider(packOutput, "en_us"));
        generator.addProvider(event.includeClient(), new AE2SoulsLanguageProvider(packOutput, "ru_ru"));
    }
}
