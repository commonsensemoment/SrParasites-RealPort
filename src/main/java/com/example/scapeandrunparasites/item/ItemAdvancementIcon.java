package com.example.scapeandrunparasites.item;

import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;

public class ItemAdvancementIcon extends Item {
   public ItemAdvancementIcon(String name) {
      this.setRegistryName(name);
      this.stacksTo("srparasites." + name);
      this.field_77777_bU = 1;
   }
}
