package com.example.scapeandrunparasites.block;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPItems;
import java.util.Objects;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.tile.TileEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class BlockPottedSRPFlower extends Block {
   private static final AxisAlignedBB AABB = new AxisAlignedBB((double)0.3125F, (double)0.0F, (double)0.3125F, (double)0.6875F, (double)0.375F, (double)0.6875F);
   private final Item flowerItem;

   public BlockPottedSRPFlower(String regName, Item flowerItem) {
      super(Material.FIRE);
      this.setRegistryName("srparasites", regName);
      this.canConnectTo("srparasites." + regName);
      this.getValue(SRPMain.SRP_CREATIVETAB);
      this.strength(0.0F);
      this.sound(SoundType.STONE);
      this.flowerItem = flowerItem;
      SRPBlocks.SRP_BLOCKS.get().add(this);
      Item itemBlock = new BlockItem(this);
      SRPItems.SRP_ITEMS.get().add(itemBlock.setRegistryName((ResourceLocation)Objects.requireNonNull(this.getRegistryName())));
   }

   public AxisAlignedBB getShape(BlockState state, IBlockReader source, BlockPos pos) {
      return AABB;
   }

   public boolean getShape(BlockState state) {
      return false;
   }

   public void getDrops(NonNullList<ItemStack> drops, IBlockReader world, BlockPos pos, BlockState state, int fortune) {
      Item item = Item.byBlock(this);
      if (item != Items.AIR) {
         drops.add(new ItemStack(item, 1, this.func_180651_a(state)));
      }

   }

   public void func_180657_a(World world, PlayerEntity player, BlockPos pos, BlockState state, TileEntity te, ItemStack stack) {
      super.func_180657_a(world, player, pos, state, te, stack);
      world.removeBlock(pos);
   }
}
