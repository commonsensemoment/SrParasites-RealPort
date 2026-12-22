package com.example.scapeandrunparasites.block;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPItems;
import com.example.scapeandrunparasites.init.SRPSoundTypes;
import net.minecraft.block.BlockState;
import net.minecraft.block.BushBlock;
import net.minecraft.block.material.Material;
import net.minecraft.item.BlockItem;
import net.minecraft.util.Direction;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class BlockSRPFlower extends BushBlock {
   public BlockSRPFlower(String regName) {
      this.setRegistryName(new ResourceLocation("srparasites", regName));
      this.canConnectTo("srparasites." + regName);
      this.getValue(SRPMain.SRP_CREATIVETAB);
      this.sound(SRPSoundTypes.FLESH);
      SRPBlocks.SRP_BLOCKS.get().add(this);
      SRPItems.SRP_ITEMS.get().add((new BlockItem(this)).setRegistryName(this.getRegistryName()));
   }

   protected boolean mayPlaceOn(BlockState state, net.minecraft.world.IBlockReader worldIn, BlockPos pos) {
      Material m = state.getMaterial();
      return m == Material.GRASS || m == Material.DIRT || m == Material.SAND || m == Material.CLAY;
   }

   public boolean getShape(BlockState state) {
      return false;
   }

   public boolean checkBush(World worldIn, BlockPos pos) {
      return super.checkBush(worldIn, pos) && this.mayPlaceOn(worldIn.getBlockState(pos.below()));
   }

   @OnlyIn(Dist.CLIENT)
   public boolean skipRendering(BlockState state, IBlockReader world, BlockPos pos, Direction side) {
      return true;
   }
}
