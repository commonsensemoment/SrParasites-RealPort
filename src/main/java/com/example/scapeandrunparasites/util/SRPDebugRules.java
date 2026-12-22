package com.example.scapeandrunparasites.util;

import net.minecraft.world.GameRules;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(
   modid = "srparasites"
)
public final class SRPDebugRules {
   public static final String RULE_FORCE_HARLEQUIN = "srpForceHarlequin";

   private SRPDebugRules() {
   }

   @SubscribeEvent
   public static void onWorldLoad(WorldEvent.Load e) {
      if (!e.getWorld().isClientSide) {
         GameRules rules = e.getWorld().getGameRules();
         if (!rules.func_82765_e("srpForceHarlequin")) {
            rules.func_180262_a("srpForceHarlequin", "false", ValueType.BOOLEAN_VALUE);
         }

      }
   }
}
