package com.example.scapeandrunparasites.block;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPItems;
import java.util.Objects;
import net.minecraft.block.BlockState;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class SRPGlassPane extends PaneBlock {
   public SRPGlassPane(String name) {
      this(name, true, true);
   }

   public SRPGlassPane(String name, boolean creative, boolean dropsSelf) {
      super(Material.GLASS, dropsSelf);
      this.setRegistryName(name);
      this.canConnectTo("srparasites." + name);
      this.strength(0.3F);
      this.sound(SoundType.GLASS);
      if (creative) {
         this.getValue(SRPMain.SRP_CREATIVETAB);
      }

      SRPBlocks.SRP_BLOCKS.get().add(this);
      Item itemBlock = new BlockItem(this);
      SRPItems.SRP_ITEMS.get().add(itemBlock.setRegistryName((ResourceLocation)Objects.requireNonNull(this.getRegistryName())));
   }

   @OnlyIn(Dist.CLIENT)
   public boolean canRenderInLayer(BlockState state, BlockRenderLayer layer) {
      return layer == BlockRenderLayer.TRANSLUCENT;
   }

   public boolean getShape(BlockState state) {
      return false;
   }

   protected boolean func_149700_E() {
      return true;
   }
}
