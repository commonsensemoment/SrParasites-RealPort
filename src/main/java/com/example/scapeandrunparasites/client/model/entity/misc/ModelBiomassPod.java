package com.example.scapeandrunparasites.client.model.entity.misc;

import com.example.scapeandrunparasites.client.model.ModelEffect;
import com.example.scapeandrunparasites.entity.monster.EntityBiomass;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.client.renderer.model.ModelRenderer;

public class ModelBiomassPod extends ModelEffect<EntityBiomass> {
    public ModelRenderer alafha;
    public ModelRenderer pri_sum;
    public ModelRenderer ada_sum;
    public ModelRenderer core2;
    public ModelRenderer dec;
    public ModelRenderer dec_1;
    public ModelRenderer dec_2;
    public ModelRenderer dec_3;
    public ModelRenderer core3;
    public ModelRenderer core1;
    public ModelRenderer dec_4;
    public ModelRenderer dec_5;
    public ModelRenderer dec_6;
    public ModelRenderer dec_7;
    public ModelRenderer core2_1;
    public ModelRenderer core3_1;
    public ModelRenderer core2_2;
    public ModelRenderer dec_8;
    public ModelRenderer dec_9;
    public ModelRenderer dec_10;
    public ModelRenderer dec_11;
    public ModelRenderer core3_2;
    public ModelRenderer core4;
    private EntityBiomass renderEntity;
    private float renderAgeInTicks;

    public ModelBiomassPod() {
        this.texWidth = 64;
        this.texHeight = 32;
        this.dec_8 = new ModelRenderer(this, 32, 15);
        this.dec_8.setPos(0.0F, -1.2F, -2.5F);
        this.dec_8.addBox(-1.5F, -2.0F, -1.0F, 3, 4, 2, 0.0F);
        this.setRotateAngle(this.dec_8, 0.6981317F, 0.0F, 0.0F);
        this.dec = new ModelRenderer(this, 46, 5);
        this.dec.setPos(0.0F, -1.2F, -2.5F);
        this.dec.addBox(-1.5F, -1.5F, -1.0F, 3, 3, 2, 0.0F);
        this.setRotateAngle(this.dec, (-(float)Math.PI / 10F), 0.0F, 0.0F);
        this.dec_11 = new ModelRenderer(this, 39, 19);
        this.dec_11.setPos(-2.5F, -1.2F, 0.0F);
        this.dec_11.addBox(-2.0F, -1.0F, -1.5F, 4, 2, 3, 0.0F);
        this.setRotateAngle(this.dec_11, 0.0F, 0.0F, 1.012291F);
        this.dec_2 = new ModelRenderer(this, 10, 7);
        this.dec_2.setPos(2.5F, -1.2F, 0.0F);
        this.dec_2.addBox(-1.5F, -1.0F, -1.5F, 3, 2, 3, 0.0F);
        this.setRotateAngle(this.dec_2, 0.0F, 0.0F, 1.3962634F);
        this.dec_6 = new ModelRenderer(this, 8, 12);
        this.dec_6.setPos(0.0F, -1.0F, 2.3F);
        this.dec_6.addBox(-1.0F, -1.0F, -2.0F, 2, 2, 4, 0.0F);
        this.setRotateAngle(this.dec_6, -2.146755F, 0.0F, 0.0F);
        this.dec_1 = new ModelRenderer(this, 0, 7);
        this.dec_1.setPos(0.0F, -1.2F, 2.5F);
        this.dec_1.addBox(-1.5F, -1.5F, -1.0F, 3, 3, 2, 0.0F);
        this.setRotateAngle(this.dec_1, ((float)Math.PI / 10F), 0.0F, 0.0F);
        this.core3_1 = new ModelRenderer(this, 0, 0);
        this.core3_1.setPos(0.0F, -1.0F, 0.0F);
        this.core3_1.addBox(-0.5F, -3.0F, -0.5F, 1, 2, 1, 0.0F);
        this.dec_10 = new ModelRenderer(this, 10, 18);
        this.dec_10.setPos(2.5F, -1.2F, 0.0F);
        this.dec_10.addBox(-2.0F, -1.0F, -1.5F, 4, 2, 3, 0.0F);
        this.setRotateAngle(this.dec_10, 0.0F, 0.0F, -1.012291F);
        this.dec_7 = new ModelRenderer(this, 20, 12);
        this.dec_7.setPos(0.0F, -0.9F, -2.3F);
        this.dec_7.addBox(-1.0F, -1.0F, -2.0F, 2, 2, 4, 0.0F);
        this.setRotateAngle(this.dec_7, 2.146755F, 0.0F, 0.0F);
        this.alafha = new ModelRenderer(this, 0, 0);
        this.alafha.setPos(0.0F, 24.0F, 0.0F);
        this.alafha.addBox(-2.0F, -3.0F, -2.0F, 4, 3, 4, 0.0F);
        this.setRotateAngle(this.alafha, 0.0F, ((float)Math.PI / 4F), 0.0F);
        this.core3_2 = new ModelRenderer(this, 28, 0);
        this.core3_2.setPos(0.0F, -1.0F, 0.0F);
        this.core3_2.addBox(-1.0F, -3.0F, -1.0F, 2, 2, 2, 0.0F);
        this.dec_4 = new ModelRenderer(this, 51, 10);
        this.dec_4.setPos(2.3F, -1.0F, 0.0F);
        this.dec_4.addBox(-2.0F, -1.0F, -1.0F, 4, 2, 2, 0.0F);
        this.setRotateAngle(this.dec_4, 0.0F, 0.0F, 2.146755F);
        this.core1 = new ModelRenderer(this, 39, 10);
        this.core1.setPos(0.0F, -1.5F, 0.0F);
        this.core1.addBox(-1.5F, -3.0F, -1.5F, 3, 2, 3, 0.0F);
        this.core2_2 = new ModelRenderer(this, 48, 14);
        this.core2_2.setPos(0.0F, -1.5F, 0.0F);
        this.core2_2.addBox(-1.5F, -3.0F, -1.5F, 3, 2, 3, 0.0F);
        this.dec_3 = new ModelRenderer(this, 22, 7);
        this.dec_3.setPos(-2.5F, -1.2F, 0.0F);
        this.dec_3.addBox(-1.5F, -1.0F, -1.5F, 3, 2, 3, 0.0F);
        this.setRotateAngle(this.dec_3, 0.0F, 0.0F, -1.3962634F);
        this.core2 = new ModelRenderer(this, 48, 0);
        this.core2.setPos(0.0F, -1.5F, 0.0F);
        this.core2.addBox(-1.5F, -3.0F, -1.5F, 3, 2, 3, 0.0F);
        this.dec_5 = new ModelRenderer(this, 0, 12);
        this.dec_5.setPos(-2.3F, -1.0F, 0.0F);
        this.dec_5.addBox(-2.0F, -1.0F, -1.0F, 4, 2, 2, 0.0F);
        this.setRotateAngle(this.dec_5, 0.0F, 0.0F, -2.146755F);
        this.ada_sum = new ModelRenderer(this, 32, 0);
        this.ada_sum.setPos(0.0F, 24.0F, 0.0F);
        this.ada_sum.addBox(-2.0F, -3.0F, -2.0F, 4, 3, 4, 0.0F);
        this.setRotateAngle(this.ada_sum, 0.0F, ((float)Math.PI / 4F), 0.0F);
        this.core2_1 = new ModelRenderer(this, 12, 0);
        this.core2_1.setPos(0.0F, -1.0F, 0.0F);
        this.core2_1.addBox(-1.0F, -3.0F, -1.0F, 2, 2, 2, 0.0F);
        this.dec_9 = new ModelRenderer(this, 0, 16);
        this.dec_9.setPos(0.0F, -1.2F, 2.5F);
        this.dec_9.addBox(-1.5F, -2.0F, -1.0F, 3, 4, 2, 0.0F);
        this.setRotateAngle(this.dec_9, -0.6981317F, 0.0F, 0.0F);
        this.pri_sum = new ModelRenderer(this, 16, 0);
        this.pri_sum.setPos(0.0F, 24.0F, 0.0F);
        this.pri_sum.addBox(-2.0F, -3.0F, -2.0F, 4, 3, 4, 0.0F);
        this.setRotateAngle(this.pri_sum, 0.0F, ((float)Math.PI / 4F), 0.0F);
        this.core4 = new ModelRenderer(this, 44, 0);
        this.core4.setPos(0.0F, -1.0F, 0.0F);
        this.core4.addBox(-0.5F, -3.0F, -0.5F, 1, 2, 1, 0.0F);
        this.core3 = new ModelRenderer(this, 34, 7);
        this.core3.setPos(0.0F, -1.0F, 0.0F);
        this.core3.addBox(-1.0F, -4.0F, -1.0F, 2, 4, 2, 0.0F);
        this.ada_sum.addChild(this.dec_8);
        this.alafha.addChild(this.dec);
        this.ada_sum.addChild(this.dec_11);
        this.alafha.addChild(this.dec_2);
        this.pri_sum.addChild(this.dec_6);
        this.alafha.addChild(this.dec_1);
        this.core2_1.addChild(this.core3_1);
        this.ada_sum.addChild(this.dec_10);
        this.pri_sum.addChild(this.dec_7);
        this.core2_2.addChild(this.core3_2);
        this.pri_sum.addChild(this.dec_4);
        this.pri_sum.addChild(this.core1);
        this.ada_sum.addChild(this.core2_2);
        this.alafha.addChild(this.dec_3);
        this.alafha.addChild(this.core2);
        this.pri_sum.addChild(this.dec_5);
        this.core1.addChild(this.core2_1);
        this.ada_sum.addChild(this.dec_9);
        this.core3_2.addChild(this.core4);
        this.core2.addChild(this.core3);
    }

    @Override
    public void renderToBuffer(MatrixStack matrixStackIn, IVertexBuilder bufferIn, int packedLightIn, int packedOverlayIn, float red, float green, float blue, float alpha) {
        EntityBiomass pod = this.renderEntity;
        switch (pod.getSkin()) {
            case 4:
                this.renderTwo(matrixStackIn, bufferIn, packedLightIn, packedOverlayIn, red, green, blue, alpha, this.alafha, this.renderAgeInTicks, pod.getGrowW(), pod.getGrowHeight(), 0.6, 0.8F, 0.05, 0.8);
                break;
            case 5:
                this.renderTwo(matrixStackIn, bufferIn, packedLightIn, packedOverlayIn, red, green, blue, alpha, this.pri_sum, this.renderAgeInTicks, pod.getGrowW(), pod.getGrowHeight(), 0.6, 0.8F, 0.05, 0.8);
                break;
            case 6:
                this.renderTwo(matrixStackIn, bufferIn, packedLightIn, packedOverlayIn, red, green, blue, alpha, this.ada_sum, this.renderAgeInTicks, pod.getGrowW(), pod.getGrowHeight(), 0.6, 0.8F, 0.05, 0.8);
        }

    }

    @Override
    public void setupAnim(EntityBiomass entityIn, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.renderEntity = entityIn;
        this.renderAgeInTicks = ageInTicks;
    }
}
