package com.example.scapeandrunparasites.client.model.entity.misc;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.example.scapeandrunparasites.client.model.ModelSRP;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;

public class ModelOrbScary extends ModelSRP<EntityOrbScary> {
    public ModelRenderer mainbody;

    public ModelOrbScary() {
        this.texWidth = 64;
        this.texHeight = 32;
        this.mainbody = new ModelRenderer(this, 0, 0);
        this.mainbody.setPos(0.0F, 20.0F, 0.0F);
        this.mainbody.addBox(-8.0F, -12.0F, -8.0F, 16, 16, 16, 0.0F);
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
     public void setupAnim(EntityOrbScary entityIn, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
         this.mainbody.y = 20.0F + 0.14F * 16.0F;
     }
}
