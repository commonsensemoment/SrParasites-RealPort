package com.example.scapeandrunparasites.client.renderer.entity.adapted;

import com.example.scapeandrunparasites.client.model.entity.adapted.ModelHullAdapted;
import com.example.scapeandrunparasites.client.renderer.RenderMalleable;
import com.example.scapeandrunparasites.entity.monster.adapted.EntityHullAdapted;
import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

public class RenderHullAdapted extends RenderMalleable<EntityHullAdapted, ModelHullAdapted> {
   public static final ResourceLocation TEXTURES = new ResourceLocation("srparasites:textures/entity/monster/hulla_old.png");
   public static final ResourceLocation TEXTUREH = new ResourceLocation("srparasites:textures/entity/monster/hullah_old.png");
   public static final ResourceLocation TEXTURE_FROZEN = new ResourceLocation("srparasites:textures/entity/monster/snowvariants/test.png");
    private float secShadow = 1.0F;

    public RenderHullAdapted(EntityRendererManager manager) {
        super(manager, new ModelHullAdapted(), 1.0F);
    }

   protected ResourceLocation getEntityTexture(EntityHullAdapted entity) {
      switch (entity.getSkin()) {
         case 7:
            return TEXTUREH;
         case 120:
            return TEXTURE_FROZEN;
         default:
            return TEXTURES;
      }
   }

    @Override
    protected void scale(EntityHullAdapted entitylivingbaseIn, MatrixStack matrixStackIn, float partialTickTime) {
        float f = entitylivingbaseIn.getSelfeFlashIntensity(partialTickTime);
        float f1 = 1.0F + MathHelper.sin(f * 100.0F) * f * 0.01F;
        f = MathHelper.clamp(f, 0.0F, 1.0F);
        f *= f;
        f *= f;
        float f2 = (1.0F + f * 0.4F) * f1;
        float f3 = (1.0F + f * 0.1F) / f1;
        matrixStackIn.scale(f2, f3, f2);
    }

    @Override
    public ResourceLocation getTextureLocation(EntityHullAdapted entity) {
        switch (entity.getSkin()) {
            case 7:
                return TEXTUREH;
            default:
                return TEXTURES;
        }
    }

    @Override
    protected boolean isBodyVisible(EntityHullAdapted entity) {
        // 1.12 drew "stealth" (getSSS) hulls through the translucent path; vanilla's invisible-entity path (alpha 0.15) is used here
        return !entity.getSSS() && super.isBodyVisible(entity);
    }
}
