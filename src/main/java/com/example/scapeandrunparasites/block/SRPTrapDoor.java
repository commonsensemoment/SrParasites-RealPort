package com.example.scapeandrunparasites.block;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPItems;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;

public class SRPTrapDoor extends BlockTrapDoor {
   public SRPTrapDoor(Material material, String regName, String modid) {
      super(material);
      this.setRegistryName(regName);
      this.canConnectTo(modid + "." + regName);
      this.strength(3.0F);
      this.sound(material == Material.WOOD ? SoundType.WOOD : SoundType.METAL);
      SRPBlocks.SRP_BLOCKS.get().add(this);
      Item item = ((Item)(new BlockItem(this)).setRegistryName(this.getRegistryName())).stacksTo(modid + "." + regName);
      SRPItems.SRP_ITEMS.get().add(item);
   }

   public SRPTrapDoor(Material material, String regName) {
      this(material, regName, "srparasites");
   }

   public SRPTrapDoor(String regName) {
      this(Material.WOOD, regName, "srparasites");
   }
}
