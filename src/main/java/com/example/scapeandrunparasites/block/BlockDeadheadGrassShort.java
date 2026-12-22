package com.example.scapeandrunparasites.block;

import net.minecraft.state.StateContainer;
import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.client.IModelSRP;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPItems;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.BushBlock;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.state.IntegerProperty;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class BlockDeadheadGrassShort extends BushBlock implements IModelSRP, IShearable {
   public static final IntegerProperty TEXTURE = IntegerProperty.create("texture", 0, 4);

   public BlockDeadheadGrassShort(String name) {
      super(Material.REPLACEABLE_PLANT);
      this.setRegistryName(name);
      this.canConnectTo("srparasites." + name);
      this.getValue(SRPMain.SRP_CREATIVETAB);
      this.strength(0.0F);
      this.sound(SoundType.GRASS);
      this.registerDefaultState(this.stateDefinition.any().setValue(TEXTURE, 0));
      SRPBlocks.SRP_BLOCKS.get().add(this);
      SRPItems.SRP_ITEMS.get().add((new BlockItem(this)).setRegistryName((ResourceLocation)Objects.requireNonNull(this.getRegistryName())));
   }

   public AxisAlignedBB getShape(BlockState state, IBlockReader source, BlockPos pos) {
      return field_185505_j;
   }

   public boolean checkBush(World worldIn, BlockPos pos) {
      return this.isValidDeadheadSupport(worldIn, pos.above());
   }

   public boolean canSurvive(World worldIn, BlockPos pos, BlockState state) {
      return this.isValidDeadheadSupport(worldIn, pos.above());
   }

   private boolean isValidDeadheadSupport(IBlockReader world, BlockPos supportPos) {
      BlockState supportState = world.getBlockState(supportPos);
      Block supportBlock = supportState.getBlock();
      if (supportBlock == SRPBlocks.ParasiteTrunk.get()) {
         return supportState.getValue(BlockParasiteTrunk.VARIANT) == BlockParasiteTrunk.EnumType.DEADHEAD;
      } else if (supportBlock instanceof BlockDeadheadLeaves) {
         return true;
      } else {
         ResourceLocation id = supportBlock.getRegistryName();
         if (id != null && supportState.isSolidRender()) {
            String path = id.getPath().toLowerCase(Locale.ROOT);
            return path.contains("deadhead") || path.contains("dead_head");
         } else {
            return false;
         }
      }
   }

   public BlockState func_176221_a(BlockState state, IBlockReader world, BlockPos pos) {
      long hash = (long)pos.getX() * 3129871L ^ (long)pos.getZ() * 116129781L ^ (long)pos.getY();
      hash = hash * hash * 42317861L + hash * 11L;
      int texture = (int)((hash >>> 16) % 5L);
      return state.setValue(TEXTURE, texture);
   }

   public BlockState func_176203_a(int meta) {
      return this.defaultBlockState();
   }

   public int getValue(BlockState state) {
      return 0;
   }

   protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
      builder.add(TEXTURE);
   }

   public boolean func_149700_E() {
      return true;
   }

   protected ItemStack func_180643_i(BlockState state) {
      return new ItemStack(Item.byBlock(this), 1, 0);
   }

   public boolean isShearable(ItemStack item, IBlockReader world, BlockPos pos) {
      return true;
   }

   public List<ItemStack> onSheared(ItemStack item, IBlockReader world, BlockPos pos, int fortune) {
      return Collections.singletonList(new ItemStack(Item.byBlock(this), 1, 0));
   }

   public void registerModels() {
      SRPMain.proxy.modelReg(Item.byBlock(this), 0, "inventory");
   }

   public boolean getShape(BlockState state) {
      return false;
   }
}
