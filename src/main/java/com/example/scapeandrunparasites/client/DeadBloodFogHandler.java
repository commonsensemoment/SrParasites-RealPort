package com.example.scapeandrunparasites.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(
   value = {Dist.CLIENT},
   modid = "srparasites"
)
public final class DeadBloodFogHandler {
   private static final String DEADBLOOD_BLOCK_ID = "srparasites:deadblood";
   private static final String DEADBLOOD_FLUID_NAME = "deadblood";

   private static boolean isDeadBloodState(BlockState s) {
      if (s == null) {
         return false;
      } else {
         Block b = s.getBlock();
         ResourceLocation key = b.getRegistryName();
         if (key != null && "srparasites:deadblood".equals(key.toString())) {
            return true;
         } else if (!(b instanceof IFluidBlock)) {
            return false;
         } else {
            IFluidBlock fb = (IFluidBlock)b;
            return fb.getFluid() != null && "deadblood".equals(fb.getFluid().getName());
         }
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static boolean isEyeInDeadBlood(Entity e, double pt) {
      return e != null && isDeadBloodState(ActiveRenderInfo.func_186703_a(e.level, e, (float)pt));
   }

   @SubscribeEvent
   public static void onFogColors(EntityViewRenderEvent.FogColors event) {
      if (isEyeInDeadBlood(event.getEntity(), event.getRenderPartialTicks())) {
         event.setRed(0.08F);
         event.setGreen(0.2F);
         event.setBlue(0.07F);
      }

   }

   @SubscribeEvent
   public static void onFogDensity(EntityViewRenderEvent.FogDensity event) {
      if (isEyeInDeadBlood(event.getEntity(), event.getRenderPartialTicks())) {
         event.setDensity(0.48F);
         event.setCanceled(true);
         RenderSystem.func_187430_a(FogMode.EXP2);
      }

   }

   @SubscribeEvent
   public static void onRenderFog(EntityViewRenderEvent.RenderFogEvent event) {
      if (isEyeInDeadBlood(event.getEntity(), event.getRenderPartialTicks())) {
         RenderSystem.func_187430_a(FogMode.LINEAR);
         GL11.glFogf(2915, 0.0F);
         GL11.glFogf(2916, 2.5F);
      }

   }

   @SubscribeEvent
   public static void onOverlay(RenderBlockOverlayEvent event) {
      if (event.getOverlayType() == OverlayType.WATER && isEyeInDeadBlood(event.getPlayer(), (double)0.0F)) {
         event.setCanceled(true);
      }

   }
}
