package com.example.scapeandrunparasites.item;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.init.SRPSounds;
import java.util.List;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.ActionResult;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class ItemBookOfVengeance extends Item {
   private static final int RANGE = 32;
   private static final int COOLDOWN_TICKS = 60;
   private static final int KB_COOLDOWN_TICKS = 80;
   private static final String NBT_KB_NEXT = "srp_kb_next";
   private static final double KB_RADIUS = (double)5.0F;
   private static final double KB_STRENGTH = 2.2;
   private static final double KB_UP = 0.4;
   private static final double KB_SELF_JUMP_Y = 0.42;
   private static final boolean KB_CANCEL_DOWNWARD = true;

   public ItemBookOfVengeance() {
      this.setRegistryName("book_of_vengeance");
      this.stacksTo("srparasites.book_of_vengeance");
      this;
   }

   @OnlyIn(Dist.CLIENT)
   public void appendHoverText(ItemStack stack, World world, List<String> tooltip, ITooltipFlag flag) {
      String base = "item.srparasites.book_of_vengeance.";
      tooltip.add(I18n.get(base + "vengeance0", new Object[0]));
      tooltip.add(I18n.get(base + "vengeance1", new Object[0]));
      tooltip.add(I18n.get(base + "vengeance3", new Object[0]));
      tooltip.add(I18n.get(base + "vengeance5", new Object[0]));
      tooltip.add(I18n.get(base + "vengeance6", new Object[0]));
   }

   public ActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
      ItemStack stack = player.getItemInHand(hand);
      if (player.isShiftKeyDown()) {
         if (!world.isClientSide) {
            if (!(world instanceof ServerWorld)) {
               return new ActionResult(ActionResultType.FAIL, stack);
            }

            ServerWorld ws = (ServerWorld)world;
            if (isKnockbackOnCooldown(stack, ws.getGameTime())) {
               return new ActionResult(ActionResultType.FAIL, stack);
            }

            doKnockbackBurst(ws, player);
            setKnockbackCooldown(stack, ws.getGameTime() + 80L);
            player.swing(hand);
         }

         return new ActionResult(ActionResultType.SUCCESS, stack);
      } else if (player.getCooldowns().isOnCooldown(this)) {
         return new ActionResult(ActionResultType.FAIL, stack);
      } else {
         if (!world.isClientSide) {
            LivingEntity target = findLookTargetLiving(player, (double)32.0F);
            if (target == null) {
               return new ActionResult(ActionResultType.FAIL, stack);
            }

            if (!player.canSee(target)) {
               return new ActionResult(ActionResultType.FAIL, stack);
            }

            VengeanceGrappleHandler.start(player, target);
            player.getCooldowns().addCooldown(this, 60);
            player.swing(hand);
         }

         return new ActionResult(ActionResultType.SUCCESS, stack);
      }
   }

   private static void doKnockbackBurst(ServerWorld ws, PlayerEntity player) {
      ws.playSound((PlayerEntity)null, player.getX(), player.getY(), player.getZ(), SRPSounds.VENGEANCE_CHAIN_IMPACT.get(), SoundCategory.PLAYERS, 1.0F, 1.0F);
      ws.playSound((PlayerEntity)null, player.getX(), player.getY(), player.getZ(), SRPSounds.VENGEANCE_IMPACT.get(), SoundCategory.PLAYERS, 1.0F, 1.0F);
      spawnPinkBurst(ws, new Vector3d(player.getX(), player.getY() + 0.9, player.getZ()), 26);
      AxisAlignedBB box = player.getBoundingBox().inflate((double)5.0F, (double)1.5F, (double)5.0F);

      for(LivingEntity ent : ws.getEntitiesOfClass(LivingEntity.class, box)) {
         if (ent != null && !ent.removed && ent != player) {
            double dx = ent.getX() - player.getX();
            double dz = ent.getZ() - player.getZ();
            double distSq = dx * dx + dz * dz;
            if (distSq < 1.0E-4) {
               dx = (ws.random.nextDouble() - (double)0.5F) * 0.2;
               dz = (ws.random.nextDouble() - (double)0.5F) * 0.2;
               distSq = dx * dx + dz * dz;
            }

            double dist = Math.sqrt(distSq);
            double nx = dx / dist;
            double nz = dz / dist;
            double falloff = (double)1.0F - Math.min((double)1.0F, dist / (double)5.0F);
            double push = 2.2 * (0.45 + 0.55 * falloff);
            ent.xd += nx * push;
            ent.zd += nz * push;
            ent.yd = Math.max(ent.yd, 0.4 + 0.15 * falloff);
            ent.hurtMarked = true;
         }
      }

      player.yd = Math.max(player.yd, 0.42);
      player.hurtMarked = true;
      player.onGround = false;
      player.fallDistance = 0.0F;
      ws.playSound((PlayerEntity)null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_ATTACK_STRONG, SoundCategory.PLAYERS, 0.6F, 1.6F);
      ws.sendParticles(ParticleTypes.CLOUD, player.getX(), player.getY() + 0.1, player.getZ(), 8, (double)0.25F, 0.05, (double)0.25F, 0.02, new int[0]);
   }

   private static void spawnPinkBurst(ServerWorld ws, Vector3d center, int points) {
      double r = (double)1.0F;
      double g = (double)0.25F;
      double b = 0.85;

      for(int i = 0; i < points; ++i) {
         double ox = (ws.random.nextDouble() - (double)0.5F) * 1.1;
         double oy = (ws.random.nextDouble() - (double)0.5F) * 0.6;
         double oz = (ws.random.nextDouble() - (double)0.5F) * 1.1;
         ws.sendParticles(ParticleTypes.REDSTONE, center.x + ox, center.y + oy, center.z + oz, 0, (double)1.0F, (double)0.25F, 0.85, (double)1.0F, new int[0]);
      }

   }

   private static boolean isKnockbackOnCooldown(ItemStack stack, long worldTime) {
      CompoundNBT tag = stack.getTag();
      if (tag == null) {
         return false;
      } else {
         return tag.getLong("srp_kb_next") > worldTime;
      }
   }

   private static void setKnockbackCooldown(ItemStack stack, long nextUseTick) {
      CompoundNBT tag = stack.getTag();
      if (tag == null) {
         tag = new CompoundNBT();
      }

      tag.putLong("srp_kb_next", nextUseTick);
      stack.setTag(tag);
   }

   private static LivingEntity findLookTargetLiving(PlayerEntity player, double range) {
      World world = player.level;
      Vector3d eye = player.getEyePosition(1.0F);
      Vector3d look = player.getViewVector(1.0F);
      Vector3d end = eye.add(look.x * range, look.y * range, look.z * range);
      RayTraceResult blockHit = world.func_147447_a(eye, end, false, true, false);
      if (blockHit != null && blockHit.getType() == Type.BLOCK) {
         end = blockHit.field_72307_f;
      }

      AxisAlignedBB searchBox = player.getBoundingBox().expandTowards(look.x * range, look.y * range, look.z * range).inflate((double)1.0F);
      List<Entity> entities = world.getEntities(player, searchBox);
      LivingEntity best = null;
      double bestDist = Double.MAX_VALUE;

      for(Entity e : entities) {
         if (e instanceof LivingEntity && e.isPickable()) {
            LivingEntity living = (LivingEntity)e;
            if (living != player && !living.removed) {
               AxisAlignedBB bb = living.getBoundingBox().inflate(0.3);
               RayTraceResult hit = bb.func_72327_a(eye, end);
               if (hit != null) {
                  double dist = eye.func_72438_d(hit.field_72307_f);
                  if (dist < bestDist) {
                     bestDist = dist;
                     best = living;
                  }
               }
            }
         }
      }

      if (best != null && !player.canSee(best)) {
         return null;
      } else {
         return best;
      }
   }
}
