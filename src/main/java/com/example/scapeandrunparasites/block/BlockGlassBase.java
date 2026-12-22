package com.example.scapeandrunparasites.block;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPItems;
import java.util.Objects;
import net.minecraft.block.material.Material;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;

public class BlockGlassBase extends GlassBlock {
   public BlockGlassBase(String name, float hardness, boolean creative, boolean tickRandom) {
      this(name, hardness, creative, tickRandom, Material.GLASS, false);
   }

   public BlockGlassBase(String name, float hardness, boolean creative, boolean tickRandom, Material material, boolean ignoreSimilarity) {
      super(material, ignoreSimilarity);
      this.setRegistryName(name);
      this.canConnectTo("srparasites." + name);
      this.strength(hardness);
      this.noCollission(tickRandom);
      if (creative) {
         this.getValue(SRPMain.SRP_CREATIVETAB);
      }

      SRPBlocks.SRP_BLOCKS.get().add(this);
      Item itemBlock = new BlockItem(this);
      SRPItems.SRP_ITEMS.get().add(itemBlock.setRegistryName((ResourceLocation)Objects.requireNonNull(this.getRegistryName())));
   }
}
