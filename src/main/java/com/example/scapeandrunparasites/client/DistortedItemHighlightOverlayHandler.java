package com.example.scapeandrunparasites.client;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.bestiary.client.gui.GuiDistortionHelper;
import com.mojang.blaze3d.systems.RenderSystem;
import java.lang.reflect.Field;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class DistortedItemHighlightOverlayHandler {
   private Field remainingHighlightTicksField;
   private Field highlightingItemStackField;
   private int savedTicks = -1;
   private ItemStack savedStack;
   private boolean suppressedThisFrame;

   public DistortedItemHighlightOverlayHandler() {
      this.savedStack = ItemStack.EMPTY;
      this.suppressedThisFrame = false;

      try {
         this.remainingHighlightTicksField = this.findField(GuiIngame.class, "remainingHighlightTicks", "field_92017_k");
         this.highlightingItemStackField = this.findField(GuiIngame.class, "highlightingItemStack", "field_92016_l");
      } catch (Exception e) {
         SRPMain.logger.error("Failed to resolve item highlight fields.", e);
         GuiDistortionHelper.itemHighlightHookAvailable = false;
      }

   }

   @SubscribeEvent
   public void onRenderHotbarPre(RenderGameOverlayEvent.Pre event) {
      if (event.getType() == ElementType.ALL) {
         if (GuiDistortionHelper.shouldDistortItemHighlight(Minecraft.getInstance())) {
            if (this.remainingHighlightTicksField != null && this.highlightingItemStackField != null) {
               Minecraft mc = Minecraft.getInstance();
               if (mc != null && mc.field_71456_v != null) {
                  try {
                     ItemStack stack = (ItemStack)this.highlightingItemStackField.get(mc.field_71456_v);
                     int ticks = this.remainingHighlightTicksField.getInt(mc.field_71456_v);
                     this.savedStack = stack == null ? ItemStack.EMPTY : stack;
                     this.savedTicks = ticks;
                     this.suppressedThisFrame = false;
                     if (!this.savedStack.isEmpty() && this.savedTicks > 0) {
                        this.remainingHighlightTicksField.setInt(mc.field_71456_v, 0);
                        this.suppressedThisFrame = true;
                     }
                  } catch (Exception e) {
                     GuiDistortionHelper.itemHighlightHookAvailable = false;
                     SRPMain.logger.error("Failed to suppress vanilla item highlight text.", e);
                  }

               }
            }
         }
      }
   }

   @SubscribeEvent
   public void onRenderHotbarPost(RenderGameOverlayEvent.Post event) {
      if (event.getType() == ElementType.ALL) {
         if (this.suppressedThisFrame) {
            Minecraft mc = Minecraft.getInstance();
            if (mc != null && mc.field_71456_v != null && mc.font != null) {
               try {
                  if (this.savedTicks >= 0 && this.remainingHighlightTicksField != null) {
                     this.remainingHighlightTicksField.setInt(mc.field_71456_v, this.savedTicks);
                  }

                  if (!this.savedStack.isEmpty() && this.savedTicks > 0) {
                     String s = this.savedStack.func_82833_r();
                     if (s != null && !s.isEmpty()) {
                        s = TextFormatting.stripFormatting(s);
                        s = GuiDistortionHelper.jamText(s);
                        MainWindow res = mc.getWindow();
                        int width = res.getGuiScaledWidth();
                        int height = res.getGuiScaledHeight();
                        int color = 16777215;
                        int alpha = (int)((float)this.savedTicks * 256.0F / 10.0F);
                        if (alpha > 255) {
                           alpha = 255;
                        }

                        if (alpha > 0) {
                           RenderSystem.pushMatrix();
                           RenderSystem.enableBlend();
                           RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO);
                           int x = (width - mc.font.width(s)) / 2;
                           int y = height - 59;
                           if (!mc.player.abilities.instabuild) {
                              y += 14;
                           }

                           y += 14;
                           int argb = color + (alpha << 24);
                           RenderSystem.disableDepthTest();
                           RenderSystem.disableLighting();
                           mc.font.func_175063_a(s, (float)x, (float)y, argb);
                           RenderSystem.disableBlend();
                           RenderSystem.popMatrix();
                           RenderSystem.enableDepthTest();
                           return;
                        }

                        this.resetFrameState();
                        return;
                     }

                     this.resetFrameState();
                     return;
                  }

                  this.resetFrameState();
               } catch (Exception e) {
                  GuiDistortionHelper.itemHighlightHookAvailable = false;
                  SRPMain.logger.error("Failed to draw distorted item highlight text.", e);
                  return;
               } finally {
                  this.resetFrameState();
               }

            } else {
               this.resetFrameState();
            }
         }
      }
   }

   private void resetFrameState() {
      this.savedTicks = -1;
      this.savedStack = ItemStack.EMPTY;
      this.suppressedThisFrame = false;
   }

   private Field findField(Class<?> clazz, String... names) throws NoSuchFieldException {
      for(String name : names) {
         try {
            Field f = clazz.getDeclaredField(name);
            f.setAccessible(true);
            return f;
         } catch (NoSuchFieldException var8) {
         }
      }

      throw new NoSuchFieldException("Could not find any of the requested fields.");
   }
}
