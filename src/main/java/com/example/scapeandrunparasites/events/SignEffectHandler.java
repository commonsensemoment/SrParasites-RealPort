package com.example.scapeandrunparasites.events;

import net.minecraft.util.ResourceLocation;
import net.minecraftforge.registries.ForgeRegistries;
import com.example.scapeandrunparasites.init.SRPPotions;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.EffectInstance;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(
   modid = "srparasites"
)
public final class SignEffectHandler {
   private static final int DURATION_TICKS = 40;
   private static final String CHARM_ID = "srparasites:the_sign_charm";
   private static Item SIGN_ITEM;

   @SubscribeEvent
   public static void onPlayerTick(TickEvent.PlayerTickEvent e) {
      if (e.phase == Phase.END && !e.player.level.isClientSide) {
         PlayerEntity p = e.player;
         if (SIGN_ITEM == null) {
            SIGN_ITEM = ForgeRegistries.ITEMS.getValue(new ResourceLocation("srparasites:the_sign_charm"));
         }

         if (SIGN_ITEM != null) {
            boolean hasCharm = hasItemAnywhere(p, SIGN_ITEM);
            if (hasCharm) {
               p.addEffect(new EffectInstance(SRPPotions.THE_SIGN_E, 40, 0, false, false));
            }

         }
      }
   }

   private static boolean hasItemAnywhere(PlayerEntity p, Item item) {
      for(ItemStack s : p.inventory.items) {
         if (!s.isEmpty() && s.getItem() == item) {
            return true;
         }
      }

      for(ItemStack s : p.inventory.field_184439_c) {
         if (!s.isEmpty() && s.getItem() == item) {
            return true;
         }
      }

      for(ItemStack s : p.inventory.armor) {
         if (!s.isEmpty() && s.getItem() == item) {
            return true;
         }
      }

      return false;
   }

   private SignEffectHandler() {
   }
}
