package com.example.scapeandrunparasites.block;

import net.minecraft.util.math.BlockPos;
import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPItems;
import java.util.Objects;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.SoundType;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;

public class BlockTressesHair extends BlockDoublePlant {
   public BlockTressesHair(String name) {
      this.setRegistryName(name);
      this.canConnectTo("srparasites." + name);
      this.getValue(SRPMain.SRP_CREATIVETAB);
      this.sound(SoundType.GRASS);
      this.strength(0.0F);
      SRPBlocks.SRP_BLOCKS.get().add(this);
      SRPItems.SRP_ITEMS.get().add((new BlockItem(this)).setRegistryName((ResourceLocation)Objects.requireNonNull(this.getRegistryName())));
   }

   public boolean getShape(BlockState s) {
      return false;
   }

   protected boolean mayPlaceOn(BlockState stateBelow, net.minecraft.world.IBlockReader worldIn, BlockPos pos) {
      return this.isSRPBlock(stateBelow);
   }

   private boolean isSRPBlock(BlockState s) {
      if (s == null) {
         return false;
      } else {
         Block b = s.getBlock();
         return b.getRegistryName() != null && "srparasites".equals(b.getRegistryName().getNamespace());
      }
   }

   public void randomTick(ItemGroup tab, NonNullList<ItemStack> items) {
      ItemGroup selfTab = this.func_149708_J();
      if (selfTab != null && (tab == selfTab || tab == ItemGroup.field_78027_g)) {
         items.add(new ItemStack(this, 1, 0));
      }

   }
}
