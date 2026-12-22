package com.example.scapeandrunparasites.item;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.SoundType;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.tile.TileEntity;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.NonNullList;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class ItemDoorBase extends ItemDoor {
   private final Block block;

   public ItemDoorBase(Block block) {
      super(block);
      this.block = block;
   }

   public ActionResultType useOn(PlayerEntity player, World worldIn, BlockPos pos, Hand hand, Direction facing, float hitX, float hitY, float hitZ) {
      if (facing != Direction.UP) {
         return ActionResultType.FAIL;
      } else {
         BlockState iblockstate = worldIn.getBlockState(pos);
         Block block = iblockstate.getBlock();
         if (!block.canSurvive(worldIn, pos)) {
            pos = pos.getCollisionShape(facing);
         }

         ItemStack itemstack = player.getItemInHand(hand);
         if (player.mayUseItemAt(pos, facing, itemstack) && this.block.checkBush(worldIn, pos)) {
            Direction enumfacing = Direction.func_176733_a((double)player.yRot);
            int i = enumfacing.func_82601_c();
            int j = enumfacing.func_82599_e();
            boolean flag = i < 0 && hitZ < 0.5F || i > 0 && hitZ > 0.5F || j < 0 && hitX > 0.5F || j > 0 && hitX < 0.5F;
            placeDoor(worldIn, pos, enumfacing, this.block, flag);
            SoundType soundtype = worldIn.getBlockState(pos).getBlock().getSoundType(worldIn.getBlockState(pos), worldIn, pos, player);
            worldIn.playSound(player, pos, soundtype.func_185841_e(), SoundCategory.BLOCKS, (soundtype.func_185843_a() + 1.0F) / 2.0F, soundtype.func_185847_b() * 0.8F);
            itemstack.shrink(1);
            return ActionResultType.SUCCESS;
         } else {
            return ActionResultType.FAIL;
         }
      }
   }

   public static void placeDoor(World worldIn, BlockPos pos, Direction facing, Block door, boolean isRightHinge) {
      BlockPos blockpos = pos.getCollisionShape(facing.func_176746_e());
      BlockPos blockpos1 = pos.getCollisionShape(facing.func_176735_f());
      int i = (worldIn.getBlockState(blockpos1).isRedstoneConductor() ? 1 : 0) + (worldIn.getBlockState(blockpos1.above()).isRedstoneConductor() ? 1 : 0);
      int j = (worldIn.getBlockState(blockpos).isRedstoneConductor() ? 1 : 0) + (worldIn.getBlockState(blockpos.above()).isRedstoneConductor() ? 1 : 0);
      boolean flag = worldIn.getBlockState(blockpos1).getBlock() == door || worldIn.getBlockState(blockpos1.above()).getBlock() == door;
      boolean flag1 = worldIn.getBlockState(blockpos).getBlock() == door || worldIn.getBlockState(blockpos.above()).getBlock() == door;
      if ((!flag || flag1) && j <= i) {
         if (flag1 && !flag || j < i) {
            isRightHinge = false;
         }
      } else {
         isRightHinge = true;
      }

      BlockPos blockpos2 = pos.above();
      boolean flag2 = worldIn.func_175640_z(pos) || worldIn.func_175640_z(blockpos2);
      BlockState iblockstate = door.defaultBlockState().setValue(DoorBlock.field_176520_a, facing).setValue(DoorBlock.field_176521_M, isRightHinge ? EnumHingePosition.RIGHT : EnumHingePosition.LEFT).setValue(DoorBlock.field_176522_N, flag2).setValue(DoorBlock.field_176519_b, flag2);
      worldIn.setBlock(pos, iblockstate.setValue(DoorBlock.field_176523_O, EnumDoorHalf.LOWER), 2);
      worldIn.setBlock(blockpos2, iblockstate.setValue(DoorBlock.field_176523_O, EnumDoorHalf.UPPER), 2);
      worldIn.updateNeighborsAt(pos, door, false);
      worldIn.updateNeighborsAt(blockpos2, door, false);
   }

   public static boolean setTileEntityNBT(World worldIn, @Nullable PlayerEntity player, BlockPos pos, ItemStack stackIn) {
      MinecraftServer minecraftserver = worldIn.getServer();
      if (minecraftserver == null) {
         return false;
      } else {
         CompoundNBT nbttagcompound = stackIn.func_179543_a("BlockEntityTag");
         if (nbttagcompound != null) {
            TileEntity tileentity = worldIn.getBlockEntity(pos);
            if (tileentity != null) {
               if (!worldIn.isClientSide && tileentity.func_183000_F() && (player == null || !player.func_189808_dh())) {
                  return false;
               }

               CompoundNBT nbttagcompound1 = tileentity.save(new CompoundNBT());
               CompoundNBT nbttagcompound2 = nbttagcompound1.func_74737_b();
               nbttagcompound1.func_179237_a(nbttagcompound);
               nbttagcompound1.putInt("x", pos.getX());
               nbttagcompound1.putInt("y", pos.getY());
               nbttagcompound1.putInt("z", pos.getZ());
               if (!nbttagcompound1.equals(nbttagcompound2)) {
                  tileentity.load(nbttagcompound1);
                  tileentity.setChanged();
                  return true;
               }
            }
         }

         return false;
      }
   }

   @OnlyIn(Dist.CLIENT)
   public boolean canPlaceBlockOnSide(World worldIn, BlockPos pos, Direction side, PlayerEntity player, ItemStack stack) {
      Block block = worldIn.getBlockState(pos).getBlock();
      if (block == Blocks.SNOW && block.canSurvive(worldIn, pos)) {
         side = Direction.UP;
      } else if (!block.canSurvive(worldIn, pos)) {
         pos = pos.getCollisionShape(side);
      }

      return worldIn.func_190527_a(this.block, pos, false, side, (Entity)null);
   }

   public String func_77667_c(ItemStack stack) {
      return this.block.getDescriptionId();
   }

   public String func_77658_a() {
      return this.block.getDescriptionId();
   }

   public ItemGroup func_77640_w() {
      return this.block.func_149708_J();
   }

   public void func_150895_a(ItemGroup tab, NonNullList<ItemStack> items) {
      if (this.func_194125_a(tab)) {
         this.block.randomTick(tab, items);
      }

   }

   @OnlyIn(Dist.CLIENT)
   public void appendHoverText(ItemStack stack, @Nullable World worldIn, List<String> tooltip, ITooltipFlag flagIn) {
      super.appendHoverText(stack, worldIn, tooltip, flagIn);
      this.block.func_190948_a(stack, worldIn, tooltip, flagIn);
   }

   public Block getBlock() {
      return this.getBlockRaw() == null ? null : (Block)this.getBlockRaw().delegate.get();
   }

   private Block getBlockRaw() {
      return this.block;
   }

   public boolean placeBlockAt(ItemStack stack, PlayerEntity player, World world, BlockPos pos, Direction side, float hitX, float hitY, float hitZ, BlockState newState) {
      if (!world.setBlock(pos, newState, 11)) {
         return false;
      } else {
         BlockState state = world.getBlockState(pos);
         if (state.getBlock() == this.block) {
            setTileEntityNBT(world, player, pos, stack);
            this.block.onRemove(world, pos, state, player, stack);
            if (player instanceof ServerPlayerEntity) {
               CriteriaTriggers.field_193137_x.func_193173_a((ServerPlayerEntity)player, pos, stack);
            }
         }

         return true;
      }
   }
}
