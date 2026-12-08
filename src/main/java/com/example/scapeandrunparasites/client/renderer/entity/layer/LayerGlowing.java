package com.example.scapeandrunparasites.client.renderer.entity.layer;

import com.example.scapeandrunparasites.client.renderer.RenderMalleable;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPMalleable;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.client.renderer.entity.model.EntityModel;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class LayerGlowing<T extends EntityPMalleable, M extends EntityModel<T>> extends LayerRenderer<T, M> {
    protected final RenderMalleable<T, M> entity;

    public LayerGlowing(RenderMalleable<T, M> parasite) {
        super(parasite);
        this.entity = parasite;
    }

    @Override
    public void render(MatrixStack matrixStackIn, IRenderTypeBuffer bufferIn, int packedLightIn, T entitylivingbaseIn, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        // 1.12: additive blend (ONE, ONE) + full-bright lightmap (240, 240) -> RenderType.eyes + FULL_BRIGHT
        ResourceLocation glowTexture = this.entity.getGlowTexture(this.entity.getBaseTexture(entitylivingbaseIn));
        IVertexBuilder ivertexbuilder = bufferIn.getBuffer(RenderType.eyes(glowTexture));
        this.getParentModel().renderToBuffer(matrixStackIn, ivertexbuilder, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
    }
}
