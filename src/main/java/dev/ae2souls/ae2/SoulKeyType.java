package dev.ae2souls.ae2;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import appeng.api.stacks.AEKey;
import appeng.api.stacks.AEKeyType;

import dev.ae2souls.AE2Souls;
import dev.ae2souls.AE2SoulsConfig;

public final class SoulKeyType extends AEKeyType {
    public static final ResourceLocation ID = AE2Souls.id("souls");
    public static final SoulKeyType INSTANCE = new SoulKeyType();

    private SoulKeyType() {
        super(ID, SoulKey.class, Component.translatable("keyType.ae2souls.souls"));
    }

    @Override
    public MapCodec<? extends AEKey> codec() {
        return SoulKey.MAP_CODEC;
    }

    @Override
    public int getAmountPerOperation() {
        return AE2SoulsConfig.getSoulsPerOperation();
    }

    @Override
    public int getAmountPerByte() {
        return AE2SoulsConfig.getSoulsPerByte();
    }

    @Override
    public AEKey readFromPacket(RegistryFriendlyByteBuf input) {
        return SoulKey.fromPacket(input);
    }

    @Override
    public AEKey loadKeyFromTag(HolderLookup.Provider registries, CompoundTag tag) {
        return SoulKey.INSTANCE;
    }
}
