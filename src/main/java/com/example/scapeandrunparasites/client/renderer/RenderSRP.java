package com.example.scapeandrunparasites.client.renderer;

import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPPotions;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.MobRenderer;

public abstract class RenderSRP<T extends EntityParasiteBase> extends MobRenderer<T> {
   private int ticklag;
   private boolean tickflag;

   public RenderSRP(EntityRendererManager rendermanagerIn, ModelBase modelbaseIn, float shadowsizeIn) {
      super(rendermanagerIn, modelbaseIn, shadowsizeIn);
   }

   public boolean shouldRender(T livingEntity, ICamera camera, double camX, double camY, double camZ) {
      ++this.ticklag;
      if (this.ticklag > 20) {
         this.ticklag = 0;
         this.tickflag = Minecraft.getInstance().player.hasEffect(SRPPotions.BRAINING_E);
      }

      return this.tickflag ? false : super.shouldRender(livingEntity, camera, camX, camY, camZ);
   }
}
