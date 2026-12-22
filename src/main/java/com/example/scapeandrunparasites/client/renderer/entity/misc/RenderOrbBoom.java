package com.example.scapeandrunparasites.client.renderer.entity.misc;

import com.example.scapeandrunparasites.client.model.ModelSRP;
import com.example.scapeandrunparasites.client.model.entity.misc.ModelOrbScary;
import com.example.scapeandrunparasites.entity.EntityOrbBoom;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.HashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.text.TextFormatting;

public class RenderOrbBoom extends Render<EntityOrbBoom> {
   protected ModelSRP mainModel2 = new ModelOrbScary();
   public static final ResourceLocation TEXTURES = new ResourceLocation("srparasites:textures/entity/monster/orbboom.png");
   private static final ResourceLocation LIGHTNING_TEX = new ResourceLocation("srparasites:textures/entity/monster/orbboom_armor.png");
   private static final float SPHERE_RADIUS = 0.317F;
   private static final int SPHERE_STACKS = 18;
   private static final int SPHERE_SLICES = 18;
   private final HashMap<Integer, Float> scaleSmooth = new HashMap();

   public RenderOrbBoom(EntityRendererManager p_i47208_1_) {
      super(p_i47208_1_);
   }

   protected ResourceLocation getEntityTexture(EntityOrbBoom entity) {
      return TEXTURES;
   }

   public boolean shouldRender(EntityOrbBoom livingEntity, ICamera camera, double camX, double camY, double camZ) {
      return true;
   }

   public void doRender(EntityOrbBoom entity, double x, double y, double z, float entityYaw, float partialTicks) {
      super.render(entity, x, y, z, entityYaw, partialTicks);
      this.doRenderCosmical(entity, x, y, z, entityYaw, partialTicks);
   }

   public void doRenderCosmical(EntityOrbBoom entity, double x, double y, double z, float entityYaw, float partialTicks) {
      RenderSystem.pushMatrix();
      RenderSystem.disableCull();
      boolean shouldSit = entity.isPassenger() && entity.getVehicle() != null && entity.getVehicle().shouldRiderSit();
      this.mainModel2.riding = shouldSit;

      try {
         float f = this.interpolateRotation(entity.prevRenderYawOffset, entity.renderYawOffset, partialTicks);
         float f1 = this.interpolateRotation(entity.prevRotationYawHead, entity.rotationYawHead, partialTicks);
         float f2 = f1 - f;
         if (shouldSit && entity.getVehicle() instanceof LivingEntity) {
            LivingEntity entitylivingbase = (LivingEntity)entity.getVehicle();
            f = this.interpolateRotation(entitylivingbase.yBodyRotO, entitylivingbase.yBodyRot, partialTicks);
            f2 = f1 - f;
            float f3 = MathHelper.wrapDegrees(f2);
            if (f3 < -85.0F) {
               f3 = -85.0F;
            }

            if (f3 >= 85.0F) {
               f3 = 85.0F;
            }

            f = f1 - f3;
            if (f3 * f3 > 2500.0F) {
               f += f3 * 0.2F;
            }

            f2 = f1 - f;
         }

         float f7 = entity.xRotO + (entity.xRot - entity.xRotO) * partialTicks;
         this.renderLivingAt(entity, x, y, z);
         float f8 = this.handleRotationFloat(entity, partialTicks);
         this.applyRotations(entity, f8, f, partialTicks);
         float f4 = this.prepareScaleCosmical(entity, partialTicks);
         float f5 = 0.0F;
         float f6 = 0.0F;
         if (!entity.isPassenger()) {
            f5 = entity.prevLimbSwingAmount + (entity.limbSwingAmount - entity.prevLimbSwingAmount) * partialTicks;
            f6 = entity.limbSwing - entity.limbSwingAmount * (1.0F - partialTicks);
            if (f5 > 1.0F) {
               f5 = 1.0F;
            }

            f2 = f1 - f;
         }

         RenderSystem.enableAlphaTest();
         this.mainModel2.setLivingAnimations(entity, f6, f5, partialTicks);
         this.mainModel2.setupAnim(f6, f5, f8, f2, f7, f4, entity);
         this.mainModel2.setRotationAnglesCosmical(f6, f5, f8, f2, f7, f4, entity);
         if (this.field_188301_f) {
            RenderSystem.pushPose();
            RenderSystem.translate(this.mulPose(entity));
            RenderSystem.func_187417_n();
            RenderSystem.func_179119_h();
         } else {
            this.renderModelCosmical(entity, f6, f5, f8, f2, f7, f4, partialTicks);
            RenderSystem.depthMask(true);
         }

         RenderSystem.itemEntityTranslucentCull();
      } catch (Exception var19) {
      }

      RenderSystem.activeTexture(33985);
      RenderSystem.enableTexture();
      RenderSystem.activeTexture(33984);
      RenderSystem.enableCull();
      RenderSystem.popMatrix();
   }

   protected void renderModelCosmical(EntityOrbBoom e, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scaleFactor, float partialTicks) {
      boolean flag = false;
      boolean flag1 = !flag && !e.isInvisibleTo(Minecraft.getInstance().player);
      if (flag || flag1) {
         if (!this.bindEntityTextureCosmical(e)) {
            return;
         }

         this.isCameraInsideOrb(e, partialTicks);
         float prevBX = OpenGlHelper.lastBrightnessX;
         float prevBY = OpenGlHelper.lastBrightnessY;
         RenderSystem.activeTexture(33985);
         RenderSystem.enableTexture();
         OpenGlHelper.func_77475_a(33985, 240.0F, 240.0F);
         RenderSystem.activeTexture(33984);
         RenderSystem.enableDepthTest();
         RenderSystem.depthFunc(515);
         RenderSystem.depthMask(true);
         RenderSystem.disableLighting();
         RenderSystem.disableBlend();
         RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
         this.renderTexturedSphere(0.317F, 18, 18);
         RenderSystem.enableLighting();
         RenderSystem.activeTexture(33985);
         OpenGlHelper.func_77475_a(33985, prevBX, prevBY);
         RenderSystem.activeTexture(33984);
         RenderSystem.depthMask(false);
         RenderSystem.enableBlend();
         RenderSystem.blendFunc(SourceFactor.ONE, DestFactor.ONE);
         this.renderChargedAura(e, partialTicks);
         RenderSystem.disableBlend();
         RenderSystem.depthMask(true);
         RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
      }

   }

   private boolean isCameraInsideOrb(EntityOrbBoom e, float partialTicks) {
      Entity view = Minecraft.getInstance().getCameraEntity();
      if (view == null) {
         return false;
      } else {
         Vector3d eye = view.getEyePosition(partialTicks);
         double GROW = (double)1.25F;
         AxisAlignedBB bb = e.getBoundingBox().inflate((double)1.25F);
         return bb.func_72318_a(eye);
      }
   }

   private void renderChargedAura(EntityOrbBoom e, float partialTicks) {
      this.entityTranslucent(LIGHTNING_TEX);
      RenderSystem.pushMatrix();
      float sca = 1.12F;
      RenderSystem.scalef(sca, sca, sca);
      RenderSystem.disableLighting();
      RenderSystem.depthMask(false);
      RenderSystem.enableBlend();
      RenderSystem.blendFunc(SourceFactor.ONE, DestFactor.ONE);
      float prevBX = OpenGlHelper.lastBrightnessX;
      float prevBY = OpenGlHelper.lastBrightnessY;
      RenderSystem.activeTexture(33985);
      RenderSystem.enableTexture();
      OpenGlHelper.func_77475_a(33985, 240.0F, 240.0F);
      RenderSystem.activeTexture(33984);
      float t = (float)e.tickCount + partialTicks;
      float pulse = 0.25F + 0.15F * MathHelper.sin(t * 0.25F);
      RenderSystem.color4f(0.6F, 0.85F, 1.0F, pulse);
      float uScroll = t * 0.01F;
      float vScroll = t * 0.015F;
      this.renderSwirlSphere(0.317F, 18, 18, uScroll, vScroll);
      RenderSystem.activeTexture(33985);
      OpenGlHelper.func_77475_a(33985, prevBX, prevBY);
      RenderSystem.activeTexture(33984);
      RenderSystem.disableBlend();
      RenderSystem.depthMask(true);
      RenderSystem.enableLighting();
      RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
      RenderSystem.popMatrix();
   }

   private void renderSwirlSphere(float radius, int stacks, int slices, float uOff, float vOff) {
      Tessellator tess = Tessellator.last();
      BufferBuilder bb = tess.getBuilder();
      float uScale = 2.0F;
      float vScale = 2.0F;

      for(int i = 0; i < stacks; ++i) {
         float v0 = (float)i / (float)stacks;
         float v1 = (float)(i + 1) / (float)stacks;
         double phi0 = Math.PI * (double)v0;
         double phi1 = Math.PI * (double)v1;
         bb.begin(5, DefaultVertexFormats.POSITION_TEX);

         for(int j = 0; j <= slices; ++j) {
            float u = (float)j / (float)slices;
            double theta = (Math.PI * 2D) * (double)u;
            double x0 = Math.sin(phi0) * Math.cos(theta);
            double y0 = Math.cos(phi0);
            double z0 = Math.sin(phi0) * Math.sin(theta);
            double x1 = Math.sin(phi1) * Math.cos(theta);
            double y1 = Math.cos(phi1);
            double z1 = Math.sin(phi1) * Math.sin(theta);
            float uu = u * 2.0F + uOff;
            float vv0 = (1.0F - v0) * 2.0F + vOff;
            float vv1 = (1.0F - v1) * 2.0F + vOff;
            bb.vertex(x0 * (double)radius, y0 * (double)radius, z0 * (double)radius).uv((double)uu, (double)vv0).endVertex();
            bb.vertex(x1 * (double)radius, y1 * (double)radius, z1 * (double)radius).uv((double)uu, (double)vv1).endVertex();
         }

         tess.end();
      }

   }

   private void renderTexturedSphere(float radius, int stacks, int slices) {
      Tessellator tess = Tessellator.last();
      BufferBuilder bb = tess.getBuilder();

      for(int i = 0; i < stacks; ++i) {
         float v0 = (float)i / (float)stacks;
         float v1 = (float)(i + 1) / (float)stacks;
         double phi0 = Math.PI * (double)v0;
         double phi1 = Math.PI * (double)v1;
         bb.begin(5, DefaultVertexFormats.POSITION_TEX);

         for(int j = 0; j <= slices; ++j) {
            float u = (float)j / (float)slices;
            double theta = (Math.PI * 2D) * (double)u;
            double x0 = Math.sin(phi0) * Math.cos(theta);
            double y0 = Math.cos(phi0);
            double z0 = Math.sin(phi0) * Math.sin(theta);
            double x1 = Math.sin(phi1) * Math.cos(theta);
            double y1 = Math.cos(phi1);
            double z1 = Math.sin(phi1) * Math.sin(theta);
            bb.vertex(x0 * (double)radius, y0 * (double)radius, z0 * (double)radius).uv((double)u, (double)(1.0F - v0)).endVertex();
            bb.vertex(x1 * (double)radius, y1 * (double)radius, z1 * (double)radius).uv((double)u, (double)(1.0F - v1)).endVertex();
         }

         tess.end();
      }

   }

   protected boolean bindEntityTextureCosmical(EntityOrbBoom entity) {
      ResourceLocation resourcelocation = this.getEntityTexture(entity);
      if (resourcelocation == null) {
         return false;
      } else {
         this.entityTranslucent(resourcelocation);
         return true;
      }
   }

   protected float prepareScaleCosmical(EntityOrbBoom entitylivingbaseIn, float partialTicks) {
      RenderSystem.func_179091_B();
      RenderSystem.scalef(-1.0F, -1.0F, 1.0F);
      this.preRenderCallbackCosmical(entitylivingbaseIn, partialTicks);
      return 0.0625F;
   }

   protected void preRenderCallbackCosmical(EntityOrbBoom e, float partialTickTime) {
      float age = (float)e.tickCount + partialTickTime;
      float base = Math.max(e.orbHeight * 2.0F, e.height * 1.9F) * 0.8F;
      float GROW_TICKS = 35.0F;
      float g = MathHelper.clamp(age / 35.0F, 0.0F, 1.0F);
      g = g * g * (3.0F - 2.0F * g);
      float normalScale = base * (0.35F + 0.95F * g);
      float tau = MathHelper.clamp(age / 35.0F, 0.0F, 1.0F);
      float BOUNCE_AMP = 0.28F;
      float DAMP = 5.0F;
      float FREQ = 10.0F;
      float bounce = 0.28F * (float)Math.exp((double)(-5.0F * tau)) * MathHelper.sin(10.0F * tau * (float)Math.PI);
      float targetScale = normalScale * (1.0F + bounce);
      if (targetScale < 0.001F) {
         targetScale = 0.001F;
      }

      int id = e.getId();
      Float prev = (Float)this.scaleSmooth.get(id);
      if (prev == null) {
         prev = targetScale;
      }

      float smooth = prev + (targetScale - prev) * 0.2F;
      this.scaleSmooth.put(id, smooth);
      if (e.removed) {
         this.scaleSmooth.remove(id);
      }

      RenderSystem.scalef(smooth, smooth, smooth);
      float hoverAmp = 0.05F * (0.2F + 0.8F * g);
      float hover = MathHelper.sin(age * 0.1F + (float)id * 0.3F) * hoverAmp;
      float yaw = age * 1.4F % 360.0F;
      float pitch = 8.0F * MathHelper.sin(age * 0.07F + (float)id);
      RenderSystem.rotatef(yaw, 0.0F, 1.0F, 0.0F);
      RenderSystem.rotatef(pitch, 1.0F, 0.0F, 0.0F);
   }

   protected float interpolateRotation(float prevYawOffset, float yawOffset, float partialTicks) {
      float f;
      for(f = yawOffset - prevYawOffset; f < -180.0F; f += 360.0F) {
      }

      while(f >= 180.0F) {
         f -= 360.0F;
      }

      return prevYawOffset + partialTicks * f;
   }

   protected void renderLivingAt(EntityOrbBoom entityLivingBaseIn, double x, double y, double z) {
      RenderSystem.translatef((float)x, (float)y, (float)z);
   }

   protected float handleRotationFloat(EntityOrbBoom livingBase, float partialTicks) {
      return (float)livingBase.tickCount + partialTicks;
   }

   protected void applyRotations(EntityOrbBoom entityLiving, float ageInTicks, float rotationYaw, float partialTicks) {
      RenderSystem.rotatef(180.0F - rotationYaw, 0.0F, 1.0F, 0.0F);
      if (entityLiving.deathTime > 0) {
         float f = ((float)entityLiving.deathTime + partialTicks - 1.0F) / 20.0F * 1.6F;
         f = MathHelper.sqrt(f);
         if (f > 1.0F) {
            f = 1.0F;
         }

         RenderSystem.rotatef(f * 90.0F, 0.0F, 0.0F, 1.0F);
      } else {
         String s = TextFormatting.stripFormatting(entityLiving.getString());
         if (s != null && ("Dinnerbone".equals(s) || "Grumm".equals(s))) {
            RenderSystem.translatef(0.0F, entityLiving.height + 0.1F, 0.0F);
            RenderSystem.rotatef(180.0F, 0.0F, 0.0F, 1.0F);
         }
      }

   }
}
