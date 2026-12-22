package com.example.scapeandrunparasites.events;

import com.example.scapeandrunparasites.init.SRPFluids;
import com.example.scapeandrunparasites.init.SRPItems;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class DeadBloodBottleHandler {
   @SubscribeEvent
   public void onRightClickItem(PlayerInteractEvent.RightClickItem e) {
      if (e.getHand() == Hand.MAIN_HAND) {
         PlayerEntity player = e.getEntityPlayer();
         World world = e.getWorld();
         ItemStack held = e.getItemStack();
         if (!held.isEmpty() && held.getItem() == Items.GLASS_BOTTLE) {
            RayTraceResult rt = rayTrace(world, player, true);
            if (rt != null && rt.getType() == Type.BLOCK) {
               BlockPos pos = rt.getBlockPos();
               if (((BlockFluidBase)SRPFluids.DEADBLOOD_FLUID.getBlock()).getQuantaValue(world, pos) > 0) {
                  if (!world.isClientSide) {
                     if (!player.abilities.instabuild) {
                        held.shrink(1);
                     }

                     ItemStack filled = new ItemStack(SRPItems.DEADBLOOD_FLUID.get());
                     if (held.isEmpty()) {
                        player.func_184611_a(Hand.MAIN_HAND, filled);
                     } else if (!player.inventory.add(filled)) {
                        player.drop(filled, false);
                     }

                     world.playSound((PlayerEntity)null, player.getX(), player.getY(), player.getZ(), SoundEvents.field_187615_H, SoundCategory.PLAYERS, 0.9F, 1.0F);
                  }

                  e.setCanceled(true);
                  e.setCancellationResult(ActionResultType.SUCCESS);
               }
            }
         }
      }
   }

   private static RayTraceResult rayTrace(World world, PlayerEntity player, boolean useLiquids) {
      float pitch = player.xRot;
      float yaw = player.yRot;
      Vector3d eye = player.getEyePosition(1.0F);
      float f2 = MathHelper.cos(-yaw * ((float)Math.PI / 180F) - (float)Math.PI);
      float f3 = MathHelper.sin(-yaw * ((float)Math.PI / 180F) - (float)Math.PI);
      float f4 = -MathHelper.cos(-pitch * ((float)Math.PI / 180F));
      float f5 = MathHelper.sin(-pitch * ((float)Math.PI / 180F));
      float x = f3 * f4;
      float z = f2 * f4;
      double reach = player.getAttribute(PlayerEntity.REACH_DISTANCE).getValue();
      Vector3d look = eye.add((double)x * reach, (double)f5 * reach, (double)z * reach);
      return world.func_147447_a(eye, look, useLiquids, !useLiquids, false);
   }
}
