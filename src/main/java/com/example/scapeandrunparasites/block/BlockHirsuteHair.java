package com.example.scapeandrunparasites.block;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPItems;
import com.example.scapeandrunparasites.init.SRPSoundTypes;
import java.util.Objects;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.BushBlock;
import net.minecraft.item.BlockItem;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockReader;

public class BlockHirsuteHair extends BushBlock {
   private static final AxisAlignedBB AABB = new AxisAlignedBB(0.1, (double)0.0F, 0.1, 0.9, 0.9, 0.9);

   public BlockHirsuteHair(String name) {
      this.setRegistryName(name);
      this.canConnectTo("srparasites." + name);
      this.getValue(SRPMain.SRP_CREATIVETAB);
      this.sound(SRPSoundTypes.FLESH);
      this.strength(0.0F);
      SRPBlocks.SRP_BLOCKS.get().add(this);
      SRPItems.SRP_ITEMS.get().add((new BlockItem(this)).setRegistryName((ResourceLocation)Objects.requireNonNull(this.getRegistryName())));
   }

   public boolean getShape(BlockState s) {
      return false;
   }

   public AxisAlignedBB getShape(BlockState state, IBlockReader src, BlockPos pos) {
      return AABB;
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
}
