package com.example.scapeandrunparasites.client;

import com.example.scapeandrunparasites.init.SRPBlocks;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class AssimilatedPumpkinOverlayHandler {
   private static final ResourceLocation OVERLAY_TEX = new ResourceLocation("srparasites", "textures/gui/assimilated_pumpkin_overlay.png");

   @SubscribeEvent
   public void onRenderHelmet(RenderGameOverlayEvent.Pre event) {
      if (event.getType() == ElementType.HELMET) {
         Minecraft mc = Minecraft.getInstance();
         if (mc.player != null && mc.options.field_74320_O == 0) {
            ItemStack head = mc.player.getItemBySlot(EquipmentSlotType.HEAD);
            if (!head.isEmpty()) {
               Item item = head.getItem();
               Item a = Item.byBlock(SRPBlocks.AssimilatedPumpkin.get());
               Item b = Item.byBlock(SRPBlocks.AssimilatedJackOLantern.get());
               if (item == a || item == b) {
                  MainWindow res = mc.getWindow();
                  int w = res.getGuiScaledWidth();
                  int h = res.getGuiScaledHeight();
                  RenderSystem.disableDepthTest();
                  RenderSystem.depthMask(false);
                  RenderSystem.blendFuncSeparate(770, 771, 1, 0);
                  RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
                  mc.getInstance().bind(OVERLAY_TEX);
                  Tessellator tess = Tessellator.last();
                  BufferBuilder buf = tess.getBuilder();
                  buf.begin(7, DefaultVertexFormats.POSITION_TEX);
                  buf.vertex((double)0.0F, (double)h, (double)-90.0F).uv((double)0.0F, (double)1.0F).endVertex();
                  buf.vertex((double)w, (double)h, (double)-90.0F).uv((double)1.0F, (double)1.0F).endVertex();
                  buf.vertex((double)w, (double)0.0F, (double)-90.0F).uv((double)1.0F, (double)0.0F).endVertex();
                  buf.vertex((double)0.0F, (double)0.0F, (double)-90.0F).uv((double)0.0F, (double)0.0F).endVertex();
                  tess.end();
                  RenderSystem.depthMask(true);
                  RenderSystem.enableDepthTest();
                  RenderSystem.color4f(1.0F, 1.0F, 1.0F, 1.0F);
               }
            }
         }
      }
   }
}
