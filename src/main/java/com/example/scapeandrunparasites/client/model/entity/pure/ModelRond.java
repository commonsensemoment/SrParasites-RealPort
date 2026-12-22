package com.example.scapeandrunparasites.client.model.entity.pure;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import com.example.scapeandrunparasites.client.model.ModelSRP;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import net.minecraft.entity.Entity;

public class ModelRond extends ModelSRP<EntityRond> {
     @Override
     public void renderToBuffer(MatrixStack matrixStackIn, IVertexBuilder bufferIn, int packedLightIn, int packedOverlayIn, float red, float green, float blue, float alpha) {

     }

     @Override
     public void setupAnim(EntityRond parasite, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
         int i = parasite.getParasiteStatus();
         if (i == 0) {
             if (!parasite.getStillAni()) {
                 float GS = 2.1F;
                 float var11 = 0.3F;
             }
         } else if ((i == 1 || i == 2) && !parasite.getStillAni()) {
             float GS = 2.1F;
             float var13 = 0.3F;
         }

     }
}
