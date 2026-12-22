package com.example.scapeandrunparasites.client;

import com.example.scapeandrunparasites.init.SRPBlocks;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.block.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(
   modid = "srparasites",
   value = {Dist.CLIENT}
)
public final class ParasiteFogOverlayClientEvents {
   private static final ResourceLocation FOG_OVERLAY_TEXTURE = new ResourceLocation("srparasites", "blocks/parasite_fog");
   private static TextureAtlasSprite fogOverlaySprite;

   private ParasiteFogOverlayClientEvents() {
   }

   @SubscribeEvent
   public static void onTextureStitch(TextureStitchEvent.Pre event) {
      fogOverlaySprite = event.getMap().addSprite(FOG_OVERLAY_TEXTURE);
   }

   @SubscribeEvent
   public static void onRenderOverlay(RenderGameOverlayEvent.Post event) {
      if (event.getType() == ElementType.ALL) {
         Minecraft mc = Minecraft.getInstance();
         if (mc.player != null && mc.level != null) {
            if (!mc.options.field_74319_N) {
               if (fogOverlaySprite != null) {
                  if (isPlayerHeadInFog(mc.player)) {
                     renderFogOverlay(mc, event.getResolution().getGuiScaledWidth(), event.getResolution().getGuiScaledHeight());
                  }
               }
            }
         }
      }
   }

   private static boolean isPlayerHeadInFog(PlayerEntity player) {
      BlockPos eyePos = new BlockPos(player.getX(), player.getY() + (double)player.getStandingEyeHeight(), player.getZ());
      BlockState state = player.level.getBlockState(eyePos);
      return state.getBlock() == SRPBlocks.ParasiteFog.get();
   }

   private static void renderFogOverlay(Minecraft mc, int width, int height) {
      mc.getInstance().bind(TextureMap.field_110575_b);
      RenderSystem.disableDepthTest();
      RenderSystem.depthMask(false);
      RenderSystem.enableBlend();
      RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO);
      RenderSystem.color4f(1.0F, 1.0F, 1.0F, 0.85F);
      Tessellator tessellator = Tessellator.last();
      BufferBuilder buffer = tessellator.getBuilder();
      double z = (double)-90.0F;
      buffer.begin(7, DefaultVertexFormats.POSITION_TEX);
      buffer.vertex((double)0.0F, (double)height, z).uv((double)fogOverlaySprite.func_94209_e(), (double)fogOverlaySprite.func_94210_h()).endVertex();
      buffer.vertex((double)width, (double)height, z).uv((double)fogOverlaySprite.func_94212_f(), (double)fogOverlaySprite.func_94210_h()).endVertex();
      buffer.vertex((double)width, (double)0.0F, z).uv((double)fogOverlaySprite.func_94212_f(), (double)fogOverlaySprite.func_94206_g()).endVertex();
      buffer.vertex((double)0.0F, (double)0.0F, z).uv((double)fogOverlaySprite.func_94209_e(), (double)fogOverlaySprite.func_94206_g()).endVertex();
      tessellator.end();
      RenderSystem.depthMask(true);
      RenderSystem.enableDepthTest();
      RenderSystem.disableBlend();
      RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
   }
}
