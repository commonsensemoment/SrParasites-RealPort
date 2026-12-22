package com.example.scapeandrunparasites.item.hijacked;

import java.util.List;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public abstract class ItemHijackedBase extends Item {
   protected final String name;

   protected ItemHijackedBase(String name) {
      this.name = name;
   }

   @OnlyIn(Dist.CLIENT)
   public void addInformation(ItemStack stack, PlayerEntity player, List<String> tooltip, boolean advanced) {
      String key = "item.srparasites." + this.name + ".desc";
      String s = I18n.get(key, new Object[0]);
      if (!s.equals(key)) {
         tooltip.add(s);
      }

   }
}
