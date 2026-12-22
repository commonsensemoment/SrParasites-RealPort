package com.example.scapeandrunparasites.item;

import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPSounds;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class ItemThornshadeBerry extends ItemBase {
   public ItemThornshadeBerry() {
      super("thornshade_berry", 64, (byte)30);
   }

   public ActionResultType useOn(PlayerEntity player, World worldIn, BlockPos pos, Hand hand, Direction facing, float hitX, float hitY, float hitZ) {
      ItemStack stack = player.getItemInHand(hand);
      if (facing != Direction.UP) {
         return ActionResultType.FAIL;
      } else {
         BlockState clickedState = worldIn.getBlockState(pos);
         Block clickedBlock = clickedState.getBlock();
         BlockPos placePos = clickedBlock.canSurvive(worldIn, pos) ? pos : pos.above();
         if (!player.mayUseItemAt(placePos, facing, stack)) {
            return ActionResultType.FAIL;
         } else if (!SRPBlocks.Thornshade.get().checkBush(worldIn, placePos)) {
            return ActionResultType.FAIL;
         } else {
            BlockState placeState = SRPBlocks.Thornshade.get().getStateForPlacement(worldIn, placePos, facing, hitX, hitY, hitZ, 0, player, hand);
            if (!worldIn.isClientSide) {
               if (!worldIn.setBlock(placePos, placeState, 11)) {
                  return ActionResultType.FAIL;
               }

               if (!player.abilities.instabuild) {
                  stack.shrink(1);
               }

               worldIn.playSound((PlayerEntity)null, placePos, SRPSounds.BLOCKINFEST_BREAK.get(), SoundCategory.BLOCKS, 1.0F, 1.0F);
            }

            return ActionResultType.SUCCESS;
         }
      }
   }

   public int getUseDuration(ItemStack stack) {
      return 10;
   }

   public UseAction getUseAnimation(ItemStack stack) {
      return UseAction.EAT;
   }

   public ActionResult<ItemStack> use(World worldIn, PlayerEntity playerIn, Hand handIn) {
      ItemStack stack = playerIn.getItemInHand(handIn);
      if (playerIn.func_71043_e(true)) {
         playerIn.startUsingItem(handIn);
         return new ActionResult(ActionResultType.SUCCESS, stack);
      } else {
         return new ActionResult(ActionResultType.FAIL, stack);
      }
   }

   public ItemStack finishUsingItem(ItemStack stack, World worldIn, LivingEntity entityLiving) {
      if (entityLiving instanceof PlayerEntity) {
         PlayerEntity player = (PlayerEntity)entityLiving;
         if (!worldIn.isClientSide) {
            player.func_71024_bL().func_75122_a(2, 0.1F);
            player.hurt(DamageSource.MAGIC, 4.0F);
            if (!player.abilities.instabuild) {
               stack.shrink(1);
            }
         }

         worldIn.playSound((PlayerEntity)null, player.getX(), player.getY(), player.getZ(), SoundEvents.field_187800_eb, player.getSoundSource(), 1.0F, 1.0F);
         player.playSound(SRPSounds.FLESH_GROW.get(), 10.0F, 1.0F);
      }

      return stack;
   }
}
