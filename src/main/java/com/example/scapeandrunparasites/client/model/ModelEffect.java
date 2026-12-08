package com.example.scapeandrunparasites.client.model;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.client.renderer.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public abstract class ModelEffect<T extends Entity> extends ModelSRP<T> {
   public void renderTwo(MatrixStack matrixStackIn, IVertexBuilder bufferIn, int packedLightIn, int packedOverlayIn, float red, float green, float blue, float alpha, ModelRenderer in, float ageInTicks, float width, float height, double n1, float n2, double n3, double n4) {
      double f1 = n1 + (double) MathHelper.sin(ageInTicks * n2) * n3 + n4;
      float f5 = 0.0625F;
      matrixStackIn.pushPose();
      matrixStackIn.translate((double) (in.x * f5), (double) (in.y * f5), (double) (in.z * f5));
      matrixStackIn.scale((float) (f1 + (double) width), (float) (f1 + (double) height), (float) (f1 + (double) width));
      matrixStackIn.translate((double) (-in.x * f5), (double) (-in.y * f5), (double) (-in.z * f5));
      in.render(matrixStackIn, bufferIn, packedLightIn, packedOverlayIn, red, green, blue, alpha);
      matrixStackIn.popPose();
   }
}
