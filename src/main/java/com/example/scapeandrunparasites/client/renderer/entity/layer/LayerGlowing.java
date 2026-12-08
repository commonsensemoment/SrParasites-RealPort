package com.example.scapeandrunparasites.client.renderer.entity.layer;

import com.example.scapeandrunparasites.client.renderer.RenderMalleable;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPMalleable;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.RenderState;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.client.renderer.entity.model.EntityModel;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class LayerGlowing<T extends EntityPMalleable, M extends EntityModel<T>> extends LayerRenderer<T, M> {
    protected final RenderMalleable<T, M> entity;

    private static final RenderState.TransparencyState ALPHA_ADDITIVE = new RenderState.TransparencyState(
            "srp_alpha_additive",
            () -> {
                RenderSystem.enableBlend();
                RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
            },
            () -> {
                RenderSystem.disableBlend();
                RenderSystem.defaultBlendFunc();
            }
    );

    public LayerGlowing(RenderMalleable<T, M> parasite) {
        super(parasite);
        this.entity = parasite;
    }

    private static RenderType getGlowRenderType(ResourceLocation texture) {
        RenderType.State state = RenderType.State.builder()
                .setTextureState(new RenderState.TextureState(texture, false, false))
                .setTransparencyState(ALPHA_ADDITIVE)
                .setWriteMaskState(new RenderState.WriteMaskState(true, false))
                .setFogState(new RenderState.FogState("no_fog", RenderSystem::disableFog, RenderSystem::enableFog))
                .createCompositeState(false);
        return RenderType.create("srp_glow", DefaultVertexFormats.NEW_ENTITY, 7, 256, false, true, state);
    }

    @Override
    public void render(MatrixStack matrixStackIn, IRenderTypeBuffer bufferIn, int packedLightIn, T entitylivingbaseIn, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        ResourceLocation glowTexture = this.entity.getGlowTexture(this.entity.getBaseTexture(entitylivingbaseIn));
        IVertexBuilder ivertexbuilder = bufferIn.getBuffer(getGlowRenderType(glowTexture));
        this.getParentModel().renderToBuffer(matrixStackIn, ivertexbuilder, 15728640, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
    }
}
