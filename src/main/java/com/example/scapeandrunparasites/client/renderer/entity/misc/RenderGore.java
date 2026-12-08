package com.example.scapeandrunparasites.client.renderer.entity.misc;

import com.example.scapeandrunparasites.client.model.ModelSRP;
import com.example.scapeandrunparasites.client.model.entity.misc.ModelGore;
import com.example.scapeandrunparasites.entity.projectile.EntityGore;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.vector.Vector3f;

public class RenderGore extends EntityRenderer<EntityGore> {
    protected ModelSRP<EntityGore> model = new ModelGore();
    public static final ResourceLocation TEXTURES = new ResourceLocation("srparasites:textures/entity/monster/gore.png");

    public RenderGore(EntityRendererManager manager) {
        super(manager);
        this.shadowRadius = 0.1F;
    }

    @Override
    public ResourceLocation getTextureLocation(EntityGore entity) {
        return TEXTURES;
    }

    @Override
    public void render(EntityGore entity, float entityYaw, float partialTicks, MatrixStack matrixStackIn, IRenderTypeBuffer bufferIn, int packedLightIn) {
        matrixStackIn.pushPose();
        matrixStackIn.translate(0.0D, 1.5D, 0.0D);
        matrixStackIn.mulPose(Vector3f.ZP.rotationDegrees(180.0F));
        this.model.setupAnim(entity, 0.0F, 0.0F, (float)entity.tickCount, entity.yRot, entity.xRot);
        IVertexBuilder ivertexbuilder = bufferIn.getBuffer(this.model.renderType(TEXTURES));
        this.model.renderToBuffer(matrixStackIn, ivertexbuilder, packedLightIn, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
        matrixStackIn.popPose();
        super.render(entity, entityYaw, partialTicks, matrixStackIn, bufferIn, packedLightIn);
    }
}
