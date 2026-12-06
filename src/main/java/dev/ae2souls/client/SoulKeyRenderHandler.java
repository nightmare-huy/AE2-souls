package dev.ae2souls.client;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import appeng.api.client.AEKeyRenderHandler;
import appeng.client.gui.style.Blitter;

import dev.ae2souls.AE2Souls;
import dev.ae2souls.ae2.SoulKey;

@OnlyIn(Dist.CLIENT)
public final class SoulKeyRenderHandler implements AEKeyRenderHandler<SoulKey> {
    private static final ResourceLocation SOUL_SPRITE = AE2Souls.id("block/soul");
    private static final ResourceLocation SOUL_GUI_TEXTURE = AE2Souls.id("textures/block/soul.png");

    @Override
    public void drawInGui(Minecraft minecraft, GuiGraphics guiGraphics, int x, int y, SoulKey stack) {
        Blitter.texture(SOUL_GUI_TEXTURE, 16, 16)
                .src(0, 0, 16, 16)
                .dest(x, y, 16, 16)
                .blit(guiGraphics);
    }

    @Override
    public void drawOnBlockFace(PoseStack poseStack, MultiBufferSource buffers, SoulKey what, float scale,
            int combinedLight, Level level) {
        var sprite = Minecraft.getInstance()
                .getTextureAtlas(TextureAtlas.LOCATION_BLOCKS)
                .apply(SOUL_SPRITE);

        poseStack.pushPose();
        poseStack.translate(0, 0, 0.01f);

        var buffer = buffers.getBuffer(RenderType.cutout());
        float adjustedScale = scale - 0.05f;
        float x0 = -adjustedScale / 2.0f;
        float y0 = adjustedScale / 2.0f;
        float x1 = adjustedScale / 2.0f;
        float y1 = -adjustedScale / 2.0f;

        var transform = poseStack.last().pose();
        buffer.addVertex(transform, x0, y1, 0)
                .setColor(0xFFFFFFFF)
                .setUv(sprite.getU0(), sprite.getV1())
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(combinedLight)
                .setNormal(0, 0, 1);
        buffer.addVertex(transform, x1, y1, 0)
                .setColor(0xFFFFFFFF)
                .setUv(sprite.getU1(), sprite.getV1())
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(combinedLight)
                .setNormal(0, 0, 1);
        buffer.addVertex(transform, x1, y0, 0)
                .setColor(0xFFFFFFFF)
                .setUv(sprite.getU1(), sprite.getV0())
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(combinedLight)
                .setNormal(0, 0, 1);
        buffer.addVertex(transform, x0, y0, 0)
                .setColor(0xFFFFFFFF)
                .setUv(sprite.getU0(), sprite.getV0())
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(combinedLight)
                .setNormal(0, 0, 1);

        poseStack.popPose();
    }

    @Override
    public Component getDisplayName(SoulKey stack) {
        return stack.getDisplayName();
    }
}
