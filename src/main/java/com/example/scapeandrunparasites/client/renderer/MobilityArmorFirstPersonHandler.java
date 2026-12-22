package com.example.scapeandrunparasites.client.renderer;

import com.example.scapeandrunparasites.client.model.ModelMobilityArmor;
import com.example.scapeandrunparasites.init.SRPItems;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.eventbus.api.SubscribeEvent;

@OnlyIn(Dist.CLIENT)
public final class MobilityArmorFirstPersonHandler {
   private static final ModelMobilityArmor MODEL = new ModelMobilityArmor();

   @SubscribeEvent
   public void onRenderSpecificHand(RenderSpecificHandEvent event) {
      Minecraft mc = Minecraft.getInstance();
      EntityPlayerSP player = mc.player;
      if (player != null) {
         if (mc.options.field_74320_O == 0) {
            if (!player.isInvisible()) {
               if (event.getHand() == Hand.MAIN_HAND) {
                  ItemStack chest = player.getItemBySlot(EquipmentSlotType.CHEST);
                  if (!chest.isEmpty() && chest.getItem() == SRPItems.mobility_armor_chestpiece.get()) {
                     ItemStack held = player.getItemInHand(event.getHand());
                     if (held.isEmpty()) {
                        event.setCanceled(true);
                        EnumHandSide side = getHandSide(player, event.getHand());
                        RenderSystem.pushMatrix();
                        applyVanillaFirstPersonArmTransform(side, event.getEquipProgress(), event.getSwingProgress());
                        RenderSystem.translatef(0.0F, 0.03F, 0.0F);
                        MODEL.renderFirstPersonArm(player, side, 0.0625F);
                        RenderSystem.popMatrix();
                     }
                  }
               }
            }
         }
      }
   }

   private static EnumHandSide getHandSide(EntityPlayerSP player, Hand hand) {
      EnumHandSide main = player.func_184591_cq();
      if (hand == Hand.MAIN_HAND) {
         return main;
      } else {
         return main == EnumHandSide.RIGHT ? EnumHandSide.LEFT : EnumHandSide.RIGHT;
      }
   }

   private static void applyVanillaFirstPersonArmTransform(EnumHandSide side, float equipProgress, float swingProgress) {
      boolean right = side == EnumHandSide.RIGHT;
      float sideSign = right ? 1.0F : -1.0F;
      float swingRoot = MathHelper.sqrt(swingProgress);
      float xSwing = -0.3F * MathHelper.sin(swingRoot * (float)Math.PI);
      float ySwing = 0.4F * MathHelper.sin(swingRoot * ((float)Math.PI * 2F));
      float zSwing = -0.4F * MathHelper.sin(swingProgress * (float)Math.PI);
      RenderSystem.translatef(sideSign * (xSwing + 0.64000005F), ySwing - 0.35F + equipProgress * -0.6F, zSwing - 0.71999997F);
      RenderSystem.rotatef(sideSign * 45.0F, 0.0F, 1.0F, 0.0F);
      float swingCurveA = MathHelper.sin(swingProgress * swingProgress * (float)Math.PI);
      float swingCurveB = MathHelper.sin(swingRoot * (float)Math.PI);
      RenderSystem.rotatef(sideSign * swingCurveB * 70.0F, 0.0F, 1.0F, 0.0F);
      RenderSystem.rotatef(sideSign * swingCurveA * -20.0F, 0.0F, 0.0F, 1.0F);
      RenderSystem.translatef(sideSign * -1.0F, 3.6F, 3.5F);
      RenderSystem.rotatef(sideSign * 120.0F, 0.0F, 0.0F, 1.0F);
      RenderSystem.rotatef(200.0F, 1.0F, 0.0F, 0.0F);
      RenderSystem.rotatef(sideSign * -135.0F, 0.0F, 1.0F, 0.0F);
      RenderSystem.translatef(sideSign * 5.6F, 0.0F, 0.0F);
   }
}
