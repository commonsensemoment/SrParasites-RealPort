package com.example.scapeandrunparasites.entity.ai;

import com.example.scapeandrunparasites.entity.ai.misc.EntityCutomAttack;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.util.math.MathHelper;

public class EntityAIAttackMeleeNotGround extends Goal {
    protected EntityParasiteBase attacker;
    protected int attackTick;
    private double attack;
    private double track;
    private int cooldown;
    private int currentCD;
    private double speed;
    private boolean needAir;
   private int off;

   public EntityAIAttackMeleeNotGround(EntityParasiteBase creature, double attackD, double tracking, double spee, boolean air) {
      this.attacker = creature;
      this.attack = attackD * attackD;
      this.track = tracking * tracking;
      this.cooldown = 0;
      this.currentCD = 80;
      this.speed = spee;
      this.needAir = air;
      this.off = 4;
   }

   public EntityAIAttackMeleeNotGround(EntityParasiteBase creature, double attackD, double tracking, double spee, boolean air, int cd, int offs) {
      this(creature, attackD, tracking, spee, air);
      this.currentCD = cd;
      this.off = offs;
   }

    @Override
    public boolean canUse() {
        return this.attacker.getTarget() != null;
    }

   public void tick() {
      LivingEntity entitylivingbase = this.attacker.getTarget();
      if (entitylivingbase != null) {
         if (!entitylivingbase.isAlive()) {
            this.attacker.setTarget((LivingEntity)null);
         } else {
            if (this.needAir) {
               if (this.attacker.isInWater()) {
                  return;
               }
            } else if (!this.attacker.isInWater()) {
               return;
            }

            ++this.cooldown;
            if (this.cooldown < this.currentCD) {
               return;
            }

            this.attacker.getLookControl().setLookAt(entitylivingbase, 30.0F, 30.0F);
            double d0 = this.attacker.distanceToSqr(entitylivingbase.getX(), entitylivingbase.getBoundingBox().minY, entitylivingbase.getZ());
            if (this.attacker.distanceToSqr(entitylivingbase) * 0.85 < this.track && this.attacker.canSee(entitylivingbase)) {
               double dd0 = entitylivingbase.getX() - this.attacker.getX();
               double dd1 = entitylivingbase.getZ() - this.attacker.getZ();
               int yy = entitylivingbase.getY() >= this.attacker.getY() + (double)this.off ? 1 : -1;
               float f = MathHelper.sqrt(dd0 * dd0 + dd1 * dd1);
               EntityParasiteBase var10000 = this.attacker;
               var10000.xd += dd0 / (double)f * this.speed + this.attacker.xd * this.speed;
               var10000 = this.attacker;
               var10000.zd += dd1 / (double)f * this.speed + this.attacker.zd * this.speed;
               this.attacker.yd = yy == 1 ? 0.52 * (double)yy : 0.2 * (double)yy;
               this.attackTick = Math.max(this.attackTick - 1, 0);
               this.checkAndPerformAttack(entitylivingbase, d0);
               if (!this.needAir && entitylivingbase.getY() >= this.attacker.getY() + (double)1.0F) {
                  var10000 = this.attacker;
                  var10000.yd -= 0.2;
               }

               if (this.cooldown > 140) {
                  this.cooldown = 0;
               }
            }
         }

      }
   }

    protected void checkAndPerformAttack(LivingEntity target, double distance) {
        if (this.attack >= distance && 0 >= this.attackTick) {
            this.attackTick = 20;
            EntityCutomAttack thisA = (EntityCutomAttack) this.attacker;
            thisA.attackEntityAsMobAOE(target);
        }
    }
}

