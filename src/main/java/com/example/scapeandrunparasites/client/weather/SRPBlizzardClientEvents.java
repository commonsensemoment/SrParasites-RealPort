package com.example.scapeandrunparasites.client.weather;

import com.example.scapeandrunparasites.client.world.SRPClientStarWorldState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(
   modid = "srparasites",
   value = {Dist.CLIENT}
)
public final class SRPBlizzardClientEvents {
   private SRPBlizzardClientEvents() {
   }

   @SubscribeEvent
   public static void onWorldLoad(WorldEvent.Load event) {
      if (event.getWorld().isClientSide) {
         SRPClientStarWorldState.reset();
      }
   }

   @SubscribeEvent
   public static void onWorldUnload(WorldEvent.Unload event) {
      if (event.getWorld().isClientSide) {
         SRPClientStarWorldState.reset();
      }
   }

   @SubscribeEvent
   public static void onBlizzardOverlay(RenderGameOverlayEvent.Pre event) {
      if (event.getType() == ElementType.ALL) {
         Minecraft mc = Minecraft.getInstance();
         if (mc.level != null && mc.player != null) {
            float intensity = SRPBlizzardClient.getIntensity(event.getPartialTicks());
            if (!(intensity <= 0.001F)) {
               float alpha = MathHelper.clamp(intensity * 0.24F, 0.0F, 0.24F);
               int alphaByte = MathHelper.clamp((int)(alpha * 255.0F), 0, 255);
               int red = 205;
               int green = 215;
               int blue = 224;
               int color = alphaByte << 24 | red << 16 | green << 8 | blue;
               AbstractGui.fill(0, 0, event.getResolution().getGuiScaledWidth(), event.getResolution().getGuiScaledHeight(), color);
            }
         }
      }
   }
}
