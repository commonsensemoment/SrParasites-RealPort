package com.example.scapeandrunparasites.entity.ai;

import com.example.scapeandrunparasites.entity.monster.derived.EntityKirin;
import com.example.scapeandrunparasites.init.SRPSounds;
import java.util.List;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;

public class EntityAIKirinBlink extends Goal {
   private final EntityKirin kirin;
   private final World world;
   private BlockPos targetPos = null;
   private int chargeTicks = 0;
   private static final int CHARGE_TIME = 60;
   private static final int COOLDOWN_TICKS = 200;
   private int nextAllowedTick = 0;
   private static final double MIN_FAR_DIST_SQ = (double)256.0F;
   private static final int RADIUS_MAX = 24;
   private static final int MAX_TRIES = 64;

   public EntityAIKirinBlink(EntityKirin kirin) {
      this.kirin = kirin;
      this.world = kirin.level;
      this.setFlags(3);
   }

   public boolean canUse() {
      if (this.kirin.tickCount >= this.nextAllowedTick && this.kirin.getParasiteStatus() < 3) {
         LivingEntity target = this.kirin.getTarget();
         if (target == null) {
            return false;
         } else if (!this.kirin.getSensing().canSee(target)) {
            return false;
         } else if (this.isIndoors(target)) {
            return false;
         } else if (this.kirin.distanceToSqr(target) <= (double)256.0F) {
            return false;
         } else {
            BlockPos pos = this.findBlinkSpotNear(target);
            if (pos == null) {
               return false;
            } else {
               this.targetPos = pos;
               return true;
            }
         }
      } else {
         return false;
      }
   }

   public boolean canContinueToUse() {
      return this.chargeTicks > 0;
   }

   public boolean func_75252_g() {
      return false;
   }

   public void start() {
      this.chargeTicks = 60;
      this.kirin.getNavigation().stop();
      this.kirin.xd = (double)0.0F;
      this.kirin.yd = (double)0.0F;
      this.kirin.zd = (double)0.0F;
      this.kirin.setBlinkCharge(this.targetPos, this.chargeTicks);
      this.kirin.playSound(SRPSounds.OMBOO_DEATH.get(), 1.0F, 0.9F);
   }

   public void tick() {
      if (this.targetPos == null) {
         this.chargeTicks = 0;
      } else {
         this.kirin.getNavigation().stop();
         this.kirin.xd = this.kirin.yd = this.kirin.zd = (double)0.0F;
         if (!this.world.isClientSide && this.chargeTicks % 10 == 0) {
            this.kirin.playSound(SoundEvents.field_187685_dH, 0.9F, 1.25F);
         }

         --this.chargeTicks;
         this.kirin.setBlinkCharge(this.targetPos, Math.max(this.chargeTicks, 0));
         if (!this.world.isClientSide && this.chargeTicks <= 0) {
            this.kirin.randomTeleport((double)this.targetPos.getX() + (double)0.5F, (double)this.targetPos.getY(), (double)this.targetPos.getZ() + (double)0.5F);
            this.kirin.playSound(SRPSounds.INFECTEDENDERMAN_PORTAL.get(), 1.0F, 1.0F);
            this.doBlinkLifeSteal();
            this.nextAllowedTick = this.kirin.tickCount + 200;
            this.kirin.clearBlinkCharge();
            this.stop();
         }

      }
   }

   public void stop() {
      this.targetPos = null;
      this.chargeTicks = 0;
   }

   private boolean isIndoors(LivingEntity target) {
      BlockPos head = new BlockPos(target.getX(), target.getY() + (double)target.getStandingEyeHeight(), target.getZ());

      for(int i = 0; i < 3; ++i) {
         if (this.world.canSeeSky(head.above(i))) {
            return false;
         }
      }

      return true;
   }

   private BlockPos findBlinkSpotNear(LivingEntity target) {
      BlockPos tpos = target.blockPosition();

      for(int i = 0; i < 64; ++i) {
         double r = (double)1.5F + this.kirin.getRandom().nextDouble() * (double)22.5F;
         double a = this.kirin.getRandom().nextDouble() * Math.PI * (double)2.0F;
         int x = MathHelper.floor((double)tpos.getX() + (double)0.5F + r * Math.cos(a));
         int z = MathHelper.floor((double)tpos.getZ() + (double)0.5F + r * Math.sin(a));
         int[] ys = new int[]{tpos.getY(), tpos.getY() + 1, tpos.getY() - 1, tpos.getY() + 2, tpos.getY() - 2, tpos.getY() + 3, tpos.getY() - 3, tpos.getY() + 4, tpos.getY() - 4, tpos.getY() + 6, tpos.getY() - 6, tpos.getY() + 8, tpos.getY() - 8};

         for(int y : ys) {
            BlockPos p = new BlockPos(x, y, z);
            if (this.isSpotValid(p) && this.world.canSeeSky(p.above()) && this.hasLineOfSight(target, p)) {
               return p;
            }
         }
      }

      return null;
   }

   private void doBlinkLifeSteal() {
      if (!this.world.isClientSide) {
         double radius = (double)5.0F;
         AxisAlignedBB box = new AxisAlignedBB(this.kirin.getX() - radius, this.kirin.getY() - radius, this.kirin.getZ() - radius, this.kirin.getX() + radius, this.kirin.getY() + radius, this.kirin.getZ() + radius);
         List<LivingEntity> nearby = this.world.getEntitiesOfClass(LivingEntity.class, box, (e) -> e != null && e != this.kirin && e.isAlive() && !this.isSRPEntity(e));
         if (nearby.isEmpty()) {
            this.world.playSound((PlayerEntity)null, this.kirin.getX(), this.kirin.getY(), this.kirin.getZ(), SRPSounds.ALAFHA_HURT.get(), SoundCategory.HOSTILE, 0.7F, 0.9F + this.kirin.getRandom().nextFloat() * 0.2F);
         } else {
            LivingEntity target = (LivingEntity)nearby.get(0);
            float currentHealth = target.getHealth();
            if (!(currentHealth <= 0.0F)) {
               float stolen = currentHealth * 0.5F;
               float newHealth = currentHealth - stolen;
               if (newHealth < 0.0F) {
                  newHealth = 0.0F;
               }

               target.setHealth(newHealth);
               this.forceHurtAnim(target);
               this.world.playSound((PlayerEntity)null, target.getX(), target.getY(), target.getZ(), SRPSounds.CRUX_HURT.get(), SoundCategory.HOSTILE, 1.0F, 0.8F + this.kirin.getRandom().nextFloat() * 0.4F);
               if (stolen > 0.0F) {
                  this.kirin.heal(stolen);
               }

            }
         }
      }
   }

   public void forceHurtAnim(LivingEntity target) {
      target.field_70738_aO = 10;
      target.hurtTime = target.field_70738_aO;
      target.field_70739_aP = 0.0F;
   }

   private boolean isSRPEntity(LivingEntity entity) {
      String name = entity.getClass().getName();
      return name.startsWith("com.example.scapeandrunparasites.entity");
   }

   private boolean isSpotValid(BlockPos p) {
      if (!this.world.hasChunkAt(p)) {
         return false;
      } else {
         AxisAlignedBB aabb = (new AxisAlignedBB(p)).func_186664_h(0.05);
         if (!this.world.noCollision(this.kirin, aabb).isEmpty()) {
            return false;
         } else {
            BlockPos below = p.below();
            return this.world.getBlockState(below).getMaterial().isSolid();
         }
      }
   }

   private boolean hasLineOfSight(LivingEntity target, BlockPos to) {
      Vector3d from = new Vector3d(this.kirin.getX(), this.kirin.getY() + (double)this.kirin.getStandingEyeHeight(), this.kirin.getZ());
      Vector3d dest = new Vector3d((double)to.getX() + (double)0.5F, (double)to.getY() + (double)0.5F, (double)to.getZ() + (double)0.5F);
      RayTraceResult r = this.world.func_147447_a(from, dest, false, true, false);
      return r != null && r.getType() == Type.BLOCK ? false : this.kirin.getSensing().canSee(target);
   }

   public static boolean tryBlinkToNearbyLand(EntityKirin kirin, int horizontalRange, int verticalRange) {
      World world = kirin.level;
      BlockPos origin = kirin.blockPosition();
      BlockPos best = null;
      double bestDistSq = Double.MAX_VALUE;

      for(int dx = -horizontalRange; dx <= horizontalRange; ++dx) {
         for(int dz = -horizontalRange; dz <= horizontalRange; ++dz) {
            int x = origin.getX() + dx;
            int z = origin.getZ() + dz;

            for(int dy = verticalRange; dy >= -verticalRange; --dy) {
               int y = origin.getY() + dy;
               BlockPos p = new BlockPos(x, y, z);
               if (isRecoverySpotValid(world, p)) {
                  double d = kirin.func_174831_c(p);
                  if (d < bestDistSq) {
                     bestDistSq = d;
                     best = p;
                  }
                  break;
               }
            }
         }
      }

      if (best != null) {
         return kirin.randomTeleport((double)best.getX() + (double)0.5F, (double)best.getY(), (double)best.getZ() + (double)0.5F);
      } else {
         return false;
      }
   }

   private static boolean isRecoverySpotValid(World world, BlockPos p) {
      return world.getBlockState(p.below()).isSolidRender() && world.isEmptyBlock(p) && world.isEmptyBlock(p.above()) && world.canSeeSky(p.above());
   }
}
