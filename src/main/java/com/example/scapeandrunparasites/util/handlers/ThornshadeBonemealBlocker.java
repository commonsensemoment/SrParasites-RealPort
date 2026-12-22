package com.example.scapeandrunparasites.util.handlers;

import com.example.scapeandrunparasites.block.BlockThornshade;
import net.minecraft.block.BlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.eventbus.api.Event.Result;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(
   modid = "srparasites"
)
public class ThornshadeBonemealBlocker {
   @SubscribeEvent
   public static void onBonemeal(BonemealEvent event) {
      World world = event.getWorld();
      BlockPos pos = event.getPos();
      BlockState state = world.getBlockState(pos);
      if (state.getBlock() instanceof BlockThornshade) {
         ItemStack stack = event.getStack();
         if (!stack.isEmpty()) {
            if (stack.getItem() == Items.BONE_MEAL) {
               event.setCanceled(true);
               event.setResult(Result.DENY);
            }

         }
      }
   }
}
