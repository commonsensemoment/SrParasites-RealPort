package com.example.scapeandrunparasites.bestiary.blocks;

import com.example.scapeandrunparasites.bestiary.cap.BestiaryCapability;
import com.example.scapeandrunparasites.bestiary.cap.IBestiaryProgress;
import com.example.scapeandrunparasites.bestiary.net.BestiaryNetwork;
import com.example.scapeandrunparasites.bestiary.net.PacketBestiarySync;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Direction;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(
   modid = "srparasites"
)
public class BlockDiscoveryHandler {
   @SubscribeEvent
   public static void onPlayerTick(TickEvent.PlayerTickEvent e) {
      if (e.phase == Phase.END) {
         PlayerEntity player = e.player;
         if (player != null && player.level != null && !player.level.isClientSide) {
            if (player instanceof ServerPlayerEntity) {
               ServerPlayerEntity p = (ServerPlayerEntity)player;
               IBestiaryProgress prog = (IBestiaryProgress)p.getCapability(BestiaryCapability.CAP, (Direction)null);
               if (prog != null) {
                  boolean changed = false;
                  if (p.inventory != null) {
                     changed |= scanInventory(p.inventory, prog);
                  }

                  if (changed) {
                     BestiaryNetwork.CH.sendTo(new PacketBestiarySync(prog), p);
                  }

               }
            }
         }
      }
   }

   private static boolean scanInventory(IInventory inv, IBestiaryProgress prog) {
      boolean changed = false;

      for(int i = 0; i < inv.getContainerSize(); ++i) {
         ItemStack st = inv.getItem(i);
         if (!st.isEmpty() && st.getItem() instanceof BlockItem) {
            BlockItem itemBlock = (BlockItem)st.getItem();
            ResourceLocation id = itemBlock.func_179223_d().getRegistryName();
            if (id != null) {
               BlockBestiaryEntry entry = SRPBlockCompendiumRegistry.get(id);
               if (entry != null && !prog.hasSeenBlock(id)) {
                  prog.markBlockSeen(id);
                  changed = true;
               }
            }
         }
      }

      return changed;
   }
}
