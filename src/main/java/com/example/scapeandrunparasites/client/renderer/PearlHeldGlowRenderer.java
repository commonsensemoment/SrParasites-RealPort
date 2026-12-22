package com.example.scapeandrunparasites.client.renderer;

import com.example.scapeandrunparasites.init.SRPItems;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.item.IItemPropertyGetter;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(
   modid = "srparasites",
   value = {Dist.CLIENT}
)
public final class PearlHeldGlowRenderer {
   private static final ResourceLocation KEY_PEARL_STATE = new ResourceLocation("srparasites", "pearl_state");
   private static final float GLOW_BASE_ALPHA = 0.4F;
   private static final float GLOW_R = 0.85F;
   private static final float GLOW_G = 0.95F;
   private static final float GLOW_B = 1.0F;
   private static final int GLOW_LAYERS = 2;
   private static final int GLOW_SAMPLES = 16;
   private static final float GLOW_BASE_RADIUS = 0.0075F;
   private static final float GLOW_RADIUS_STEP = 0.0035F;
   private static final float GLOW_TIME_SPEED = 0.44F;
   private static final float GLOW_ANGLE_WOBBLE = 0.24F;
   private static final float GLOW_RADIUS_JITTER = 0.0032F;
   private static final float VIBE_BASE_AMPLITUDE = 0.0012F;
   private static final float VIBE_FREQ_A = 19.0F;
   private static final float VIBE_FREQ_B = 31.0F;
   private static final float GLITCH_CHANCE_PER_TICK = 0.09F;
   private static final int GLITCH_MIN_FRAMES = 2;
   private static final int GLITCH_MAX_FRAMES = 5;
   private static final int GLITCH_PASSES = 7;
   private static final float GLITCH_ALPHA = 0.6F;
   private static final float GLITCH_OFFSET_MAX = 0.016F;
   private static final float GLITCH_ROT_MAX_DEG = 14.0F;
   private static final float GLITCH_SCALE_MIN = 1.0F;
   private static final float GLITCH_SCALE_MAX = 1.09F;
   private static final float GLITCH_SHAKE_FREQ = 27.0F;
   private static final float GLITCH_SHAKE_BASE = 0.0045F;
   private static int glitchFrames = 0;
   private static int lastTickSeen = -1;

   private static float ampForState(int s) {
      switch (s) {
         case 1:
            return 1.0F;
         case 2:
            return 1.65F;
         case 3:
            return 2.4F;
         default:
            return 0.35F;
      }
   }

   @SubscribeEvent
   public static void onRenderSpecificHand(RenderSpecificHandEvent e) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.player != null) {
         if (mc.options.field_74320_O == 0) {
            ItemStack stack = e.getItemStack();
            if (!stack.isEmpty() && stack.getItem() == SRPItems.pearl.get()) {
               int state = 0;
               IItemPropertyGetter getter = SRPItems.pearl.get().func_185045_a(KEY_PEARL_STATE);
               if (getter != null) {
                  state = MathHelper.clamp((int)getter.call(stack, mc.level, mc.player), 0, 3);
               }

               float amp = ampForState(state);
               int tick = mc.player.tickCount;
               if (tick != lastTickSeen) {
                  lastTickSeen = tick;
                  float chance = 0.09F * (0.75F + 0.5F * amp);
                  if (glitchFrames <= 0 && mc.level.random.nextFloat() < chance) {
                     glitchFrames = 2 + mc.level.random.nextInt(4);
                  }
               }

               AbstractClientPlayer player = mc.player;
               ItemRenderer ir = mc.func_175597_ag();
               float pt = e.getPartialTicks();
               float pitch = e.getInterpolatedPitch();
               Hand hand = e.getHand();
               float swing = e.getSwingProgress();
               float equip = e.getEquipProgress();
               e.setCanceled(true);
               ir.func_187457_a(player, pt, pitch, hand, swing, stack, equip);
               float t = ((float)player.tickCount + pt) * 0.44F;
               RenderSystem.pushMatrix();
               RenderSystem.disableLighting();
               RenderSystem.enableBlend();
               RenderSystem.func_179112_b(770, 1);
               RenderSystem.depthMask(false);
               RenderSystem.disableDepthTest();

               for(int layer = 0; layer < 2; ++layer) {
                  float baseR = 0.0075F + (float)layer * 0.0035F;
                  float layerAlpha = 0.4F * (1.0F - (float)layer * 0.2F);

                  for(int i = 0; i < 16; ++i) {
                     float a = (float)i / 16.0F * ((float)Math.PI * 2F);
                     float aW = MathHelper.sin(t * 0.9F + (float)i * 0.7F) * 0.24F;
                     float ang = a + aW;
                     float rJ = MathHelper.sin(t * 1.7F + (float)i * 1.3F + (float)layer * 0.8F) * 0.0032F;
                     float r = baseR + rJ;
                     float dx = MathHelper.cos(ang) * r;
                     float dy = MathHelper.sin(ang) * r;
                     float jx = (MathHelper.sin(t * 19.0F + (float)i * 0.73F) + MathHelper.cos(t * 31.0F + (float)i * 0.41F)) * 0.5F * 0.0012F * amp;
                     float jy = (MathHelper.cos(t * 16.53F + (float)i * 0.31F) + MathHelper.sin(t * 34.72F + (float)i * 0.27F)) * 0.5F * 0.0012F * amp;
                     RenderSystem.pushMatrix();
                     RenderSystem.color4f(0.85F, 0.95F, 1.0F, layerAlpha);
                     RenderSystem.translatef(dx + jx, dy + jy, 0.0F);
                     ir.func_187457_a(player, pt, pitch, hand, swing, stack, equip);
                     RenderSystem.popMatrix();
                  }
               }

               if (glitchFrames > 0) {
                  float shakeAmp = 0.0045F * (0.75F + 0.6F * amp);
                  float shake = MathHelper.sin(((float)player.tickCount + pt) * 27.0F * (0.9F + 0.2F * amp)) * shakeAmp;

                  for(int p = 0; p < 7; ++p) {
                     float offX = (mc.level.random.nextFloat() * 2.0F - 1.0F) * 0.016F * (0.6F + 0.6F * amp) + shake;
                     float offY = (mc.level.random.nextFloat() * 2.0F - 1.0F) * 0.016F * (0.6F + 0.6F * amp) + shake;
                     float rot = (mc.level.random.nextFloat() * 2.0F - 1.0F) * 14.0F * (0.75F + 0.4F * amp);
                     float scl = 1.0F + mc.level.random.nextFloat() * 0.09000003F;
                     RenderSystem.pushMatrix();
                     RenderSystem.color4f(1.0F, 1.0F, 1.0F, 0.6F);
                     RenderSystem.translatef(offX, offY, 0.0F);
                     RenderSystem.rotatef(rot, 0.0F, 0.0F, 1.0F);
                     RenderSystem.scalef(scl, scl, scl);
                     ir.func_187457_a(player, pt, pitch, hand, swing, stack, equip);
                     RenderSystem.popMatrix();
                  }

                  --glitchFrames;
               }

               RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
               RenderSystem.enableDepthTest();
               RenderSystem.depthMask(true);
               RenderSystem.disableBlend();
               RenderSystem.enableLighting();
               RenderSystem.popMatrix();
            }
         }
      }
   }
}
