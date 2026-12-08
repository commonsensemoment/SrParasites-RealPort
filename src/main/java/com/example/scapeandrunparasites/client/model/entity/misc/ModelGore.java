package com.example.scapeandrunparasites.client.model.entity.misc;

import com.example.scapeandrunparasites.client.model.ModelSRP;
import com.example.scapeandrunparasites.entity.projectile.EntityGore;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.client.renderer.model.ModelRenderer;

public class ModelGore extends ModelSRP<EntityGore> {
    public ModelRenderer sim;
    public ModelRenderer pri;
    public ModelRenderer ada;
    public ModelRenderer pure;
    public ModelRenderer dec;
    public ModelRenderer dec_1;
    public ModelRenderer dec_2;
    public ModelRenderer dec_3;
    public ModelRenderer dec_4;
    public ModelRenderer dec_5;
    public ModelRenderer dec_6;
    public ModelRenderer dec_7;
    private EntityGore renderEntity;

    public ModelGore() {
        this.texWidth = 128;
        this.texHeight = 128;
        this.dec = new ModelRenderer(this, 80, 4);
        this.dec.setPos(0.0F, 0.0F, 0.0F);
        this.dec.addBox(-0.5F, -8.0F, -8.0F, 1, 16, 16, 0.0F);
        this.setRotateAngle(this.dec, ((float)Math.PI / 4F), 0.0F, 0.0F);
        this.dec_1 = new ModelRenderer(this, 48, 20);
        this.dec_1.setPos(0.0F, 0.0F, 0.0F);
        this.dec_1.addBox(-0.5F, -8.0F, -8.0F, 1, 16, 16, 0.0F);
        this.setRotateAngle(this.dec_1, ((float)Math.PI / 4F), ((float)Math.PI / 2F), 0.0F);
        this.dec_4 = new ModelRenderer(this, 38, 52);
        this.dec_4.setPos(0.0F, 0.0F, 0.0F);
        this.dec_4.addBox(-0.5F, -10.0F, -10.0F, 1, 20, 20, 0.0F);
        this.setRotateAngle(this.dec_4, ((float)Math.PI / 4F), ((float)Math.PI / 2F), 0.0F);
        this.sim = new ModelRenderer(this, 0, 0);
        this.sim.setPos(0.0F, 21.0F, 0.0F);
        this.sim.addBox(-3.0F, -3.0F, -3.0F, 6, 6, 6, 0.0F);
        this.setRotateAngle(this.sim, 0.0F, (-(float)Math.PI / 4F), 0.0F);
        this.dec_6 = new ModelRenderer(this, 58, 72);
        this.dec_6.setPos(0.0F, 0.0F, 0.0F);
        this.dec_6.addBox(-0.5F, -11.0F, -11.0F, 1, 22, 22, 0.0F);
        this.setRotateAngle(this.dec_6, ((float)Math.PI / 4F), ((float)Math.PI / 2F), 0.0F);
        this.dec_3 = new ModelRenderer(this, 0, 40);
        this.dec_3.setPos(0.0F, 0.0F, 0.0F);
        this.dec_3.addBox(-0.5F, -9.0F, -9.0F, 1, 18, 18, 0.0F);
        this.setRotateAngle(this.dec_3, ((float)Math.PI / 4F), 0.0F, 0.0F);
        this.dec_5 = new ModelRenderer(this, 82, 52);
        this.dec_5.setPos(0.0F, 0.0F, 0.0F);
        this.dec_5.addBox(-0.5F, -10.0F, -10.0F, 1, 20, 20, 0.0F);
        this.setRotateAngle(this.dec_5, ((float)Math.PI / 4F), 0.0F, 0.0F);
        this.pure = new ModelRenderer(this, 0, 16);
        this.pure.setPos(0.0F, 18.0F, 0.0F);
        this.pure.addBox(-6.0F, -6.0F, -6.0F, 12, 12, 12, 0.0F);
        this.setRotateAngle(this.pure, 0.0F, (-(float)Math.PI / 4F), 0.0F);
        this.dec_2 = new ModelRenderer(this, 64, 36);
        this.dec_2.setPos(0.0F, 0.0F, 0.0F);
        this.dec_2.addBox(-0.5F, -9.0F, -9.0F, 1, 18, 18, 0.0F);
        this.setRotateAngle(this.dec_2, ((float)Math.PI / 4F), ((float)Math.PI / 2F), 0.0F);
        this.pri = new ModelRenderer(this, 24, 0);
        this.pri.setPos(0.0F, 20.0F, 0.0F);
        this.pri.addBox(-4.0F, -4.0F, -4.0F, 8, 8, 8, 0.0F);
        this.setRotateAngle(this.pri, 0.0F, (-(float)Math.PI / 4F), 0.0F);
        this.ada = new ModelRenderer(this, 56, 0);
        this.ada.setPos(0.0F, 19.0F, 0.0F);
        this.ada.addBox(-5.0F, -5.0F, -5.0F, 10, 10, 10, 0.0F);
        this.setRotateAngle(this.ada, 0.0F, (-(float)Math.PI / 4F), 0.0F);
        this.dec_7 = new ModelRenderer(this, 0, 76);
        this.dec_7.setPos(0.0F, 0.0F, 0.0F);
        this.dec_7.addBox(-0.5F, -11.0F, -11.0F, 1, 22, 22, 0.0F);
        this.setRotateAngle(this.dec_7, ((float)Math.PI / 4F), 0.0F, 0.0F);
        this.sim.addChild(this.dec);
        this.sim.addChild(this.dec_1);
        this.ada.addChild(this.dec_4);
        this.pure.addChild(this.dec_6);
        this.pri.addChild(this.dec_3);
        this.ada.addChild(this.dec_5);
        this.pri.addChild(this.dec_2);
        this.pure.addChild(this.dec_7);
    }

    @Override
    public void renderToBuffer(MatrixStack matrixStackIn, IVertexBuilder bufferIn, int packedLightIn, int packedOverlayIn, float red, float green, float blue, float alpha) {
        EntityGore in = this.renderEntity;
        switch (in.getSkin()) {
            case 1:
                this.sim.render(matrixStackIn, bufferIn, packedLightIn, packedOverlayIn, red, green, blue, alpha);
                break;
            case 2:
                this.pri.render(matrixStackIn, bufferIn, packedLightIn, packedOverlayIn, red, green, blue, alpha);
                break;
            case 3:
                this.ada.render(matrixStackIn, bufferIn, packedLightIn, packedOverlayIn, red, green, blue, alpha);
                break;
            case 4:
                this.pure.render(matrixStackIn, bufferIn, packedLightIn, packedOverlayIn, red, green, blue, alpha);
            case 5:
            case 6:
            case 7:
            case 8:
            case 9:
            default:
                break;
            case 10:
                this.sim.render(matrixStackIn, bufferIn, packedLightIn, packedOverlayIn, red, green, blue, alpha);
        }

    }

    @Override
    public void setupAnim(EntityGore entityIn, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.renderEntity = entityIn;
    }
}
