package com.example.scapeandrunparasites.client.model.entity.misc;

import com.example.scapeandrunparasites.client.model.ModelSRP;
import com.example.scapeandrunparasites.entity.monster.EntityTendril;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.util.math.MathHelper;

public class ModelTendrilBano extends ModelSRP<EntityTendril> {
    public ModelRenderer mainbody;
    public ModelRenderer jointMLT0;
    public ModelRenderer JD;
    public ModelRenderer tacle;
    public ModelRenderer jointMLT1;
    public ModelRenderer tacle_1;
    public ModelRenderer jointMLT2;
    public ModelRenderer tacle_2;
    public ModelRenderer jointMLT3;
    public ModelRenderer tacle_3;
    public ModelRenderer jointMLT4;
    public ModelRenderer tacle_4;
    public ModelRenderer jointMLT5;
    public ModelRenderer tacle_5;
    public ModelRenderer jointMLT6;
    public ModelRenderer tacle_6;

    public ModelTendrilBano() {
        this.texWidth = 100;
        this.texHeight = 64;
        this.tacle_1 = new ModelRenderer(this, 19, 0);
        this.tacle_1.setPos(0.0F, -1.0F, 1.0F);
        this.tacle_1.addBox(-2.0F, -3.0F, -2.0F, 4, 6, 19, 0.0F);
        this.setRotateAngle(this.tacle_1, -0.4712389F, 0.0F, 0.0F);
        this.tacle_5 = new ModelRenderer(this, 54, 30);
        this.tacle_5.setPos(0.0F, 0.0F, 0.0F);
        this.tacle_5.addBox(-2.0F, -2.0F, -1.0F, 4, 4, 11, 0.0F);
        this.setRotateAngle(this.tacle_5, -1.3089969F, 0.0F, 0.0F);
        this.tacle_6 = new ModelRenderer(this, 73, 34);
        this.tacle_6.setPos(0.0F, 0.0F, 0.0F);
        this.tacle_6.addBox(-1.0F, -1.0F, -1.0F, 2, 2, 11, 0.0F);
        this.setRotateAngle(this.tacle_6, -0.89011794F, 0.0F, 0.0F);
        this.jointMLT5 = new ModelRenderer(this, 50, 0);
        this.jointMLT5.setPos(0.0F, 0.0F, 17.0F);
        this.jointMLT5.addBox(-0.5F, -0.5F, -0.5F, 1, 1, 1, 0.0F);
        this.tacle = new ModelRenderer(this, 0, 0);
        this.tacle.setPos(0.0F, 0.0F, 0.0F);
        this.tacle.addBox(-3.0F, -3.0F, -2.0F, 6, 6, 13, 0.0F);
        this.setRotateAngle(this.tacle, 0.0F, 0.0F, (float)Math.PI);
        this.tacle_3 = new ModelRenderer(this, 0, 25);
        this.tacle_3.setPos(0.0F, 0.0F, 0.0F);
        this.tacle_3.addBox(-2.0F, -2.0F, -1.0F, 4, 4, 18, 0.0F);
        this.setRotateAngle(this.tacle_3, -0.9773844F, 0.0F, 0.0F);
        this.JD = new ModelRenderer(this, 8, 0);
        this.JD.setPos(0.0F, 0.0F, 0.0F);
        this.JD.addBox(-0.5F, -0.5F, -0.5F, 1, 1, 1, 0.0F);
        this.jointMLT3 = new ModelRenderer(this, 33, 0);
        this.jointMLT3.setPos(0.0F, 0.0F, 18.0F);
        this.jointMLT3.addBox(-0.5F, -0.5F, -0.5F, 1, 1, 1, 0.0F);
        this.mainbody = new ModelRenderer(this, 0, 0);
        this.mainbody.setPos(0.0F, 21.3F, 9.0F);
        this.mainbody.addBox(0.0F, 0.0F, 0.0F, 1, 1, 1, 0.0F);
        this.setRotateAngle(this.mainbody, 0.0F, (float)Math.PI, 0.0F);
        this.jointMLT4 = new ModelRenderer(this, 46, 0);
        this.jointMLT4.setPos(0.0F, 0.0F, 15.9F);
        this.jointMLT4.addBox(-0.5F, -0.5F, -0.5F, 1, 1, 1, 0.0F);
        this.jointMLT6 = new ModelRenderer(this, 54, 0);
        this.jointMLT6.setPos(0.0F, 0.0F, 10.0F);
        this.jointMLT6.addBox(-0.5F, -0.5F, -0.5F, 1, 1, 1, 0.0F);
        this.jointMLT0 = new ModelRenderer(this, 4, 0);
        this.jointMLT0.setPos(0.0F, 0.0F, 0.0F);
        this.jointMLT0.addBox(-0.5F, -0.5F, -0.5F, 1, 1, 1, 0.0F);
        this.tacle_4 = new ModelRenderer(this, 26, 30);
        this.tacle_4.setPos(0.0F, 0.0F, 0.0F);
        this.tacle_4.addBox(-2.5F, -2.5F, 0.0F, 5, 5, 18, 0.0F);
        this.setRotateAngle(this.tacle_4, -1.2566371F, 0.0F, 0.0F);
        this.tacle_2 = new ModelRenderer(this, 44, 4);
        this.tacle_2.setPos(0.0F, 0.0F, 0.0F);
        this.tacle_2.addBox(-2.5F, -2.5F, -2.0F, 5, 5, 21, 0.0F);
        this.setRotateAngle(this.tacle_2, -1.1868238F, 0.0F, 0.0F);
        this.jointMLT1 = new ModelRenderer(this, 25, 0);
        this.jointMLT1.setPos(0.0F, 0.0F, 10.5F);
        this.jointMLT1.addBox(-0.5F, -0.5F, -0.5F, 1, 1, 1, 0.0F);
        this.jointMLT2 = new ModelRenderer(this, 29, 0);
        this.jointMLT2.setPos(0.0F, 0.0F, 17.5F);
        this.jointMLT2.addBox(-0.5F, -0.5F, -0.5F, 1, 1, 1, 0.0F);
        this.jointMLT1.addChild(this.tacle_1);
        this.jointMLT5.addChild(this.tacle_5);
        this.jointMLT6.addChild(this.tacle_6);
        this.tacle_4.addChild(this.jointMLT5);
        this.JD.addChild(this.tacle);
        this.jointMLT3.addChild(this.tacle_3);
        this.jointMLT0.addChild(this.JD);
        this.tacle_2.addChild(this.jointMLT3);
        this.tacle_3.addChild(this.jointMLT4);
        this.tacle_5.addChild(this.jointMLT6);
        this.mainbody.addChild(this.jointMLT0);
        this.jointMLT4.addChild(this.tacle_4);
        this.jointMLT2.addChild(this.tacle_2);
        this.tacle.addChild(this.jointMLT1);
        this.tacle_1.addChild(this.jointMLT2);
    }

    @Override
    public void renderToBuffer(MatrixStack matrixStackIn, IVertexBuilder bufferIn, int packedLightIn, int packedOverlayIn, float red, float green, float blue, float alpha) {
        this.mainbody.render(matrixStackIn, bufferIn, packedLightIn, packedOverlayIn, red, green, blue, alpha);
    }

    @Override
    public void setupAnim(EntityTendril entityIn, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        float f1 = MathHelper.sin(ageInTicks * 0.06F + 0.0F) * 0.2F;
        float f2 = MathHelper.sin(ageInTicks * 0.07F + 8.0F) * 0.3F;
        float f3 = MathHelper.sin(ageInTicks * 0.06F + 4.0F) * 0.4F;
        this.jointMLT1.xRot = f1;
        this.jointMLT2.xRot = f2;
        this.jointMLT3.xRot = f3;
        this.jointMLT4.xRot = f1;
        this.jointMLT5.xRot = f2;
        this.jointMLT6.xRot = f3;
    }
}
