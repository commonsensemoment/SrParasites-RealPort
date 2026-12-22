package com.example.scapeandrunparasites.util;

import com.example.scapeandrunparasites.init.SRPBlocks;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.tile.TileEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Direction;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(
   modid = "srparasites"
)
public final class PottedFlowerHooks {
   @SubscribeEvent
   public static void onRightClick(PlayerInteractEvent.RightClickBlock e) {
      if (e.getFace() != Direction.UP) {
         if (e.getWorld().getBlockState(e.getPos()).getBlock() == Blocks.field_150457_bL) {
            TileEntity te = e.getWorld().getBlockEntity(e.getPos());
            if (te instanceof TileEntityFlowerPot) {
               if (((TileEntityFlowerPot)te).func_184403_b().isEmpty()) {
                  ItemStack held = e.getItemStack();
                  if (!held.isEmpty()) {
                     Item item = held.getItem();
                     Block potted = null;
                     if (item == Item.byBlock(SRPBlocks.ASSIMILATED_BLOSSOM.get())) {
                        potted = SRPBlocks.POTTED_ASSIMILATED_BLOSSOM.get();
                     }

                     if (potted != null) {
                        if (!e.getWorld().isClientSide) {
                           e.getWorld().setBlock(e.getPos(), potted.defaultBlockState(), 3);
                           if (!e.getEntityPlayer().abilities.instabuild) {
                              held.shrink(1);
                           }
                        }

                        e.setCanceled(true);
                        e.setCancellationResult(ActionResultType.SUCCESS);
                     }
                  }
               }
            }
         }
      }
   }
}
