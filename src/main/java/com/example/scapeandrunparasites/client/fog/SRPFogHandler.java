package com.example.scapeandrunparasites.client.fog;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.SubscribeEvent;

@OnlyIn(Dist.CLIENT)
public final class SRPFogHandler {
   public static void register() {
      MinecraftForge.EVENT_BUS.register(new SRPFogHandler());
   }

   private boolean shouldApply() {
      return SRPFogManager.get().isEnabled();
   }

   @SubscribeEvent
   public void onFogColors(EntityViewRenderEvent.FogColors e) {
      if (SRPFogManager.get().isEnabled()) {
         float r = e.getRed();
         float g = e.getGreen();
         float b = e.getBlue();
         float gray = (r + g + b) / 3.0F;
         r = r * 0.75F + gray * 0.25F;
         g = g * 0.75F + gray * 0.25F;
         b = b * 0.75F + gray * 0.25F;
         r *= 0.9F;
         g *= 0.9F;
         b *= 0.9F;
         e.setRed(r);
         e.setGreen(g);
         e.setBlue(b);
      }
   }

   @SubscribeEvent
   public void onFogRender(EntityViewRenderEvent.RenderFogEvent e) {
      if (this.shouldApply()) {
         RenderSystem.func_187430_a(FogMode.LINEAR);
         RenderSystem.func_179102_b(12.0F);
         RenderSystem.func_179153_c(64.0F);
      }
   }
}
