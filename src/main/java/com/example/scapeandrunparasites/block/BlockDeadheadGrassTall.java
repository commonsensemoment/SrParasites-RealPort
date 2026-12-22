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
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.state.EnumProperty;
import net.minecraft.util.Direction;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class BlockDeadheadGrassTall extends BushBlock implements IModelSRP, IShearable {
   public static final EnumProperty<EnumPart> PART = EnumProperty.create("part", EnumPart.class);
   private static final AxisAlignedBB TALL_TOP_AABB = new AxisAlignedBB((double)0.0F, (double)-1.0F, (double)0.0F, (double)1.0F, (double)1.0F, (double)1.0F);
   private static final AxisAlignedBB TALL_BOTTOM_AABB = new AxisAlignedBB((double)0.0F, (double)0.0F, (double)0.0F, (double)1.0F, (double)2.0F, (double)1.0F);

   public BlockDeadheadGrassTall(String name) {
      super(Material.REPLACEABLE_PLANT);
      this.setRegistryName(name);
      this.canConnectTo("srparasites." + name);
      this.getValue(SRPMain.SRP_CREATIVETAB);
      this.strength(0.0F);
      this.sound(SoundType.GRASS);
      this.registerDefaultState(this.stateDefinition.any().setValue(PART, BlockDeadheadGrassTall.EnumPart.TOP));
      SRPBlocks.SRP_BLOCKS.get().add(this);
      SRPItems.SRP_ITEMS.get().add((new BlockItem(this)).setRegistryName((ResourceLocation)Objects.requireNonNull(this.getRegistryName())));
   }

   public AxisAlignedBB getShape(BlockState state, IBlockReader source, BlockPos pos) {
      return state.getValue(PART) == BlockDeadheadGrassTall.EnumPart.TOP ? TALL_TOP_AABB : TALL_BOTTOM_AABB;
   }

   public boolean checkBush(World worldIn, BlockPos pos) {
      return this.isValidDeadheadSupport(worldIn, pos.above()) && worldIn.isEmptyBlock(pos.below());
   }

   public boolean canSurvive(World worldIn, BlockPos pos, BlockState state) {
      EnumPart part = (EnumPart)state.getValue(PART);
      if (part == BlockDeadheadGrassTall.EnumPart.TOP) {
         BlockState below = worldIn.getBlockState(pos.below());
         return this.isValidDeadheadSupport(worldIn, pos.above()) && below.getBlock() == this && below.getValue(PART) == BlockDeadheadGrassTall.EnumPart.BOTTOM;
      } else {
         BlockState above = worldIn.getBlockState(pos.above());
         return above.getBlock() == this && above.getValue(PART) == BlockDeadheadGrassTall.EnumPart.TOP;
      }
   }

   public BlockState func_180642_a(World worldIn, BlockPos pos, Direction facing, float hitX, float hitY, float hitZ, int meta, LivingEntity placer) {
      return this.defaultBlockState().setValue(PART, BlockDeadheadGrassTall.EnumPart.TOP);
   }

   public void onRemove(World worldIn, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
      if (!worldIn.isClientSide && worldIn.isEmptyBlock(pos.below())) {
         worldIn.setBlock(pos.below(), this.defaultBlockState().setValue(PART, BlockDeadheadGrassTall.EnumPart.BOTTOM), 3);
      }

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

   public BlockState func_176203_a(int meta) {
      return this.defaultBlockState().setValue(PART, (meta & 1) == 1 ? BlockDeadheadGrassTall.EnumPart.BOTTOM : BlockDeadheadGrassTall.EnumPart.TOP);
   }

   public int getValue(BlockState state) {
      return state.getValue(PART) == BlockDeadheadGrassTall.EnumPart.BOTTOM ? 1 : 0;
   }

   protected void createBlockStateDefinition(StateContainer.Builder<Block, BlockState> builder) {
      builder.add(PART);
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

   public static enum EnumPart implements IStringSerializable {
      TOP,
      BOTTOM;

      public String getSerializedName() {
         return this.name().toLowerCase(Locale.ROOT);
      }

      public String toString() {
         return this.getSerializedName();
      }
   }
}
