package com.example.scapeandrunparasites.block;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPItems;
import net.minecraft.block.RotatedPillarBlock;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.item.BlockItem;

public class BlockInfestedColumn extends RotatedPillarBlock {
   public BlockInfestedColumn(String name) {
      super(Material.STONE);
      this.setRegistryName(name);
      this.canConnectTo("srparasites." + name);
      this.strength(1.5F);
      this.friction(10.0F);
      this.sound(SoundType.STONE);
      this.getValue(SRPMain.SRP_CREATIVETAB);
      SRPBlocks.SRP_BLOCKS.get().add(this);
      SRPItems.SRP_ITEMS.get().add((new BlockItem(this)).setRegistryName(this.getRegistryName()));
   }
}
