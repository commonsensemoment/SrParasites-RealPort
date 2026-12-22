package com.example.scapeandrunparasites.client.model.entity.misc;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.example.scapeandrunparasites.client.model.ModelSRP;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;

public class ModelOrbVoid extends ModelSRP<EntityOrbVoid> {
    public ModelRenderer mainbody;
    public ModelRenderer kd;
    public ModelRenderer kd_1;
    public ModelRenderer mainbody_1;
    public ModelRenderer mainbody_2;

    public ModelOrbVoid() {
        this.texWidth = 128;
        this.texHeight = 128;
        this.kd = new ModelRenderer(this, 0, 0);
        this.kd.setPos(0.0F, 28.0F, 0.0F);
        this.kd.addBox(0.0F, 0.0F, 0.0F, 1, 1, 1, 0.0F);
        this.setRotateAngle(this.kd, ((float)Math.PI / 4F), 0.0F, 0.0F);
        this.mainbody_1 = new ModelRenderer(this, 48, 16);
        this.mainbody_1.setPos(0.0F, 0.0F, 0.0F);
        this.mainbody_1.addBox(-8.0F, -12.0F, -8.0F, 16, 16, 16, 0.0F);
        this.setRotateAngle(this.mainbody_1, 0.0F, ((float)Math.PI / 4F), 0.0F);
        this.mainbody = new ModelRenderer(this, 0, 0);
        this.mainbody.setPos(0.0F, 28.0F, 0.0F);
        this.mainbody.addBox(-8.0F, -12.0F, -8.0F, 16, 16, 16, 0.0F);
        this.mainbody_2 = new ModelRenderer(this, 0, 32);
        this.mainbody_2.setPos(0.0F, 0.0F, 0.0F);
        this.mainbody_2.addBox(-8.0F, -12.0F, -8.0F, 16, 16, 16, 0.0F);
        this.setRotateAngle(this.mainbody_2, 0.0F, ((float)Math.PI / 4F), 0.0F);
        this.kd_1 = new ModelRenderer(this, 4, 0);
        this.kd_1.setPos(0.0F, 28.0F, 0.0F);
        this.kd_1.addBox(0.0F, 0.0F, 0.0F, 1, 1, 1, 0.0F);
        this.setRotateAngle(this.kd_1, (-(float)Math.PI / 4F), 0.0F, 0.0F);
        this.kd.addChild(this.mainbody_1);
        this.kd_1.addChild(this.mainbody_2);
    }

    @Override
    public void renderToBuffer(MatrixStack matrixStackIn, IVertexBuilder bufferIn, int packedLightIn, int packedOverlayIn, float red, float green, float blue, float alpha) {
        float scale = 0.5F;
        float pivotX = this.mainbody.x / 16.0F;
        float pivotY = this.mainbody.y / 16.0F;
        float pivotZ = this.mainbody.z / 16.0F;
        matrixStackIn.pushPose();
        matrixStackIn.translate(pivotX, pivotY, pivotZ);
        matrixStackIn.scale(scale, scale, scale);
        matrixStackIn.translate(-pivotX, -pivotY, -pivotZ);
        this.mainbody.render(matrixStackIn, bufferIn, packedLightIn, packedOverlayIn, red, green, blue, alpha);
        matrixStackIn.popPose();
    }

     @Override
     public void setupAnim(EntityOrbVoid entityIn, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
         float f1 = -0.35F;
         this.mainbody.y = 28.0F + f1 * 16.0F;
         this.kd.y = 28.0F + f1 * 16.0F;
         this.kd_1.y = 28.0F + f1 * 16.0F;
     }
}
