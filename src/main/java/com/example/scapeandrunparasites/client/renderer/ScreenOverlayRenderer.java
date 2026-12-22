package com.example.scapeandrunparasites.client.renderer;

import com.example.scapeandrunparasites.init.SRPPotions;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.eventbus.api.SubscribeEvent;

@OnlyIn(Dist.CLIENT)
public class ScreenOverlayRenderer {
   private static final ResourceLocation VIRAL = new ResourceLocation("srparasites:textures/gui/screen_viral.png");
   private static final ResourceLocation BLEED = new ResourceLocation("srparasites:textures/gui/screen_bleed.png");
   private static final ResourceLocation VOMIT = new ResourceLocation("srparasites:textures/gui/screen_vomit.png");
   private static final ResourceLocation VISION = new ResourceLocation("srparasites:textures/gui/screen_novision.png");
   private int vomitY = 0;

   @SubscribeEvent
   public void renderOverlay(RenderGameOverlayEvent.Post event) {
      if (event.getType() == ElementType.ALL) {
         Minecraft mc = Minecraft.getInstance();
         MainWindow scaledRes = mc.getWindow();
         int screenWidth = scaledRes.getGuiScaledWidth();
         int screenHeight = scaledRes.getGuiScaledHeight();
         if (mc.player.hasEffect(SRPPotions.VIRA_E.get())) {
            this.screenEffectViral(mc, VIRAL, screenWidth, screenHeight);
         }

         if (mc.player.hasEffect(SRPPotions.BLEED_E.get())) {
            this.screenEffectBleed(mc, BLEED, screenWidth, screenHeight);
         }

         if (mc.player.hasEffect(SRPPotions.NOVISION_E)) {
            this.screenEffectVision(mc, VISION, screenWidth, screenHeight);
         }

         if (mc.player.hasEffect(SRPPotions.VOMIT_E)) {
            this.screenEffectVomit(mc, VOMIT, screenWidth, screenHeight);
         } else {
            this.vomitY = 0;
         }

      }
   }

   private void screenEffectBleed(Minecraft mc, ResourceLocation in, int screenW, int creenH) {
      RenderSystem.pushMatrix();
      RenderSystem.enableAlphaTest();
      RenderSystem.enableBlend();
      RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
      RenderSystem.blendFuncSeparate(770, 771, 1, 0);
      mc.getInstance().bind(in);
      int posX = 0;
      int posY = 0;
      AbstractGui.blit(posX, posY, 0.0F, 0.0F, screenW, creenH, (float)screenW, (float)creenH);
      RenderSystem.disableBlend();
      RenderSystem.popMatrix();
   }

   private void screenEffectViral(Minecraft mc, ResourceLocation in, int screenW, int creenH) {
      RenderSystem.pushMatrix();
      RenderSystem.enableAlphaTest();
      RenderSystem.enableBlend();
      RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
      RenderSystem.blendFuncSeparate(770, 771, 1, 0);
      mc.getInstance().bind(in);
      int posX = 0;
      int posY = 0;
      AbstractGui.blit(posX, posY, 0.0F, 0.0F, screenW, creenH, (float)screenW, (float)creenH);
      RenderSystem.disableBlend();
      RenderSystem.popMatrix();
   }

   private void screenEffectVomit(Minecraft mc, ResourceLocation in, int screenW, int creenH) {
      RenderSystem.pushMatrix();
      RenderSystem.enableAlphaTest();
      RenderSystem.enableBlend();
      RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
      RenderSystem.blendFuncSeparate(770, 771, 1, 0);
      mc.getInstance().bind(in);
      int extra = 8;
      int posX = 0;
      int posY = this.vomitY;
      int textureHeight = creenH * extra;
      AbstractGui.blit(posX, posY, 0.0F, 0.0F, screenW, textureHeight, (float)screenW, (float)textureHeight);
      RenderSystem.disableBlend();
      RenderSystem.popMatrix();
      ++this.vomitY;
      if (this.vomitY >= 0) {
         this.vomitY = -creenH * 7;
      }

   }

   private void screenEffectVision(Minecraft mc, ResourceLocation in, int screenW, int creenH) {
      RenderSystem.pushMatrix();
      RenderSystem.enableAlphaTest();
      RenderSystem.enableBlend();
      RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
      RenderSystem.blendFuncSeparate(770, 771, 1, 0);
      mc.getInstance().bind(in);
      int posX = 0;
      int posY = 0;
      AbstractGui.blit(posX, posY, 0.0F, 0.0F, screenW, creenH, (float)screenW, (float)creenH);
      RenderSystem.disableBlend();
      RenderSystem.popMatrix();
   }
}
