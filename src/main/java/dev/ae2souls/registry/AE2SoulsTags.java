package dev.ae2souls.registry;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

import dev.ae2souls.AE2Souls;

public final class AE2SoulsTags {
    private AE2SoulsTags() {
    }

    public static final class Items {
        public static final TagKey<Item> SOUL_STORAGE_CELLS = ItemTags.create(AE2Souls.id("soul_storage_cells"));
        public static final TagKey<Item> COMMON_STORAGE_CELLS = ItemTags.create(
                ResourceLocation.fromNamespaceAndPath("c", "storage_cells"));

        private Items() {
        }
    }
}
