package dev.ae2souls.ae2;

import java.util.List;

import com.buuz135.industrialforegoingsouls.IndustrialForegoingSouls;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import appeng.api.stacks.AEKey;
import appeng.api.stacks.AEKeyType;

import dev.ae2souls.AE2Souls;

public final class SoulKey extends AEKey {
    public static final ResourceLocation ID = AE2Souls.id("soul");
    public static final SoulKey INSTANCE = new SoulKey();

    public static final MapCodec<SoulKey> MAP_CODEC = MapCodec.unit(INSTANCE);
    public static final Codec<SoulKey> CODEC = MAP_CODEC.codec();
    public static final StreamCodec<RegistryFriendlyByteBuf, SoulKey> STREAM_CODEC = StreamCodec.unit(INSTANCE);

    private static final int HASH_CODE = ID.hashCode();

    private SoulKey() {
    }

    @Override
    public AEKeyType getType() {
        return SoulKeyType.INSTANCE;
    }

    @Override
    public AEKey dropSecondary() {
        return this;
    }

    @Override
    public CompoundTag toTag(HolderLookup.Provider registries) {
        return new CompoundTag();
    }

    @Override
    public Object getPrimaryKey() {
        return this;
    }

    @Override
    public ResourceLocation getId() {
        return ID;
    }

    @Override
    public String getModId() {
        return IndustrialForegoingSouls.MOD_ID;
    }

    @Override
    public void addDrops(long amount, List<ItemStack> drops, Level level, BlockPos pos) {
        // Souls are non-item ethereal resources and do not drop as items when broken.
    }

    @Override
    protected Component computeDisplayName() {
        return Component.translatable("key.ae2souls.soul");
    }

    @Override
    public boolean hasComponents() {
        return false;
    }

    @Override
    public void writeToPacket(RegistryFriendlyByteBuf data) {
        // Singleton key needs no extra payload.
    }

    public static SoulKey fromPacket(RegistryFriendlyByteBuf data) {
        return INSTANCE;
    }

    @Override
    public boolean equals(Object obj) {
        return this == obj || obj instanceof SoulKey;
    }

    @Override
    public int hashCode() {
        return HASH_CODE;
    }

    @Override
    public String toString() {
        return "SoulKey{" + ID + "}";
    }
}
