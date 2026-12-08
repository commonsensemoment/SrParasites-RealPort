package com.example.scapeandrunparasites.client.model;

import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import net.minecraft.client.renderer.entity.model.EntityModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;

public abstract class ModelSRP<T extends Entity> extends EntityModel<T> {
    private final java.util.Map<ModelRenderer, Float> moveYBase = new java.util.IdentityHashMap<>();

    public void setRotateAngle(ModelRenderer modelRenderer, float x, float y, float z) {
        modelRenderer.xRot = x;
        modelRenderer.yRot = y;
        modelRenderer.zRot = z;
    }

    public void underground(EntityParasiteBase parasite, float ageInTicks, ModelRenderer mainbody) {
    }

    public void swingX(ModelRenderer modelRenderer, float speed, float degree, int invert, float limbSwing, float limbSwingAmount) {
        modelRenderer.xRot = (float) ((double) ((float) invert * limbSwingAmount * degree) * Math.cos((double) (limbSwing * speed)) * (double) limbSwingAmount);
    }

    public void swingX(ModelRenderer modelRenderer, float speed, float degree, int invert, float offset, float weight, float limbSwing, float limbSwingAmount) {
        modelRenderer.xRot = (float) ((double) ((float) invert * limbSwingAmount * degree) * Math.cos((double) (limbSwing * speed + offset)) + (double) (weight * limbSwingAmount));
    }

    public void swingX(float pref, ModelRenderer modelRenderer, float speed, float degree, int invert, float limbSwing, float limbSwingAmount) {
        modelRenderer.xRot = pref + (float) ((double) ((float) invert * limbSwingAmount * degree) * Math.cos((double) (limbSwing * speed)) * (double) limbSwingAmount);
    }

    public void swingY(ModelRenderer modelRenderer, float speed, float degree, int invert, float limbSwing, float limbSwingAmount) {
        modelRenderer.yRot = (float) ((double) ((float) invert * limbSwingAmount * degree) * Math.cos((double) (limbSwing * speed)) * (double) limbSwingAmount);
    }

    public void swingY(ModelRenderer modelRenderer, float speed, float degree, int invert, float offset, float weight, float limbSwing, float limbSwingAmount) {
        modelRenderer.yRot = (float) ((double) ((float) invert * limbSwingAmount * degree) * Math.cos((double) (limbSwing * speed + offset)) + (double) (weight * limbSwingAmount));
    }

    public void swingY(float pref, ModelRenderer modelRenderer, float speed, float degree, int invert, float limbSwing, float limbSwingAmount) {
        modelRenderer.yRot = pref + (float) ((double) ((float) invert * limbSwingAmount * degree) * Math.cos((double) (limbSwing * speed)) * (double) limbSwingAmount);
    }

    public void swingZ(ModelRenderer modelRenderer, float speed, float degree, int invert, float limbSwing, float limbSwingAmount) {
        modelRenderer.zRot = (float) ((double) ((float) invert * limbSwingAmount * degree) * Math.cos((double) (limbSwing * speed)) * (double) limbSwingAmount);
    }

    public void swingZ(ModelRenderer modelRenderer, float speed, float degree, int invert, float offset, float weight, float limbSwing, float limbSwingAmount) {
        modelRenderer.zRot = (float) ((double) ((float) invert * limbSwingAmount * degree) * Math.cos((double) (limbSwing * speed + offset)) + (double) (weight * limbSwingAmount));
    }

    public void swingZ(float pref, ModelRenderer modelRenderer, float speed, float degree, int invert, float limbSwing, float limbSwingAmount) {
        modelRenderer.zRot = pref + (float) ((double) ((float) invert * limbSwingAmount * degree) * Math.cos((double) (limbSwing * speed)) * (double) limbSwingAmount);
    }

    public void moveY(ModelRenderer modelRenderer, float speed, int invert, float f, float f1, float distance) {
        float baseY = this.moveYBase.computeIfAbsent(modelRenderer, part -> part.y);
        modelRenderer.y = baseY + (float) invert * MathHelper.cos(f * speed) * f1 * distance * 16.0F;
    }

    public void moveY(float baseY, ModelRenderer modelRenderer, float speed, int invert, float f, float f1, float distance) {
        modelRenderer.y = baseY + (float) invert * MathHelper.cos(f * speed) * f1 * distance * 16.0F;
    }

    public void setRotationAnglesCosmical(float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scaleFactor, T entityIn) {
    }

    public void renderCosmical(com.mojang.blaze3d.matrix.MatrixStack matrixStackIn, com.mojang.blaze3d.vertex.IVertexBuilder bufferIn, int packedLightIn, int packedOverlayIn, float red, float green, float blue, float alpha) {
        this.renderToBuffer(matrixStackIn, bufferIn, packedLightIn, packedOverlayIn, red, green, blue, alpha);
    }
}
