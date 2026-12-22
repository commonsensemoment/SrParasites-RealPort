package com.example.scapeandrunparasites.client.renderer.entity.derived;

import com.example.scapeandrunparasites.client.model.entity.derived.ModelKirin;
import com.example.scapeandrunparasites.client.renderer.RenderCosmical;
import com.example.scapeandrunparasites.entity.monster.derived.EntityKirin;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

public class RenderKirin extends RenderCosmical<EntityKirin, ModelKirin> {
   public static final ResourceLocation TEXTURES = new ResourceLocation("srparasites:textures/entity/monster/kirin.png");
    public static final ResourceLocation TEXTURESEC = new ResourceLocation("srparasites:textures/entity/monster/testb.png");

    public RenderKirin(EntityRendererManager manager) {
        super(manager, new ModelKirin(), 1.3F);
    }

    @Override
    public ResourceLocation getTextureLocation(EntityKirin entity) {
        return TEXTURES;
    }

    protected ResourceLocation getEntityTextureCosmical(EntityKirin entity) {
        return TEXTURESEC;
    }

   protected void preRenderCallback(EntityKirin entitylivingbaseIn, float partialTickTime) {
      super.preRenderCallback(entitylivingbaseIn, partialTickTime);
      RenderSystem.translatef(0.0F, -1.75F, 0.0F);
   }

   protected void renderModel(EntityKirin entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scaleFactor) {
      super.renderModel(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scaleFactor);
      if (entity.isChargingJudgementCut()) {
         this.renderJudgementCutAura(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scaleFactor);
      }

   }

   private void renderJudgementCutAura(EntityKirin entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scaleFactor) {
      int chargeTicks = entity.getJudgementCutChargeTicks();
      int endTicks = entity.getJudgementCutAuraEndTicks();
      if (chargeTicks > 0 || endTicks > 0) {
         float alpha;
         float scale;
         if (chargeTicks > 0) {
            float progress = 1.0F - MathHelper.clamp((float)chargeTicks / 60.0F, 0.0F, 1.0F);
            float fadeIn = MathHelper.clamp(progress / 0.28F, 0.0F, 1.0F);
            fadeIn = fadeIn * fadeIn * (3.0F - 2.0F * fadeIn);
            float pulse = 0.5F + 0.5F * MathHelper.sin(((float)entity.tickCount + progress * 20.0F) * 0.45F);
            alpha = (0.06F + pulse * 0.11F) * fadeIn;
            scale = 1.015F + progress * 0.085F + pulse * 0.01F;
         } else {
            float endProgress = 1.0F - MathHelper.clamp((float)endTicks / 24.0F, 0.0F, 1.0F);
            endProgress = endProgress * endProgress * (3.0F - 2.0F * endProgress);
            alpha = 0.22F * (1.0F - endProgress);
            scale = 1.1F + endProgress * 0.9F;
         }

         if (!(alpha <= 0.01F)) {
            RenderSystem.pushMatrix();
            RenderSystem.scalef(scale, scale, scale);
            RenderSystem.disableLighting();
            RenderSystem.enableBlend();
            RenderSystem.disableAlphaTest();
            RenderSystem.disableCull();
            RenderSystem.depthMask(false);
            RenderSystem.blendFunc(SourceFactor.SRC_ALPHA, DestFactor.ONE);
            RenderSystem.disableTexture();
            RenderSystem.color4f(1.0F, 1.0F, 1.0F, alpha);
            this.field_77045_g.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scaleFactor);
            RenderSystem.enableTexture();
            RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.depthMask(true);
            RenderSystem.enableCull();
            RenderSystem.enableAlphaTest();
            RenderSystem.disableBlend();
            RenderSystem.enableLighting();
            RenderSystem.popMatrix();
         }
      }
   }
}
