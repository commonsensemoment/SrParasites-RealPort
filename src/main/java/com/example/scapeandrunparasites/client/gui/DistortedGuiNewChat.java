package com.example.scapeandrunparasites.client.gui;

import com.example.scapeandrunparasites.bestiary.client.gui.GuiDistortionHelper;
import com.mojang.blaze3d.systems.RenderSystem;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextFormatting;

public class DistortedGuiNewChat extends GuiNewChat {
   private final Minecraft mcRef;
   private final Field drawnChatLinesField;
   private final Field scrollPosField;
   private final Field isScrolledField;
   private final Field sentMessagesField;
   private final Field chatLinesField;

   public DistortedGuiNewChat(Minecraft mcIn) {
      super(mcIn);
      this.mcRef = mcIn;

      try {
         this.drawnChatLinesField = this.findField(GuiNewChat.class, new String[]{"drawnChatLines", "field_146253_i"}, List.class);
         this.scrollPosField = this.findField(GuiNewChat.class, new String[]{"scrollPos", "field_146250_j"}, Integer.TYPE);
         this.isScrolledField = this.findField(GuiNewChat.class, new String[]{"isScrolled", "field_146251_k"}, Boolean.TYPE);
         this.sentMessagesField = this.findField(GuiNewChat.class, new String[]{"sentMessages", "field_146252_h"}, List.class);
         this.chatLinesField = this.findField(GuiNewChat.class, new String[]{"chatLines", "field_146248_g"}, List.class);
      } catch (Exception e) {
         throw new RuntimeException("Failed to access GuiNewChat fields for distortion chat", e);
      }
   }

   private Field findField(Class<?> clazz, String[] candidateNames, Class<?> expectedType) throws NoSuchFieldException {
      for(String name : candidateNames) {
         try {
            Field f = clazz.getDeclaredField(name);
            f.setAccessible(true);
            return f;
         } catch (NoSuchFieldException var9) {
         }
      }

      for(Field f : clazz.getDeclaredFields()) {
         if (expectedType.isAssignableFrom(f.getType()) || f.getType() == expectedType) {
            f.setAccessible(true);
            return f;
         }
      }

      throw new NoSuchFieldException("Could not find field in " + clazz.getName() + " for names " + Arrays.toString(candidateNames) + " and type " + expectedType.getName());
   }

   private List<ChatLine> getDrawnChatLines() {
      try {
         return (List)this.drawnChatLinesField.get(this);
      } catch (Exception e) {
         throw new RuntimeException(e);
      }
   }

   private int getScrollPosReflect() {
      try {
         return this.scrollPosField.getInt(this);
      } catch (Exception e) {
         throw new RuntimeException(e);
      }
   }

   private boolean getIsScrolledReflect() {
      try {
         return this.isScrolledField.getBoolean(this);
      } catch (Exception e) {
         throw new RuntimeException(e);
      }
   }

   private boolean isLikelyPlayerChat(ITextComponent component) {
      if (component == null) {
         return false;
      } else {
         String plain = component.func_150260_c();
         if (plain == null) {
            return false;
         } else {
            plain = plain.trim();
            return plain.matches("^<[^>]+>\\s.+$");
         }
      }
   }

   public void func_146230_a(int updateCounter) {
      if (this.mcRef.options.field_74343_n != EnumChatVisibility.HIDDEN) {
         int i = this.func_146232_i();
         List<ChatLine> drawnChatLines = this.getDrawnChatLines();
         int j = drawnChatLines.size();
         float f = this.mcRef.options.field_74357_r * 0.9F + 0.1F;
         if (j > 0) {
            boolean flag = this.func_146241_e();
            float f1 = this.func_146244_h();
            int k = MathHelper.ceil((float)this.func_146228_f() / f1);
            RenderSystem.pushMatrix();
            RenderSystem.translatef(2.0F, 8.0F, 0.0F);
            RenderSystem.scalef(f1, f1, 1.0F);
            int l = 0;
            int scrollPos = this.getScrollPosReflect();

            for(int i1 = 0; i1 + scrollPos < drawnChatLines.size() && i1 < i; ++i1) {
               ChatLine chatline = (ChatLine)drawnChatLines.get(i1 + scrollPos);
               if (chatline != null) {
                  int j1 = updateCounter - chatline.func_74540_b();
                  if (j1 < 200 || flag) {
                     double d0 = (double)j1 / (double)200.0F;
                     d0 = (double)1.0F - d0;
                     d0 *= (double)10.0F;
                     d0 = MathHelper.clamp(d0, (double)0.0F, (double)1.0F);
                     d0 *= d0;
                     int l1 = (int)((double)255.0F * d0);
                     if (flag) {
                        l1 = 255;
                     }

                     l1 = (int)((float)l1 * f);
                     ++l;
                     if (l1 > 3) {
                        int j2 = -i1 * 9;
                        fill(-2, j2 - 9, 0 + k + 4, j2, l1 / 2 << 24);
                        ITextComponent component = chatline.func_151461_a();
                        String s = component.func_150254_d();
                        if (GuiDistortionHelper.shouldDistortChat(this.mcRef) && this.isLikelyPlayerChat(component)) {
                           String plain = TextFormatting.stripFormatting(s);
                           if (plain != null && !plain.isEmpty()) {
                              s = GuiDistortionHelper.jamText(plain);
                           }
                        }

                        RenderSystem.enableBlend();
                        this.mcRef.font.func_175063_a(s, 0.0F, (float)(j2 - 8), 16777215 + (l1 << 24));
                        RenderSystem.disableAlphaTest();
                        RenderSystem.disableBlend();
                     }
                  }
               }
            }

            if (flag) {
               int k2 = this.mcRef.font.lineHeight;
               RenderSystem.translatef(-3.0F, 0.0F, 0.0F);
               int l2 = j * k2 + j;
               int i3 = l * k2 + l;
               int scrollPosNow = this.getScrollPosReflect();
               int j3 = scrollPosNow * i3 / j;
               int k1 = i3 * i3 / l2;
               if (l2 != i3) {
                  int k3 = j3 > 0 ? 170 : 96;
                  int l3 = this.getIsScrolledReflect() ? 13382451 : 3355562;
                  fill(0, -j3, 2, -j3 - k1, l3 + (k3 << 24));
                  fill(2, -j3, 1, -j3 - k1, 13421772 + (k3 << 24));
               }
            }

            RenderSystem.popMatrix();
         }
      }

   }

   public void copyStateFrom(GuiNewChat oldChat) {
      try {
         this.sentMessagesField.set(this, this.sentMessagesField.get(oldChat));
         this.chatLinesField.set(this, this.chatLinesField.get(oldChat));
         this.drawnChatLinesField.set(this, this.drawnChatLinesField.get(oldChat));
         this.scrollPosField.setInt(this, this.scrollPosField.getInt(oldChat));
         this.isScrolledField.setBoolean(this, this.isScrolledField.getBoolean(oldChat));
      } catch (Exception e) {
         throw new RuntimeException("Failed to copy old chat state into distorted chat", e);
      }
   }
}
