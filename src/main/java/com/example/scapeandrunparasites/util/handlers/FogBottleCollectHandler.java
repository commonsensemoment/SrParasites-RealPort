package com.example.scapeandrunparasites.util.handlers;

import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPItems;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class FogBottleCollectHandler {
   @SubscribeEvent
   public void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
      this.tryCollectFog(event.getWorld(), event.getEntityPlayer(), event.getHand(), event);
   }

   @SubscribeEvent
   public void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
      this.tryCollectFog(event.getWorld(), event.getEntityPlayer(), event.getHand(), event);
   }

   private void tryCollectFog(World world, PlayerEntity player, Hand hand, PlayerInteractEvent event) {
      if (world != null && player != null && hand != null) {
         ItemStack held = player.getItemInHand(hand);
         if (!held.isEmpty() && held.getItem() == Items.GLASS_BOTTLE) {
            BlockPos fogPos = this.findFogInLook(world, player);
            if (fogPos != null) {
               event.setCanceled(true);
               event.setCancellationResult(ActionResultType.SUCCESS);
               if (!world.isClientSide) {
                  if (!player.abilities.instabuild) {
                     held.shrink(1);
                  }

                  ItemStack fogBottle = new ItemStack(SRPItems.FOG_BOTTLE.get());
                  if (!player.inventory.add(fogBottle)) {
                     player.drop(fogBottle, false);
                  }

                  world.playSound((PlayerEntity)null, fogPos, SoundEvents.field_187615_H, SoundCategory.BLOCKS, 1.0F, 1.0F);
                  world.setBlock(fogPos, Blocks.AIR.defaultBlockState(), 3);
               }
            }
         }
      }
   }

   private BlockPos findFogInLook(World world, PlayerEntity player) {
      double reach = (double)5.0F;
      if (player instanceof ServerPlayerEntity) {
         reach = ((ServerPlayerEntity)player).field_71134_c.getBlockReachDistance();
      }

      Vector3d eyes = player.getEyePosition(1.0F);
      Vector3d look = player.getViewVector(1.0F);
      BlockPos lastPos = null;

      for(double d = (double)0.0F; d <= reach; d += 0.15) {
         Vector3d point = eyes.add(look.x * d, look.y * d, look.z * d);
         BlockPos pos = new BlockPos(point.x, point.y, point.z);
         if (!pos.equals(lastPos)) {
            lastPos = pos;
            BlockState state = world.getBlockState(pos);
            if (state.getBlock() == SRPBlocks.ParasiteFog.get()) {
               return pos;
            }
         }
      }

      return null;
   }
}
