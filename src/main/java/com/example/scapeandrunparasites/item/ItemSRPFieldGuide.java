package com.example.scapeandrunparasites.item;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.bestiary.client.gui.GuiBestiary;
import com.example.scapeandrunparasites.bestiary.net.BestiaryNetwork;
import com.example.scapeandrunparasites.bestiary.net.PacketBestiaryRequest;
import com.example.scapeandrunparasites.client.FieldGuideClientSettings;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Hand;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;

public class ItemSRPFieldGuide extends Item {
   public ItemSRPFieldGuide() {
      this.setRegistryName("srp_field_guide");
      this.stacksTo("srparasites.srp_field_guide");
      this;
   }

   public ActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
      return world.isClientSide ? ItemSRPFieldGuide.ClientHandler.handleClient(player, hand) : new ActionResult(ActionResultType.SUCCESS, player.getItemInHand(hand));
   }

   private static class ClientHandler {
      public static ActionResult<ItemStack> handleClient(PlayerEntity player, Hand hand) {
         if (player.isShiftKeyDown()) {
            FieldGuideClientSettings.bestiarySounds = !FieldGuideClientSettings.bestiarySounds;
            player.sendFailure(new TranslationTextComponent(FieldGuideClientSettings.bestiarySounds ? "srpguide.sounds.on" : "srpguide.sounds.off", new Object[0]));
            return new ActionResult(ActionResultType.SUCCESS, player.getItemInHand(hand));
         } else {
            BestiaryNetwork.CH.sendToServer(new PacketBestiaryRequest());
            Minecraft.getInstance().setScreen(new GuiBestiary(player));
            return new ActionResult(ActionResultType.SUCCESS, player.getItemInHand(hand));
         }
      }
   }
}
