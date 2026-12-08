package com.example.scapeandrunparasites.client.model.entity.misc;

import com.example.scapeandrunparasites.client.model.ModelSRP;
import com.example.scapeandrunparasites.entity.monster.EntityTendril;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.util.math.MathHelper;

public class ModelTendrilAnged extends ModelSRP<EntityTendril> {
    public ModelRenderer mainbody;
    public ModelRenderer taclejointUL1;
    public ModelRenderer tentacle;
    public ModelRenderer taclejointUL2;
    public ModelRenderer tentacle_1;
    public ModelRenderer taclejointUL3;
    public ModelRenderer tentacle_2;
    public ModelRenderer taclejointUL4;
    public ModelRenderer tentacle_3;

    public ModelTendrilAnged() {
        this.texWidth = 64;
        this.texHeight = 35;
        this.tentacle_3 = new ModelRenderer(this, 16, 15);
        this.tentacle_3.setPos(0.0F, 0.0F, 1.0F);
        this.tentacle_3.addBox(-0.5F, -0.5F, 0.0F, 1, 1, 16, 0.0F);
        this.setRotateAngle(this.tentacle_3, 0.6457718F, 0.0F, 0.0F);
        this.mainbody = new ModelRenderer(this, 0, 0);
        this.mainbody.setPos(0.0F, 22.0F, 6.0F);
        this.mainbody.addBox(-0.5F, -0.5F, -0.5F, 1, 1, 1, 0.0F);
        this.taclejointUL4 = new ModelRenderer(this, 26, 0);
        this.taclejointUL4.setPos(0.0F, 0.0F, 12.0F);
        this.taclejointUL4.addBox(-0.5F, -0.5F, -0.5F, 1, 1, 1, 0.0F);
        this.tentacle_1 = new ModelRenderer(this, 28, 0);
        this.tentacle_1.setPos(0.0F, 0.0F, 1.0F);
        this.tentacle_1.addBox(-1.5F, -1.5F, 0.0F, 3, 3, 12, 0.0F);
        this.setRotateAngle(this.tentacle_1, 0.61086524F, 0.0F, 0.0F);
        this.tentacle = new ModelRenderer(this, 0, 0);
        this.tentacle.setPos(0.0F, 0.0F, 0.0F);
        this.tentacle.addBox(-2.0F, -2.0F, 0.0F, 4, 4, 10, 0.0F);
        this.taclejointUL1 = new ModelRenderer(this, 4, 0);
        this.taclejointUL1.setPos(0.0F, 0.0F, 0.0F);
        this.taclejointUL1.addBox(-0.5F, -0.5F, -0.5F, 1, 1, 1, 0.0F);
        this.setRotateAngle(this.taclejointUL1, 0.0F, (float)Math.PI, 0.0F);
        this.taclejointUL2 = new ModelRenderer(this, 18, 0);
        this.taclejointUL2.setPos(0.0F, 0.0F, 8.0F);
        this.taclejointUL2.addBox(-0.5F, -0.5F, -0.5F, 1, 1, 1, 0.0F);
        this.taclejointUL3 = new ModelRenderer(this, 22, 0);
        this.taclejointUL3.setPos(0.0F, 0.0F, 10.0F);
        this.taclejointUL3.addBox(-0.5F, -0.5F, -0.5F, 1, 1, 1, 0.0F);
        this.tentacle_2 = new ModelRenderer(this, 0, 14);
        this.tentacle_2.setPos(0.0F, 0.0F, 1.0F);
        this.tentacle_2.addBox(-1.0F, -1.0F, 0.0F, 2, 2, 14, 0.0F);
        this.setRotateAngle(this.tentacle_2, 0.40142572F, 0.0F, 0.0F);
        this.taclejointUL4.addChild(this.tentacle_3);
        this.tentacle_2.addChild(this.taclejointUL4);
        this.taclejointUL2.addChild(this.tentacle_1);
        this.taclejointUL1.addChild(this.tentacle);
        this.mainbody.addChild(this.taclejointUL1);
        this.tentacle.addChild(this.taclejointUL2);
        this.tentacle_1.addChild(this.taclejointUL3);
        this.taclejointUL3.addChild(this.tentacle_2);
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
        this.taclejointUL2.xRot = f1;
        this.taclejointUL3.xRot = f2;
        this.taclejointUL4.xRot = f3;
    }
}
