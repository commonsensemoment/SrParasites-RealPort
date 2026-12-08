package com.example.scapeandrunparasites.client.renderer.entity.layer;

import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.IEntityRenderer;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.client.renderer.entity.model.EntityModel;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.ResourceLocation;

public class LayerSnow<T extends EntityParasiteBase, M extends EntityModel<T>> extends LayerRenderer<T, M> {
    private final ResourceLocation LAYER;

    public LayerSnow(IEntityRenderer<T, M> in, ResourceLocation l, double x, double y, double z) {
        super(in);
        this.LAYER = l;
    }

    @Override
    public void render(MatrixStack matrixStackIn, IRenderTypeBuffer bufferIn, int packedLightIn, T entitylivingbaseIn, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
        if (entitylivingbaseIn.getColdL()) {
            // 1.12: blend enabled, normal lighting, same model drawn again with the snow texture
            IVertexBuilder ivertexbuilder = bufferIn.getBuffer(RenderType.entityTranslucent(this.LAYER));
            this.getParentModel().renderToBuffer(matrixStackIn, ivertexbuilder, packedLightIn, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
        }
    }
}
