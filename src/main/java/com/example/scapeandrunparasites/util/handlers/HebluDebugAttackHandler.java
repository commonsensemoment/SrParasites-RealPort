package com.example.scapeandrunparasites.util.handlers;

import com.example.scapeandrunparasites.entity.monster.derived.EntityHeblu;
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
public class HebluDebugAttackHandler {
   private static final ResourceLocation DEBUG_ITEM_ID = new ResourceLocation("srparasites", "itemmobspawner_heblu");
   public static boolean DEBUG_FORCE_ENABLE_HEBLU_ITEM = false;
   public static boolean DEBUG_ALLOW_CREATIVE_PLAYER_TARGET = false;
   public static boolean DEBUG_TARGET_PLAYER_IF_NO_TARGET = false;

   @SubscribeEvent
   public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
      tryTrigger(event.getEntityPlayer(), event.getHand(), event);
   }

   @SubscribeEvent
   public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
      tryTrigger(event.getEntityPlayer(), event.getHand(), event);
   }

   private static void tryTrigger(PlayerEntity player, Hand hand, PlayerInteractEvent event) {
      if (SRPConfigMobs.hebluDebugSpecialAttack || DEBUG_FORCE_ENABLE_HEBLU_ITEM) {
         if (player != null && !player.level.isClientSide) {
            if (hand == Hand.MAIN_HAND) {
               ItemStack stack = player.getItemInHand(hand);
               if (!stack.isEmpty()) {
                  ResourceLocation heldId = stack.getItem().getRegistryName();
                  if (heldId != null && DEBUG_ITEM_ID.equals(heldId)) {
                     EntityHeblu closestHeblu = findClosestHeblu(player);
                     if (closestHeblu != null) {
                        LivingEntity target = findClosestValidTarget(closestHeblu, player);
                        if (target == null && DEBUG_TARGET_PLAYER_IF_NO_TARGET) {
                           target = player;
                        }

                        if (!closestHeblu.getFlyingState()) {
                           closestHeblu.changeStateTo(true);
                        }

                        if (target != null) {
                           closestHeblu.setTarget(target);
                        }

                        closestHeblu.spawnLightBarrage(target, true);
                        closestHeblu.resetIdleTime();
                        event.setCanceled(true);
                        event.setCancellationResult(ActionResultType.SUCCESS);
                     }
                  }
               }
            }
         }
      }
   }

   private static EntityHeblu findClosestHeblu(PlayerEntity player) {
      AxisAlignedBB box = player.getBoundingBox().inflate((double)48.0F, (double)32.0F, (double)48.0F);
      List<EntityHeblu> list = player.level.getEntitiesOfClass(EntityHeblu.class, box);
      EntityHeblu closest = null;
      double closestDist = Double.MAX_VALUE;

      for(EntityHeblu heblu : list) {
         if (heblu != null && !heblu.removed) {
            double dist = heblu.distanceToSqr(player);
            if (dist < closestDist) {
               closestDist = dist;
               closest = heblu;
            }
         }
      }

      return closest;
   }

   private static LivingEntity findClosestValidTarget(EntityHeblu heblu, PlayerEntity playerUsingItem) {
      AxisAlignedBB box = heblu.getBoundingBox().inflate((double)48.0F, (double)32.0F, (double)48.0F);
      List<LivingEntity> list = heblu.level.getEntitiesOfClass(LivingEntity.class, box);
      LivingEntity closest = null;
      double closestDist = Double.MAX_VALUE;

      for(LivingEntity living : list) {
         if (living != null && !living.removed && living != heblu && !isSRParasitesMob(living)) {
            if (living instanceof PlayerEntity) {
               PlayerEntity targetPlayer = (PlayerEntity)living;
               if (targetPlayer.isSpectator() || targetPlayer.isCreative() && !DEBUG_ALLOW_CREATIVE_PLAYER_TARGET) {
                  continue;
               }
            }

            if (heblu.canSee(living)) {
               double dist = living.distanceToSqr(heblu);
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
