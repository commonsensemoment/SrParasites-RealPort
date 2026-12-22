package com.example.scapeandrunparasites.entity.monster.ancient;

import com.example.scapeandrunparasites.client.particle.SRPEnumParticle;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.spawn.ParasiteSummon;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Pose;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.world.World;

public class EntityOroncoTen extends EntityParasiteBase {
   private int ticksGround;
   private int maxMobs;

   public EntityOroncoTen(EntityType<? extends EntityOroncoTen> type, World worldIn) {
      super(type, worldIn);
      this.goalSelector.removeGoal(this.aiWander);
      this.goalSelector.removeGoal(this.folow);
      this.noCulling = true;
      this.canD = SRPConfig.ancientdespawn;
      this.killcount = -10.0D;
      this.type = 62;
   }

   public EntityOroncoTen(World worldIn) {
      this(SRPEntities.ORONCO_TEN.get(), worldIn);
   }

   @Override
   public int getParasiteIDRegister() {
      return 35;
   }

   public static AttributeModifierMap.MutableAttribute createAttributes() {
      return EntityParasiteBase.createDefaultParasiteAttributes()
              .add(Attributes.MAX_HEALTH, SRPAttributes.ORONCO_HEALTH * 0.25D)
              .add(Attributes.ARMOR, SRPAttributes.ORONCO_ARMOR * 0.25D)
              .add(Attributes.MOVEMENT_SPEED, 0.0D)
              .add(Attributes.KNOCKBACK_RESISTANCE, 2.0D)
              .add(Attributes.FOLLOW_RANGE, 64.0D);
   }

   public void aiStep() {
      super.aiStep();
      if (this.onGround) {
         ++this.ticksGround;
         if (this.ticksGround > 200 && !this.level.isClientSide) {
            if (this.ticksGround % 20 == 0 && this.nearbydangerous() && this.maxMobs < 10) {
               if (ParasiteSummon.SummonM(this, new String[]{"srparasites:lodo;1;1"}, 2, 3, this.getTarget())) {
                  ++this.maxMobs;
               } else if (this.maxMobs >= 10) {
                  this.remove();
               }
            }
         } else if (this.level.isClientSide && this.ticksGround > 200) {
            this.spawnParticles(SRPEnumParticle.GCLOUD, 91, 81, 75);
            this.spawnParticles(SRPEnumParticle.GCLOUD, 164, 174, 180);
            this.spawnParticles(SRPEnumParticle.GCLOUD, 91, 81, 75);
            this.spawnParticles(SRPEnumParticle.GCLOUD, 164, 174, 180);
         }
      }

   }

   private boolean nearbydangerous() {
      int k = 0;
      AxisAlignedBB axisalignedbb = (new AxisAlignedBB(this.getX(), this.getY(), this.getZ(), this.getX() + 1.0D, this.getY() + 1.0D, this.getZ() + 1.0D)).inflate(16.0D);

      for (LivingEntity mob : this.level.getEntitiesOfClass(LivingEntity.class, axisalignedbb)) {
         if (mob != this && mob instanceof EntityParasiteBase && mob.isAlive()) {
            --k;
         } else if (mob.isAlive()) {
            ++k;
         }
      }

      return k > 0;
   }

   @Override
   public boolean causeFallDamage(float distance, float damageMultiplier) {
      return false;
   }

   @Override
   protected float getStandingEyeHeight(Pose poseIn, EntitySize sizeIn) {
      return 0.5F;
   }
}