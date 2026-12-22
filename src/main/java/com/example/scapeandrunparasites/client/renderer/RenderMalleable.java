package com.example.scapeandrunparasites.client.renderer;

import com.example.scapeandrunparasites.entity.ai.misc.EntityPMalleable;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.model.EntityModel;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public abstract class RenderMalleable<T extends EntityPMalleable, M extends EntityModel<T>> extends MobRenderer<T, M> {
   public RenderMalleable(EntityRendererManager rendermanagerIn, M modelbaseIn, float shadowsizeIn) {
      super(rendermanagerIn, modelbaseIn, shadowsizeIn);
   }

   protected boolean setBrightness(T entitylivingbaseIn, float partialTicks, boolean combineTextures) {
      float f = entitylivingbaseIn.getBrightness();
      int i = this.func_77030_a(entitylivingbaseIn, f, partialTicks);
      boolean flag = (i >> 24 & 255) > 0;
      boolean flag1 = entitylivingbaseIn.hurtTime > 0 || entitylivingbaseIn.deathTime > 0;
      if (!flag && !flag1) {
         return false;
      } else if (!flag && !combineTextures) {
         return false;
      } else {
         RenderSystem.activeTexture(33984);
         RenderSystem.enableTexture();
         RenderSystem.func_187399_a(8960, 8704, OpenGlHelper.field_176095_s);
         RenderSystem.func_187399_a(8960, OpenGlHelper.field_176099_x, 8448);
         RenderSystem.func_187399_a(8960, OpenGlHelper.field_176098_y, 33984);
         RenderSystem.func_187399_a(8960, OpenGlHelper.field_176097_z, OpenGlHelper.field_176093_u);
         RenderSystem.func_187399_a(8960, OpenGlHelper.field_176081_B, 768);
         RenderSystem.func_187399_a(8960, OpenGlHelper.field_176082_C, 768);
         RenderSystem.func_187399_a(8960, OpenGlHelper.field_176077_E, 7681);
         RenderSystem.func_187399_a(8960, OpenGlHelper.field_176078_F, 33984);
         RenderSystem.func_187399_a(8960, OpenGlHelper.field_176085_I, 770);
         RenderSystem.activeTexture(33985);
         RenderSystem.enableTexture();
         RenderSystem.func_187399_a(8960, 8704, OpenGlHelper.field_176095_s);
         RenderSystem.func_187399_a(8960, OpenGlHelper.field_176099_x, OpenGlHelper.field_176094_t);
         RenderSystem.func_187399_a(8960, OpenGlHelper.field_176098_y, OpenGlHelper.field_176092_v);
         RenderSystem.func_187399_a(8960, OpenGlHelper.field_176097_z, OpenGlHelper.field_176091_w);
         RenderSystem.func_187399_a(8960, OpenGlHelper.field_176080_A, OpenGlHelper.field_176092_v);
         RenderSystem.func_187399_a(8960, OpenGlHelper.field_176081_B, 768);
         RenderSystem.func_187399_a(8960, OpenGlHelper.field_176082_C, 768);
         RenderSystem.func_187399_a(8960, OpenGlHelper.field_176076_D, 770);
         RenderSystem.func_187399_a(8960, OpenGlHelper.field_176077_E, 7681);
         RenderSystem.func_187399_a(8960, OpenGlHelper.field_176078_F, OpenGlHelper.field_176091_w);
         RenderSystem.func_187399_a(8960, OpenGlHelper.field_176085_I, 770);
         this.field_177095_g.position(0);
         if (flag1) {
            switch (entitylivingbaseIn.getHitStatus()) {
               case 0:
                  this.field_177095_g.put(1.0F);
                  this.field_177095_g.put(0.0F);
                  this.field_177095_g.put(0.0F);
                  this.field_177095_g.put(0.3F);
                  break;
               case 1:
                  this.field_177095_g.put(0.0F);
                  this.field_177095_g.put(1.0F);
                  this.field_177095_g.put(0.0F);
                  this.field_177095_g.put(0.3F);
                  break;
               case 2:
                  this.field_177095_g.put(1.0F);
                  this.field_177095_g.put(0.0F);
                  this.field_177095_g.put(1.0F);
                  this.field_177095_g.put(0.3F);
                  break;
               case 3:
                  this.field_177095_g.put(0.1F);
                  this.field_177095_g.put(0.2F);
                  this.field_177095_g.put(0.2F);
                  this.field_177095_g.put(1.0F);
            }
         } else {
            float f1 = (float)(i >> 24 & 255) / 255.0F;
            float f2 = (float)(i >> 16 & 255) / 255.0F;
            float f3 = (float)(i >> 8 & 255) / 255.0F;
            float f4 = (float)(i & 255) / 255.0F;
            this.field_177095_g.put(f2);
            this.field_177095_g.put(f3);
            this.field_177095_g.put(f4);
            this.field_177095_g.put(1.0F - f1);
         }

         this.field_177095_g.flip();
         RenderSystem.func_187448_b(8960, 8705, this.field_177095_g);
         RenderSystem.activeTexture(OpenGlHelper.field_176096_r);
         RenderSystem.enableTexture();
         RenderSystem.func_179144_i(TEXTURE_BRIGHTNESS.func_110552_b());
         RenderSystem.func_187399_a(8960, 8704, OpenGlHelper.field_176095_s);
         RenderSystem.func_187399_a(8960, OpenGlHelper.field_176099_x, 8448);
         RenderSystem.func_187399_a(8960, OpenGlHelper.field_176098_y, OpenGlHelper.field_176091_w);
         RenderSystem.func_187399_a(8960, OpenGlHelper.field_176097_z, 33985);
         RenderSystem.func_187399_a(8960, OpenGlHelper.field_176081_B, 768);
         RenderSystem.func_187399_a(8960, OpenGlHelper.field_176082_C, 768);
         RenderSystem.func_187399_a(8960, OpenGlHelper.field_176077_E, 7681);
         RenderSystem.func_187399_a(8960, OpenGlHelper.field_176078_F, OpenGlHelper.field_176091_w);
         RenderSystem.func_187399_a(8960, OpenGlHelper.field_176085_I, 770);
         RenderSystem.activeTexture(33984);
         return true;
      }
   }

   public ResourceLocation getGlowTexture(ResourceLocation base) {
      String path = base.getPath();
      int ind = path.lastIndexOf(46);
      return new ResourceLocation(base.getNamespace(), path.substring(0, ind) + "_glow" + path.substring(ind));
   }

   public ResourceLocation getBaseTexture(T entitylivingbaseIn) {
      return this.getTextureLocation(entitylivingbaseIn);
   }
}
