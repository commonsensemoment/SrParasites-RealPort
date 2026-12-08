package com.example.scapeandrunparasites.client.model.entity.misc;

import com.example.scapeandrunparasites.client.model.ModelEffect;
import com.example.scapeandrunparasites.entity.projectile.EntityBomb;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.client.renderer.model.ModelRenderer;

public class ModelBombOmboo extends ModelEffect<EntityBomb> {
    public ModelRenderer mainbody;
    public ModelRenderer dec;
    public ModelRenderer dec_1;
    public ModelRenderer dec_2;
    public ModelRenderer dec_3;
    public ModelRenderer dec_4;
    private float renderAgeInTicks;

    public ModelBombOmboo() {
        this.texWidth = 64;
        this.texHeight = 32;
        this.mainbody = new ModelRenderer(this, 0, 0);
        this.mainbody.setPos(0.0F, 17.0F, 0.0F);
        this.mainbody.addBox(-3.5F, 0.0F, -5.0F, 7, 7, 10, 0.0F);
        this.dec = new ModelRenderer(this, 24, 0);
        this.dec.setPos(4.0F, 4.0F, 0.0F);
        this.dec.addBox(-2.0F, -2.0F, -3.0F, 4, 4, 6, 0.0F);
        this.setRotateAngle(this.dec, 0.0F, 0.0F, 0.43633232F);
        this.dec_2 = new ModelRenderer(this, 30, 14);
        this.dec_2.setPos(0.0F, 4.0F, -5.5F);
        this.dec_2.addBox(-2.0F, -2.0F, -2.0F, 4, 4, 4, 0.0F);
        this.setRotateAngle(this.dec_2, 0.4712389F, 0.0F, 0.0F);
        this.dec_1 = new ModelRenderer(this, 38, 4);
        this.dec_1.setPos(-4.0F, 4.0F, 0.0F);
        this.dec_1.addBox(-2.0F, -2.0F, -3.0F, 4, 4, 6, 0.0F);
        this.setRotateAngle(this.dec_1, 0.0F, 0.0F, -0.43633232F);
        this.dec_4 = new ModelRenderer(this, 0, 17);
        this.dec_4.setPos(0.0F, 0.3F, 0.0F);
        this.dec_4.addBox(-2.0F, -2.0F, -3.0F, 4, 4, 6, 0.0F);
        this.setRotateAngle(this.dec_4, 0.0F, 0.0F, ((float)Math.PI / 4F));
        this.dec_3 = new ModelRenderer(this, 46, 14);
        this.dec_3.setPos(0.0F, 4.0F, 5.5F);
        this.dec_3.addBox(-2.0F, -2.0F, -2.0F, 4, 4, 4, 0.0F);
        this.setRotateAngle(this.dec_3, -0.4712389F, 0.0F, 0.0F);
        this.mainbody.addChild(this.dec);
        this.mainbody.addChild(this.dec_2);
        this.mainbody.addChild(this.dec_1);
        this.mainbody.addChild(this.dec_4);
        this.mainbody.addChild(this.dec_3);
    }

    @Override
    public void renderToBuffer(MatrixStack matrixStackIn, IVertexBuilder bufferIn, int packedLightIn, int packedOverlayIn, float red, float green, float blue, float alpha) {
        this.renderTwo(matrixStackIn, bufferIn, packedLightIn, packedOverlayIn, red, green, blue, alpha, this.mainbody, this.renderAgeInTicks, 1.0F, 1.0F, 0.1, 0.8F, 0.05, 0.1);
    }

    @Override
    public void setupAnim(EntityBomb entityIn, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.renderAgeInTicks = ageInTicks;
    }
}
