package dev.ae2souls.data;

import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;

import dev.ae2souls.AE2Souls;
import dev.ae2souls.registry.AE2SoulsItems;

public class AE2SoulsLanguageProvider extends LanguageProvider {
    private final String locale;

    public AE2SoulsLanguageProvider(PackOutput output, String locale) {
        super(output, AE2Souls.MOD_ID, locale);
        this.locale = locale;
    }

    @Override
    protected void addTranslations() {
        if ("ru_ru".equals(locale)) {
            add("itemGroup.ae2souls", "AE2: Души");
            add("key.ae2souls.soul", "Душа");
            add("keyType.ae2souls.souls", "Души");
            add(AE2SoulsItems.SOUL_CELL_HOUSING.get(), "МЭ корпус ячейки душ");
            add(AE2SoulsItems.SOUL_STORAGE_CELL_1K.get(), "1К МЭ ячейка хранения душ");
            add(AE2SoulsItems.SOUL_STORAGE_CELL_4K.get(), "4К МЭ ячейка хранения душ");
            add(AE2SoulsItems.SOUL_STORAGE_CELL_16K.get(), "16К МЭ ячейка хранения душ");
            add(AE2SoulsItems.SOUL_STORAGE_CELL_64K.get(), "64К МЭ ячейка хранения душ");
            add(AE2SoulsItems.SOUL_STORAGE_CELL_256K.get(), "256К МЭ ячейка хранения душ");
        } else {
            add("itemGroup.ae2souls", "AE2: Souls");
            add("key.ae2souls.soul", "Soul");
            add("keyType.ae2souls.souls", "Souls");
            add(AE2SoulsItems.SOUL_CELL_HOUSING.get(), "ME Soul Cell Housing");
            add(AE2SoulsItems.SOUL_STORAGE_CELL_1K.get(), "1k ME Soul Storage Cell");
            add(AE2SoulsItems.SOUL_STORAGE_CELL_4K.get(), "4k ME Soul Storage Cell");
            add(AE2SoulsItems.SOUL_STORAGE_CELL_16K.get(), "16k ME Soul Storage Cell");
            add(AE2SoulsItems.SOUL_STORAGE_CELL_64K.get(), "64k ME Soul Storage Cell");
            add(AE2SoulsItems.SOUL_STORAGE_CELL_256K.get(), "256k ME Soul Storage Cell");
        }
    }
}
