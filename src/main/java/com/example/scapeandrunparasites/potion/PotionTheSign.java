package com.example.scapeandrunparasites.potion;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.potion.EffectInstance;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class PotionTheSign extends SRPEffectBase {
   private static final ResourceLocation ICON = new ResourceLocation("srparasites", "textures/gui/the_sign.png");

   public PotionTheSign() {
      super("the_sign", false, 8970751, 0, 0);
      this.func_76390_b("mob_effect.srparasites.the_sign");
   }

   @OnlyIn(Dist.CLIENT)
   public void renderInventoryEffect(EffectInstance effect, AbstractGui gui, int x, int y, float z) {
      Minecraft.getInstance().getInstance().bind(ICON);
      AbstractGui.blit(x + 3, y + 3, 0.0F, 0.0F, 16, 16, 16.0F, 16.0F);
   }

   @OnlyIn(Dist.CLIENT)
   public void renderHUDEffect(EffectInstance effect, AbstractGui gui, int x, int y, float z, float alpha) {
      Minecraft.getInstance().getInstance().bind(ICON);
      AbstractGui.blit(x + 4, y + 4, 0.0F, 0.0F, 16, 16, 16.0F, 16.0F);
   }
}
