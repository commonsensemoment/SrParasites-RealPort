package com.example.scapeandrunparasites.client.shader.star;

import com.example.scapeandrunparasites.client.world.SRPClientStarWorldState;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import com.example.scapeandrunparasites.world.SRPSaveData;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

@OnlyIn(Dist.CLIENT)
public final class StarWorldShaderManager {
   private static final ResourceLocation COLD_SHADER = new ResourceLocation("srparasites", "shaders/post/star_cold.json");
   private static final StarWorldShaderManager INSTANCE = new StarWorldShaderManager();
   private boolean registered = false;
   private boolean applied = false;
   private ResourceLocation activeShader = null;
   private int lastW = -1;
   private int lastH = -1;
   private long startNs = 0L;
   private long nextRetryMs = 0L;
   private float heldLightFade = 0.0F;
   private float fade = 0.0F;
   private boolean fadingOut = false;
   private ResourceLocation fadeOutShader = null;
   private World lastWorld = null;

   public static StarWorldShaderManager get() {
      return INSTANCE;
   }

   private StarWorldShaderManager() {
   }

   public void register() {
      if (!this.registered) {
         MinecraftForge.EVENT_BUS.register(this);
         this.registered = true;
      }

   }

   @SubscribeEvent
   public void onClientTick(TickEvent.ClientTickEvent e) {
      if (e.phase == Phase.END) {
         Minecraft mc = Minecraft.getInstance();
         if (this.lastWorld != mc.level) {
            this.lastWorld = mc.level;
            this.stop(mc);
         }

         ResourceLocation wanted = this.getWantedShader(mc);
         float heldLightTarget = this.isHoldingLightSource(mc) ? 1.0F : 0.0F;
         this.heldLightFade += (heldLightTarget - this.heldLightFade) * 0.085F;
         this.heldLightFade = Math.max(0.0F, Math.min(1.0F, this.heldLightFade));
         if (wanted == null) {
            this.fadeOutOrStop(mc);
         } else {
            this.fadingOut = false;
            this.fadeOutShader = null;
            GameRenderer er = mc.gameRenderer;
            ShaderGroup current = er.currentEffect();
            if (wanted.equals(this.activeShader) && this.applied && current != null) {
               this.fade = Math.min(1.0F, this.fade + 0.035F);
               int w = mc.getWindow().getScreenWidth();
               int h = mc.getWindow().getScreenHeight();
               if ((w != this.lastW || h != this.lastH) && er.currentEffect() != null) {
                  er.currentEffect().func_148026_a(w, h);
                  this.lastW = w;
                  this.lastH = h;
               }

               ShaderGroup sg = er.currentEffect();
               if (sg != null) {
                  float timeSec = (float)((double)(System.nanoTime() - this.startNs) / (double)1.0E9F);
                  float exposure = this.getExposure(mc);
                  setUniformAll(sg, "SRP_Time", timeSec);
                  setUniformAll(sg, "SRP_Exposure", exposure);
                  setUniformAll(sg, "SRP_Fade", this.fade);
                  setUniformAll(sg, "SRP_HandLight", this.heldLightFade);
               }

            } else {
               this.load(mc, wanted);
            }
         }
      }
   }

   private void fadeOutOrStop(Minecraft mc) {
      if (mc != null && mc.gameRenderer != null) {
         ShaderGroup sg = mc.gameRenderer.currentEffect();
         if (this.applied && sg != null) {
            this.fadingOut = true;
            this.fadeOutShader = this.activeShader;
            this.fade = Math.max(0.0F, this.fade - 0.05F);
            float timeSec = (float)((double)(System.nanoTime() - this.startNs) / (double)1.0E9F);
            this.heldLightFade += (0.0F - this.heldLightFade) * 0.085F;
            this.heldLightFade = Math.max(0.0F, Math.min(1.0F, this.heldLightFade));
            setUniformAll(sg, "SRP_Time", timeSec);
            setUniformAll(sg, "SRP_Exposure", 1.0F);
            setUniformAll(sg, "SRP_Fade", this.fade);
            setUniformAll(sg, "SRP_HandLight", this.heldLightFade);
            if (this.fade <= 0.0F) {
               this.fadingOut = false;
               this.fadeOutShader = null;
               this.stop(mc);
            }

         } else {
            this.fade = 0.0F;
            this.fadingOut = false;
            this.fadeOutShader = null;
            this.stop(mc);
         }
      }
   }

   private ResourceLocation getWantedShader(Minecraft mc) {
      if (!SRPConfigWorld.enableStarWorldShaders) {
         return null;
      } else if (mc.level != null && mc.player != null && mc.level.field_73011_w != null) {
         if (SRPSaveData.getDimId(mc.level) != 0) {
            return null;
         } else if (!SRPClientStarWorldState.isCold()) {
            return null;
         } else if (!SRPConfigWorld.enableColdStarFogShader) {
            return null;
         } else {
            return this.isOutside(mc) ? COLD_SHADER : null;
         }
      } else {
         return null;
      }
   }

   private boolean isExposedToSun(Minecraft mc) {
      if (mc.level != null && mc.player != null) {
         BlockPos pos = new BlockPos(mc.player.getX(), mc.player.getY() + (double)mc.player.getStandingEyeHeight(), mc.player.getZ());
         return mc.level.func_72935_r() && !mc.level.func_72896_J() && mc.level.canSeeSky(pos) && mc.level.getMaxLocalRawBrightness(pos) > 0.75F;
      } else {
         return false;
      }
   }

   private boolean isOutside(Minecraft mc) {
      if (mc.level != null && mc.player != null) {
         BlockPos pos = new BlockPos(mc.player.getX(), mc.player.getY() + (double)mc.player.getStandingEyeHeight(), mc.player.getZ());
         return mc.level.canSeeSky(pos);
      } else {
         return false;
      }
   }

   private float getExposure(Minecraft mc) {
      if (mc.level != null && mc.player != null) {
         BlockPos pos = new BlockPos(mc.player.getX(), mc.player.getY() + (double)mc.player.getStandingEyeHeight(), mc.player.getZ());
         return !mc.level.canSeeSky(pos) ? 0.0F : Math.max(0.0F, Math.min(1.0F, mc.level.getMaxLocalRawBrightness(pos)));
      } else {
         return 0.0F;
      }
   }

   private boolean isHoldingLightSource(Minecraft mc) {
      if (mc != null && mc.player != null && mc.level != null) {
         return this.getHeldLightStrength(mc, mc.player.getMainHandItem()) > 0.0F || this.getHeldLightStrength(mc, mc.player.getOffhandItem()) > 0.0F;
      } else {
         return false;
      }
   }

   private float getHeldLightStrength(Minecraft mc, ItemStack stack) {
      if (stack != null && !stack.isEmpty()) {
         if (stack.getItem() == Items.field_151129_at) {
            return 1.0F;
         } else {
            if (stack.getItem() instanceof BlockItem) {
               Block block = ((BlockItem)stack.getItem()).func_179223_d();
               if (block != null) {
                  BlockPos pos = new BlockPos(mc.player.getX(), mc.player.getY() + (double)mc.player.getStandingEyeHeight(), mc.player.getZ());
                  BlockState state = block.defaultBlockState();
                  int light = block.getLightValue(state, mc.level, pos);
                  return Math.max(0.0F, Math.min(1.0F, (float)light / 15.0F));
               }
            }

            return 0.0F;
         }
      } else {
         return 0.0F;
      }
   }

   private void load(Minecraft mc, ResourceLocation shader) {
      long now = System.currentTimeMillis();
      if (now >= this.nextRetryMs) {
         try {
            GameRenderer er = mc.gameRenderer;
            if (er.currentEffect() != null) {
               er.func_181022_b();
            }

            er.func_175069_a(shader);
            ShaderGroup sg = er.currentEffect();
            if (sg != null) {
               int w = mc.getWindow().getScreenWidth();
               int h = mc.getWindow().getScreenHeight();
               sg.func_148026_a(w, h);
               this.lastW = w;
               this.lastH = h;
               this.applied = true;
               this.activeShader = shader;
               this.startNs = System.nanoTime();
               if (!this.fadingOut || this.fadeOutShader == null || !this.fadeOutShader.equals(shader)) {
                  this.fade = Math.max(this.fade, 0.0F);
               }
            } else {
               this.applied = false;
               this.activeShader = null;
            }
         } catch (Throwable var9) {
            this.nextRetryMs = System.currentTimeMillis() + 2000L;
            this.applied = false;
            this.activeShader = null;
         }

      }
   }

   private void stop(Minecraft mc) {
      if (mc != null && mc.gameRenderer != null) {
         ShaderGroup current = mc.gameRenderer.currentEffect();
         if (current != null && this.applied) {
            mc.gameRenderer.func_181022_b();
         }

         this.applied = false;
         this.activeShader = null;
         this.fade = 0.0F;
         this.heldLightFade = 0.0F;
         this.fadingOut = false;
         this.fadeOutShader = null;
      }
   }

   private static List<Shader> getShaders(ShaderGroup shaderGroup) {
      return shaderGroup == null ? null : ShaderGroupAccess.getShaders(shaderGroup);
   }

   private static void setUniformAll(ShaderGroup shaderGroup, String name, float value) {
      List<Shader> shaders = getShaders(shaderGroup);
      if (shaders != null) {
         for(Shader shader : shaders) {
            if (shader != null) {
               ShaderUniform uniform = shader.func_148043_c().func_147991_a(name);
               if (uniform != null) {
                  uniform.func_148090_a(value);
               }
            }
         }

      }
   }
}
