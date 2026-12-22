package com.example.scapeandrunparasites.client.renderer.entity.infected.special;

import com.example.scapeandrunparasites.client.model.entity.infected.special.ModelSpeVillager;
import com.example.scapeandrunparasites.client.renderer.RenderSRP;
import com.example.scapeandrunparasites.entity.monster.infected.special.EntitySpeVillager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;

public class RenderSpeVillager extends RenderSRP<EntitySpeVillager> {
   public static final ResourceLocation TEXTURE = new ResourceLocation("srparasites:textures/entity/monster/spevillager.png");

   public RenderSpeVillager(EntityRendererManager manager) {
      super(manager, new ModelSpeVillager(), 0.5F);
   }

   protected void preRenderCallback(EntitySpeVillager entitylivingbaseIn, float partialTickTime) {
      float f = entitylivingbaseIn.getSelfeFlashIntensity(partialTickTime);
      float f1 = 1.0F + MathHelper.sin(f * 100.0F) * f * 0.01F;
      f = MathHelper.clamp(f, 0.0F, 1.0F);
      f *= f;
      f *= f;
      float f2 = (1.0F + f * 0.4F) * f1;
      float f3 = (1.0F + f * 0.1F) / f1;
      RenderSystem.scalef(f2 * 1.1F, f3 * 1.1F, f2 * 1.1F);
   }

   protected ResourceLocation getEntityTexture(EntitySpeVillager entity) {
      return TEXTURE;
   }

   protected void applyRotations(EntitySpeVillager entityLiving, float ageInTicks, float rotationYaw, float partialTicks) {
      super.setupRotations(entityLiving, ageInTicks, rotationYaw, partialTicks);
   }
}
