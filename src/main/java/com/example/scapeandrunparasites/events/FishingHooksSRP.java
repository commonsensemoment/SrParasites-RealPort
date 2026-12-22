package com.example.scapeandrunparasites.events;

import com.example.scapeandrunparasites.init.SRPItems;
import java.util.Locale;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.ItemFishedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class FishingHooksSRP {
   public static void register() {
      MinecraftForge.EVENT_BUS.register(new FishingHooksSRP());
   }

   @SubscribeEvent
   public void onItemFished(ItemFishedEvent e) {
      EntityFishHook hook = e.getHookEntity();
      if (hook != null) {
         World w = hook.level;
         if (!w.isClientSide) {
            BlockPos pos = new BlockPos(hook.getX(), hook.getY(), hook.getZ());
            Biome biome = w.getBiome(pos);
            boolean inHarlequin = false;
            ResourceLocation bn = (ResourceLocation)Biome.field_185377_q.func_177774_c(biome);
            if (bn != null) {
               String path = bn.getPath();
               inHarlequin = path != null && path.toLowerCase(Locale.ROOT).contains("harlequin");
            }

            boolean inDeadblood = false;
            ResourceLocation blockName = w.getBlockState(pos).getBlock().getRegistryName();
            if (blockName != null) {
               String bp = blockName.getPath();
               inDeadblood = bp != null && bp.toLowerCase(Locale.ROOT).contains("deadblood");
            }

            if (inHarlequin || inDeadblood) {
               e.getDrops().clear();
               e.getDrops().add(new ItemStack(SRPItems.fishlin.get()));
            }

         }
      }
   }
}
