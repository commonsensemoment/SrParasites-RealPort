package com.example.scapeandrunparasites.client.gui;

import com.example.scapeandrunparasites.bestiary.client.gui.GuiDistortionHelper;
import com.google.common.collect.Lists;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.ISound;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;

public class DistortedGuiSubtitleOverlay extends GuiSubtitleOverlay {
   private final Minecraft client;
   private final List<Subtitle> subtitles = Lists.newArrayList();
   private boolean enabled;

   public DistortedGuiSubtitleOverlay(Minecraft clientIn) {
      super(clientIn);
      this.client = clientIn;
   }

   public void func_184068_a(MainWindow resolution) {
      if (!this.enabled && this.client.options.field_186717_N) {
         this.client.getSoundManager().func_184402_a(this);
         this.enabled = true;
      } else if (this.enabled && !this.client.options.field_186717_N) {
         this.client.getSoundManager().func_184400_b(this);
         this.enabled = false;
      }

      if (this.enabled && !this.subtitles.isEmpty()) {
         RenderSystem.pushMatrix();
         RenderSystem.enableBlend();
         RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO);
         Vector3d vec3d = new Vector3d(this.client.player.getX(), this.client.player.getY() + (double)this.client.player.getStandingEyeHeight(), this.client.player.getZ());
         Vector3d vec3d1 = (new Vector3d((double)0.0F, (double)0.0F, (double)-1.0F)).func_178789_a(-this.client.player.xRot * ((float)Math.PI / 180F)).func_178785_b(-this.client.player.yRot * ((float)Math.PI / 180F));
         Vector3d vec3d2 = (new Vector3d((double)0.0F, (double)1.0F, (double)0.0F)).func_178789_a(-this.client.player.xRot * ((float)Math.PI / 180F)).func_178785_b(-this.client.player.yRot * ((float)Math.PI / 180F));
         Vector3d vec3d3 = vec3d1.cross(vec3d2);
         int i = 0;
         int j = 0;
         Iterator<Subtitle> iterator = this.subtitles.iterator();

         while(iterator.hasNext()) {
            Subtitle subtitle = (Subtitle)iterator.next();
            if (subtitle.getStartTime() + 3000L <= net.minecraft.util.Util.getMillis()) {
               iterator.remove();
            } else {
               String measure = GuiDistortionHelper.shouldDistortSubtitles(this.client) ? GuiDistortionHelper.jamText(subtitle.getString()) : subtitle.getString();
               j = Math.max(j, this.client.font.width(measure));
            }
         }

         j = j + this.client.font.width("<") + this.client.font.width(" ") + this.client.font.width(">") + this.client.font.width(" ");

         for(Subtitle subtitle : this.subtitles) {
            String s = subtitle.getString();
            if (GuiDistortionHelper.shouldDistortSubtitles(this.client)) {
               s = GuiDistortionHelper.jamText(s);
            }

            Vector3d vec3d4 = subtitle.getLocation().subtract(vec3d).normalize();
            double d0 = -vec3d3.func_72430_b(vec3d4);
            double d1 = -vec3d1.func_72430_b(vec3d4);
            boolean flag = d1 > (double)0.5F;
            int l = j / 2;
            int i1 = this.client.font.lineHeight;
            int j1 = i1 / 2;
            int k1 = this.client.font.width(s);
            int l1 = MathHelper.floor(MathHelper.func_151238_b((double)255.0F, (double)75.0F, (double)((float)(net.minecraft.util.Util.getMillis() - subtitle.getStartTime()) / 3000.0F)));
            int i2 = l1 << 16 | l1 << 8 | l1;
            RenderSystem.pushMatrix();
            RenderSystem.translatef((float)resolution.getGuiScaledWidth() - (float)l - 2.0F, (float)(resolution.getGuiScaledHeight() - 30) - (float)(i * (i1 + 1)), 0.0F);
            fill(-l - 1, -j1 - 1, l + 1, j1 + 1, -872415232);
            RenderSystem.enableBlend();
            if (!flag) {
               if (d0 > (double)0.0F) {
                  this.client.font.draw(">", l - this.client.font.width(">"), -j1, i2 + -16777216);
               } else if (d0 < (double)0.0F) {
                  this.client.font.draw("<", -l, -j1, i2 + -16777216);
               }
            }

            this.client.font.draw(s, -k1 / 2, -j1, i2 + -16777216);
            RenderSystem.popMatrix();
            ++i;
         }

         RenderSystem.disableBlend();
         RenderSystem.popMatrix();
      }

   }

   public void func_184067_a(ISound soundIn, SoundEventAccessor accessor) {
      if (accessor.func_188712_c() != null) {
         String s = accessor.func_188712_c().func_150254_d();

         for(Subtitle subtitle : this.subtitles) {
            if (subtitle.getString().equals(s)) {
               subtitle.refresh(new Vector3d((double)soundIn.func_147649_g(), (double)soundIn.func_147654_h(), (double)soundIn.func_147651_i()));
               return;
            }
         }

         this.subtitles.add(new Subtitle(s, new Vector3d((double)soundIn.func_147649_g(), (double)soundIn.func_147654_h(), (double)soundIn.func_147651_i())));
      }

   }

   private static class Subtitle {
      private final String subtitle;
      private long startTime;
      private Vector3d location;

      public Subtitle(String subtitleIn, Vector3d locationIn) {
         this.subtitle = subtitleIn;
         this.location = locationIn;
         this.startTime = net.minecraft.util.Util.getMillis();
      }

      public String getString() {
         return this.subtitle;
      }

      public long getStartTime() {
         return this.startTime;
      }

      public Vector3d getLocation() {
         return this.location;
      }

      public void refresh(Vector3d locationIn) {
         this.location = locationIn;
         this.startTime = net.minecraft.util.Util.getMillis();
      }
   }
}
