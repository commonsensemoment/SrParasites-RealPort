package com.example.scapeandrunparasites.util.handlers;

import com.example.scapeandrunparasites.entity.monster.derived.EntityKirin;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import java.util.List;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Hand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(
   modid = "srparasites"
)
public class KirinDebugAttackHandler {
   private static final ResourceLocation DEBUG_ITEM_ID = new ResourceLocation("srparasites", "itemmobspawner_kirin");
   public static boolean DEBUG_FORCE_ENABLE_KIRIN_ITEM = false;

   @SubscribeEvent
   public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
      tryTrigger(event.getEntityPlayer(), event.getHand(), event);
   }

   @SubscribeEvent
   public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
      tryTrigger(event.getEntityPlayer(), event.getHand(), event);
   }

   private static void tryTrigger(PlayerEntity player, Hand hand, PlayerInteractEvent event) {
      if (SRPConfigMobs.kirinDebugSpecialAttack || DEBUG_FORCE_ENABLE_KIRIN_ITEM) {
         if (player != null && !player.level.isClientSide) {
            if (hand == Hand.MAIN_HAND) {
               ItemStack stack = player.getItemInHand(hand);
               if (!stack.isEmpty()) {
                  ResourceLocation heldId = stack.getItem().getRegistryName();
                  if (heldId != null && DEBUG_ITEM_ID.equals(heldId)) {
                     EntityKirin closestKirin = findClosestKirin(player);
                     if (closestKirin != null) {
                        LivingEntity target = closestKirin.getTarget();
                        if (!isValidTargetForDebug(closestKirin, target)) {
                           target = findClosestValidTarget(closestKirin, player);
                        }

                        if (target == null && SRPConfigMobs.kirinDebugTargetPlayerIfNoTarget) {
                           target = player;
                        }

                        if (target != null) {
                           closestKirin.setTarget(target);
                           closestKirin.spawnJudgementCuts(target);
                           closestKirin.resetIdleTime();
                           event.setCanceled(true);
                           event.setCancellationResult(ActionResultType.SUCCESS);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static boolean isValidTargetForDebug(EntityKirin kirin, LivingEntity living) {
      if (living != null && !living.removed) {
         if (living == kirin) {
            return false;
         } else if (isSRParasitesMob(living)) {
            return false;
         } else {
            if (living instanceof PlayerEntity) {
               PlayerEntity targetPlayer = (PlayerEntity)living;
               if (targetPlayer.isSpectator()) {
                  return false;
               }

               if (targetPlayer.isCreative() && !SRPConfigMobs.kirinDebugTargetCreativePlayers) {
                  return false;
               }
            }

            return kirin.canSee(living);
         }
      } else {
         return false;
      }
   }

   private static EntityKirin findClosestKirin(PlayerEntity player) {
      AxisAlignedBB box = player.getBoundingBox().inflate((double)48.0F, (double)32.0F, (double)48.0F);
      List<EntityKirin> list = player.level.getEntitiesOfClass(EntityKirin.class, box);
      EntityKirin closest = null;
      double closestDist = Double.MAX_VALUE;

      for(EntityKirin kirin : list) {
         if (kirin != null && !kirin.removed) {
            double dist = kirin.distanceToSqr(player);
            if (dist < closestDist) {
               closestDist = dist;
               closest = kirin;
            }
         }
      }

      return closest;
   }

   private static LivingEntity findClosestValidTarget(EntityKirin kirin, PlayerEntity playerUsingItem) {
      AxisAlignedBB box = kirin.getBoundingBox().inflate((double)48.0F, (double)32.0F, (double)48.0F);
      List<LivingEntity> list = kirin.level.getEntitiesOfClass(LivingEntity.class, box);
      LivingEntity closest = null;
      double closestDist = Double.MAX_VALUE;

      for(LivingEntity living : list) {
         if (living != null && !living.removed && living != kirin && !isSRParasitesMob(living)) {
            if (living instanceof PlayerEntity) {
               PlayerEntity targetPlayer = (PlayerEntity)living;
               if (targetPlayer.isSpectator() || targetPlayer.isCreative() && !SRPConfigMobs.kirinDebugTargetCreativePlayers) {
                  continue;
               }
            }

            if (kirin.canSee(living)) {
               double dist = living.distanceToSqr(kirin);
               if (dist < closestDist) {
                  closestDist = dist;
                  closest = living;
               }
            }
         }
      }

      return closest;
   }

   private static boolean isSRParasitesMob(LivingEntity living) {
      String className = living.getClass().getName();
      return className.startsWith("com.example.scapeandrunparasites.entity.monster.");
   }
}
