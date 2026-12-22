package com.example.scapeandrunparasites.entity.ai;

import com.example.scapeandrunparasites.entity.ai.misc.EntityCanHaveBodies;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import java.util.List;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.BlockPos;

public class EntityAIFollowBodies extends Goal {
   private final EntityParasiteBase parent;
   private final EntityCanHaveBodies worm;
   private int digCool;
   private int digTicks;
   private double push;
   private double movementV;
   private boolean check;
   private byte checkMove;
   private double evolutionNeed;
   private int digSkillCooldown;
   private int digSkill;
   EntityCanHaveBodies follo;
   LivingEntity follo2;

   public EntityAIFollowBodies(EntityParasiteBase in, double pushDistance, double movement, int digCooldown, double evolution, int digSkillCool) {
      this.parent = in;
      this.worm = (EntityCanHaveBodies)in;
      this.digCool = digCooldown;
      this.push = pushDistance;
      this.movementV = movement;
      this.check = false;
      this.checkMove = 0;
      this.evolutionNeed = evolution;
      this.digSkillCooldown = digSkillCool;
   }

   public boolean canUse() {
      return this.parent.isAlive();
   }

   public void tick() {
      ++this.digSkill;
      if (this.worm.getFollowing() != null) {
         this.followHead();
      } else {
         this.diggingTeleport();
      }

   }

   private void followHead() {
      EntityCanHaveBodies follo = (EntityCanHaveBodies)this.getFather(this.worm.getFollowing());
      if (follo == null) {
         this.worm.setFollowing((EntityCanHaveBodies)null);
         this.parent.remove();
      } else {
         LivingEntity follo2 = (LivingEntity)follo.getEntity();
         if (!follo2.isAlive()) {
            this.parent.hurt(DamageSource.GENERIC, 1000000.0F);
         } else {
            this.parent.setKillC(follo.getKillPoints());
            if (this.parent.getKillC() > this.evolutionNeed && ParasiteEventEntity.canSpawnNext) {
               this.parent.remove();
            }

            this.parent.targetNewCool = 10;
            this.parent.aiWander.setExecutionValues(999999, 2.0F);
            this.parent.setParasiteStatus(-77);
            double dis = this.parent.distanceToSqr(follo2);
            double checkDis = this.push;
            boolean flag = follo.getDigging();
            if (this.parent.srpTicks == 10) {
               this.worm.setDigging(flag);
               this.worm.bodyPartEffect();
            }

            if (this.worm.getBodiesT() - 1 >= this.worm.getBodyNumber()) {
               checkDis = 0.2;
            }

            if (dis > checkDis * checkDis) {
               double str = 0.19;
               if (flag) {
                  if (dis > (double)0.25F) {
                     this.parent.lookAt(follo2);
                  }
               } else {
                  this.parent.lookAt(follo2);
               }

               if (dis > (double)9.0F) {
                  this.parent.copyPosition(follo2);
               }

               double deltaX = follo2.getX() - this.parent.getX();
               double deltaY = follo2.getY() - this.parent.getY();
               double deltaZ = follo2.getZ() - this.parent.getZ();
               double distance = Math.sqrt(deltaX * deltaX + deltaY * deltaY + deltaZ * deltaZ);
               if (distance == (double)0.0F) {
                  return;
               }

               deltaX /= distance;
               deltaY /= distance;
               deltaZ /= distance;
               EntityParasiteBase var10000 = this.parent;
               var10000.xd += deltaX * str;
               var10000 = this.parent;
               var10000.yd += deltaY * str;
               var10000 = this.parent;
               var10000.zd += deltaZ * str;
               this.parent.setWorkTask(false);
            }

         }
      }
   }

   private void diggingTeleport() {
      if (this.parent.getKillC() > this.evolutionNeed && ParasiteEventEntity.canSpawnNext) {
         ParasiteEventEntity.spawnNext(this.parent, this.worm.getEvolution(this.parent.level), true, true);
      }

      if (this.parent.srpTicks == 10) {
         if (this.digCool > 0) {
            --this.digCool;
            if (this.digCool == 3) {
               this.parent.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(this.movementV);
               this.digSkill = 0;
            }

            return;
         }

         if (this.parent.getX() == this.parent.xo && this.parent.getZ() == this.parent.zo) {
            ++this.checkMove;
            if (this.checkMove >= 2 && !this.worm.getDigging()) {
               this.parent.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(this.movementV);
            }
         }

         if (this.worm.getDigging()) {
            this.parent.getNavigation().stop();
            this.parent.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue((double)0.0F);
            this.parent.setParasiteStatus(-5);
            this.worm.setDigging(true);
            ++this.digTicks;
            if (this.digTicks > this.worm.getBodyLength() + 2) {
               if (this.worm.getTargetPos() != null) {
                  if (this.parent.getTarget() != null) {
                     this.worm.setTargetPos(this.parent.getTarget().blockPosition());
                  }

                  if (ParasiteEventEntity.teleportDigging(this.parent, 10.0F, this.worm.getTargetPos(), 4, 1)) {
                     this.worm.setTargetPos((BlockPos)null);
                  }
               }

               if (this.digTicks > this.worm.getBodyLength() * 2 + 2) {
                  this.digTicks = 0;
                  this.digCool = 5;
                  this.worm.setDigging(false);
                  this.parent.setParasiteStatus(0);
               }
            }
         } else if (this.parent.getTarget() != null && this.parent.onGround) {
            double distanceEn = this.parent.distanceToSqr(this.parent.getTarget());
            if ((distanceEn > (double)196.0F || !this.parent.canSee(this.parent.getTarget()) && distanceEn > (double)49.0F) && this.digSkill > this.digSkillCooldown) {
               this.digSkill = 0;
               this.worm.setDigging(true);
               this.worm.setTargetPos(this.parent.getTarget().blockPosition());
            }
         } else {
            this.worm.setDigging(false);
            this.worm.setTargetPos((BlockPos)null);
         }
      }

   }

   private Entity getFather(UUID uuid) {
      List<Entity> serverList = this.parent.level.field_72996_f;

      for(int x = 0; x < serverList.size(); ++x) {
         if (uuid.equals(((Entity)serverList.get(x)).getUUID())) {
            return (Entity)serverList.get(x);
         }
      }

      return null;
   }
}
