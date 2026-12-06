package dev.ae2souls.ae2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonPrimitive;
import com.mojang.serialization.JsonOps;

import org.junit.jupiter.api.Test;

import io.netty.buffer.Unpooled;

import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.Items;

import appeng.api.behaviors.GenericSlotCapacities;
import appeng.api.config.FuzzyMode;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.AEKeyType;
import appeng.api.stacks.AEKeyTypes;

import dev.ae2souls.AE2Souls;
import dev.ae2souls.SoulConstants;

class SoulKeyAndCodecTest {
    private static final RegistryAccess REGISTRIES = RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY);

    @Test
    void keyTypeRegisteredAndRoundtrips() {
        assertTrue(AEKeyTypes.getAll().contains(SoulKeyType.INSTANCE));
        assertSame(SoulKeyType.INSTANCE, AEKeyTypes.get(SoulKeyType.ID));

        var encodedJson = AEKeyType.CODEC.encodeStart(JsonOps.INSTANCE, SoulKeyType.INSTANCE).getOrThrow();
        assertEquals(new JsonPrimitive("ae2souls:souls"), encodedJson);
        assertSame(SoulKeyType.INSTANCE, AEKeyType.CODEC.decode(JsonOps.INSTANCE, encodedJson).getOrThrow().getFirst());

        var encodedNbt = AEKeyType.CODEC.encodeStart(NbtOps.INSTANCE, SoulKeyType.INSTANCE).getOrThrow();
        assertEquals(StringTag.valueOf("ae2souls:souls"), encodedNbt);
        assertSame(SoulKeyType.INSTANCE, AEKeyType.CODEC.decode(NbtOps.INSTANCE, encodedNbt).getOrThrow().getFirst());

        var buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), REGISTRIES);
        AEKeyType.STREAM_CODEC.encode(buf, SoulKeyType.INSTANCE);
        assertSame(SoulKeyType.INSTANCE, AEKeyType.STREAM_CODEC.decode(buf));
    }

    @Test
    void keyPropertiesAndRoundtrips() {
        assertEquals(AE2Souls.id("soul"), SoulKey.INSTANCE.getId());
        assertEquals("industrialforegoingsouls", SoulKey.INSTANCE.getModId());
        assertSame(SoulKey.INSTANCE, SoulKey.INSTANCE.getPrimaryKey());
        assertSame(SoulKeyType.INSTANCE, SoulKey.INSTANCE.getType());
        assertTrue(SoulKey.INSTANCE.fuzzyEquals(SoulKey.INSTANCE, FuzzyMode.IGNORE_ALL));
        assertFalse(SoulKey.INSTANCE.fuzzyEquals(AEItemKey.of(Items.ECHO_SHARD), FuzzyMode.IGNORE_ALL));

        var expectedJson = GsonHelper.parse("{\"#t\":\"ae2souls:souls\"}");
        var encodedJson = AEKey.CODEC.encodeStart(JsonOps.INSTANCE, SoulKey.INSTANCE).getOrThrow();
        assertEquals(expectedJson, encodedJson);
        assertSame(SoulKey.INSTANCE, AEKey.CODEC.decode(JsonOps.INSTANCE, encodedJson).getOrThrow().getFirst());

        var expectedTag = new CompoundTag();
        expectedTag.putString("#t", "ae2souls:souls");
        var tag = SoulKey.INSTANCE.toTagGeneric(REGISTRIES);
        assertEquals(expectedTag, tag);
        assertSame(SoulKey.INSTANCE, AEKey.fromTagGeneric(REGISTRIES, tag));

        var buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), REGISTRIES);
        AEKey.STREAM_CODEC.encode(buf, SoulKey.INSTANCE);
        assertSame(SoulKey.INSTANCE, AEKey.STREAM_CODEC.decode(buf));
    }

    @Test
    void defaultsMatchWhenServerConfigNotLoaded() {
        assertEquals(SoulConstants.DEFAULT_SOULS_PER_BYTE, SoulKeyType.INSTANCE.getAmountPerByte());
        assertEquals(SoulConstants.DEFAULT_SOULS_PER_OPERATION, SoulKeyType.INSTANCE.getAmountPerOperation());
        assertEquals(SoulConstants.DEFAULT_SOUL_SLOT_CAPACITY,
                GenericSlotCapacities.getMap().get(SoulKeyType.INSTANCE));
    }
}
