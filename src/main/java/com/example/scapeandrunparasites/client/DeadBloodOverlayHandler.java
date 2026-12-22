package com.example.scapeandrunparasites.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(
   value = {Dist.CLIENT},
   modid = "srparasites"
)
public final class DeadBloodOverlayHandler {
   private static final ResourceLocation FLOW_OVERLAY = new ResourceLocation("srparasites", "textures/blocks/deadblood_flowing.png");
   private static final float OVERLAY_ALPHA = 0.55F;
   private static final float SCROLL_SPEED = 0.02F;
   private static final float UV_SCALE = 0.25F;

   private static boolean eyesInDeadBlood(Entity e, double pt) {
      return DeadBloodFogHandler.isEyeInDeadBlood(e, pt);
   }

   @SubscribeEvent
   public static void onWaterOverlay(RenderBlockOverlayEvent event) {
      if (event.getOverlayType() == OverlayType.WATER && eyesInDeadBlood(event.getPlayer(), (double)0.0F)) {
         event.setCanceled(true);
      }

   }

   @SubscribeEvent
   public static void onOverlayRender(RenderGameOverlayEvent.Post event) {
      if (event.getType() == ElementType.ALL) {
         Minecraft mc = Minecraft.getInstance();
         Entity viewer = mc.getCameraEntity();
         if (eyesInDeadBlood(viewer, (double)mc.func_184121_ak())) {
            MainWindow sr = mc.getWindow();
            int w = sr.getGuiScaledWidth();
            int h = sr.getGuiScaledHeight();
            TextureAtlasSprite sprite = mc.getTextureAtlas(net.minecraft.inventory.container.PlayerContainer.BLOCK_ATLAS).apply(new ResourceLocation("srparasites:blocks/deadblood_flowing"));
            RenderSystem.disableDepthTest();
            RenderSystem.depthMask(false);
            RenderSystem.enableBlend();
            RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO);
            mc.getInstance().bind(TextureMap.field_110575_b);
            float alpha = 0.45F;
            RenderSystem.color4f(1.0F, 1.0F, 1.0F, 0.45F);
            float u0 = sprite.func_94209_e();
            float v0 = sprite.func_94206_g();
            float u1 = sprite.func_94212_f();
            float v1 = sprite.func_94210_h();
            Tessellator tess = Tessellator.last();
            BufferBuilder buf = tess.getBuilder();
            buf.begin(7, DefaultVertexFormats.POSITION_TEX);
            buf.vertex((double)0.0F, (double)h, (double)-90.0F).uv((double)u0, (double)v1).endVertex();
            buf.vertex((double)w, (double)h, (double)-90.0F).uv((double)u1, (double)v1).endVertex();
            buf.vertex((double)w, (double)0.0F, (double)-90.0F).uv((double)u1, (double)v0).endVertex();
            buf.vertex((double)0.0F, (double)0.0F, (double)-90.0F).uv((double)u0, (double)v0).endVertex();
            tess.end();
            RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            RenderSystem.disableBlend();
            RenderSystem.depthMask(true);
            RenderSystem.enableDepthTest();
         }
      }
   }
}
