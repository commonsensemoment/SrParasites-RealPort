package com.example.scapeandrunparasites.client.renderer.entity.misc;

import com.example.scapeandrunparasites.client.model.ModelSRP;
import com.example.scapeandrunparasites.client.model.entity.misc.ModelBombHost;
import com.example.scapeandrunparasites.client.model.entity.misc.ModelBombJinjo;
import com.example.scapeandrunparasites.client.model.entity.misc.ModelBombOmboo;
import com.example.scapeandrunparasites.entity.projectile.EntityBomb;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.vector.Vector3f;

public class RenderBomb extends EntityRenderer<EntityBomb> {
    protected ModelSRP<EntityBomb> modelO = new ModelBombOmboo();
    protected ModelSRP<EntityBomb> modelH = new ModelBombHost();
    protected ModelSRP<EntityBomb> modelJ = new ModelBombJinjo();
    public static final ResourceLocation TEXTUREO = new ResourceLocation("srparasites:textures/entity/monster/bombo.png");
    public static final ResourceLocation TEXTUREH = new ResourceLocation("srparasites:textures/entity/monster/bombh.png");
    public static final ResourceLocation TEXTUREJ = new ResourceLocation("srparasites:textures/entity/monster/bombj.png");

    public RenderBomb(EntityRendererManager manager) {
        super(manager);
        this.shadowRadius = 0.5F;
    }

    @Override
    public ResourceLocation getTextureLocation(EntityBomb entity) {
        switch (entity.getSkin()) {
            case 0:
                return TEXTUREO;
            case 1:
                return TEXTUREH;
            case 2:
                return TEXTUREJ;
            case 3:
                return TEXTUREJ;
            default:
                return TEXTUREO;
        }
    }

    @Override
    public void render(EntityBomb entity, float entityYaw, float partialTicks, MatrixStack matrixStackIn, IRenderTypeBuffer bufferIn, int packedLightIn) {
        ModelSRP<EntityBomb> activeModel;
        switch (entity.getSkin()) {
            case 0:
                activeModel = this.modelO;
                break;
            case 1:
                activeModel = this.modelH;
                break;
            case 2:
                activeModel = this.modelJ;
                break;
            case 3:
                activeModel = this.modelJ;
                break;
            default:
                activeModel = null;
        }

        if (activeModel != null) {
            matrixStackIn.pushPose();
            matrixStackIn.translate(0.0D, 1.5D, 0.0D);
            matrixStackIn.mulPose(Vector3f.ZP.rotationDegrees(180.0F));
            activeModel.setupAnim(entity, 0.0F, 0.0F, (float)entity.tickCount, entity.yRot, entity.xRot);
            IVertexBuilder ivertexbuilder = bufferIn.getBuffer(activeModel.renderType(this.getTextureLocation(entity)));
            activeModel.renderToBuffer(matrixStackIn, ivertexbuilder, packedLightIn, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
            matrixStackIn.popPose();
        }

        super.render(entity, entityYaw, partialTicks, matrixStackIn, bufferIn, packedLightIn);
    }
}
