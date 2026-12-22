package com.example.scapeandrunparasites.item;

import net.minecraft.state.Property;
import net.minecraft.state.properties.SlabType;
import com.example.scapeandrunparasites.block.IMetaName;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.SoundType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class ItemSlabBase extends BlockItem {
   private final SlabBlock singleSlab;
   private final SlabBlock doubleSlab;
   private IMetaName helper;
   private Enum[] variants;

   public ItemSlabBase(Block block, IMetaName block2, SlabBlock singleSlab, SlabBlock doubleSlab) {
      super(block);
      this.helper = block2;
      this.singleSlab = singleSlab;
      this.doubleSlab = doubleSlab;
      this.func_77656_e(0);
      this.variants = ((IMetaName)block).getVariants();
   }

   public int func_77647_b(int damage) {
      return damage;
   }

   public String func_77667_c(ItemStack stack) {
      return stack.getDamageValue() > this.variants.length - 1 ? this.singleSlab.getDescriptionId() + "_" + this.variants[stack.getDamageValue() & this.variants.length - 1] : this.singleSlab.getDescriptionId() + "_" + this.variants[stack.getDamageValue()];
   }

   public ActionResultType useOn(PlayerEntity player, World worldIn, BlockPos pos, Hand hand, Direction facing, float hitX, float hitY, float hitZ) {
      ItemStack itemstack = player.getItemInHand(hand);
      if (!itemstack.isEmpty() && player.mayUseItemAt(pos.getCollisionShape(facing), facing, itemstack)) {
         Comparable<?> comparable = this.singleSlab.func_185674_a(itemstack);
         BlockState iblockstate = worldIn.getBlockState(pos);
         if (iblockstate.getBlock() == this.singleSlab) {
            Property<?> iproperty = this.singleSlab.func_176551_l();
            Comparable<?> comparable1 = iblockstate.getValue(iproperty);
            SlabBlock.EnumBlockHalf blockslab$enumblockhalf = (SlabBlock.EnumBlockHalf)iblockstate.getValue(SlabBlock.SlabBlock.TYPE);
            if ((facing == Direction.UP && blockslab$enumblockhalf == SlabType.BOTTOM || facing == Direction.DOWN && blockslab$enumblockhalf == SlabType.TOP) && comparable1 == comparable) {
               BlockState iblockstate1 = this.makeState(iproperty, comparable1);
               AxisAlignedBB axisalignedbb = iblockstate1.func_185890_d(worldIn, pos);
               if (axisalignedbb != Block.field_185506_k && worldIn.func_72855_b(axisalignedbb.func_186670_a(pos)) && worldIn.setBlock(pos, iblockstate1, 11)) {
                  SoundType soundtype = this.doubleSlab.getSoundType(iblockstate1, worldIn, pos, player);
                  worldIn.playSound(player, pos, soundtype.func_185841_e(), SoundCategory.BLOCKS, (soundtype.func_185843_a() + 1.0F) / 2.0F, soundtype.func_185847_b() * 0.8F);
                  itemstack.shrink(1);
                  if (player instanceof ServerPlayerEntity) {
                     CriteriaTriggers.field_193137_x.func_193173_a((ServerPlayerEntity)player, pos, itemstack);
                  }
               }

               return ActionResultType.SUCCESS;
            }
         }

         return this.tryPlace(player, itemstack, worldIn, pos.getCollisionShape(facing), comparable) ? ActionResultType.SUCCESS : super.useOn(player, worldIn, pos, hand, facing, hitX, hitY, hitZ);
      } else {
         return ActionResultType.FAIL;
      }
   }

   @OnlyIn(Dist.CLIENT)
   public boolean func_179222_a(World worldIn, BlockPos pos, Direction side, PlayerEntity player, ItemStack stack) {
      BlockPos blockpos = pos;
      Property<?> iproperty = this.singleSlab.func_176551_l();
      Comparable<?> comparable = this.singleSlab.func_185674_a(stack);
      BlockState iblockstate = worldIn.getBlockState(pos);
      if (iblockstate.getBlock() == this.singleSlab) {
         boolean flag = iblockstate.getValue(SlabBlock.SlabBlock.TYPE) == SlabType.TOP;
         if ((side == Direction.UP && !flag || side == Direction.DOWN && flag) && comparable == iblockstate.getValue(iproperty)) {
            return true;
         }
      }

      pos = pos.getCollisionShape(side);
      BlockState iblockstate1 = worldIn.getBlockState(pos);
      return iblockstate1.getBlock() == this.singleSlab && comparable == iblockstate1.getValue(iproperty) ? true : super.func_179222_a(worldIn, blockpos, side, player, stack);
   }

   private boolean tryPlace(PlayerEntity player, ItemStack stack, World worldIn, BlockPos pos, Object itemSlabType) {
      BlockState iblockstate = worldIn.getBlockState(pos);
      if (iblockstate.getBlock() == this.singleSlab) {
         Comparable<?> comparable = iblockstate.getValue(this.singleSlab.func_176551_l());
         if (comparable == itemSlabType) {
            BlockState iblockstate1 = this.makeState(this.singleSlab.func_176551_l(), comparable);
            AxisAlignedBB axisalignedbb = iblockstate1.func_185890_d(worldIn, pos);
            if (axisalignedbb != Block.field_185506_k && worldIn.func_72855_b(axisalignedbb.func_186670_a(pos)) && worldIn.setBlock(pos, iblockstate1, 11)) {
               SoundType soundtype = this.doubleSlab.getSoundType(iblockstate1, worldIn, pos, player);
               worldIn.playSound(player, pos, soundtype.func_185841_e(), SoundCategory.BLOCKS, (soundtype.func_185843_a() + 1.0F) / 2.0F, soundtype.func_185847_b() * 0.8F);
               stack.shrink(1);
            }

            return true;
         }
      }

      return false;
   }

   protected <T extends Comparable<T>> BlockState makeState(Property<T> p_185055_1_, Comparable<?> p_185055_2_) {
      return this.doubleSlab.defaultBlockState().setValue(p_185055_1_, p_185055_2_);
   }

   public BlockItem getItemBlock() {
      return this.helper.getItemBlock();
   }
}
