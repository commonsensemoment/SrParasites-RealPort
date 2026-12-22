package com.example.scapeandrunparasites.entity.projectile;

import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import com.example.scapeandrunparasites.util.spawn.ParasiteSummon;
import java.util.List;
import net.minecraft.entity.AreaEffectCloudEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Pose;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.potion.Effect;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.registries.ForgeRegistries;

public class EntityDropPod extends EntityParasiteBase {
   private byte owner;

   public EntityDropPod(EntityType<? extends EntityDropPod> type, World worldIn) {
      super(type, worldIn);
      this.goalSelector.removeGoal(this.aiWander);
      this.goalSelector.removeGoal(this.folow);
      this.fuseTime = 80;
      this.type = 61;
      this.setParasiteStatus(1);
      this.killcount = -10.0D;
   }

   public EntityDropPod(World worldIn) {
      this(SRPEntities.DROP_POD.get(), worldIn);
   }

   @Override
   public int getParasiteIDRegister() {
      return 34;
   }

   public EntityDropPod(World worldIn, int points) {
      this(worldIn);
   }

   @Override
   public void push(Entity entityIn) {
   }

   @Override
   protected void doPush(Entity entityIn) {
   }

   public static AttributeModifierMap.MutableAttribute createAttributes() {
      return EntityParasiteBase.createDefaultParasiteAttributes()
              .add(Attributes.MAX_HEALTH, (SRPAttributes.ORONCO_HEALTH + SRPAttributes.TERLA_HEALTH) * 0.1D)
              .add(Attributes.ARMOR, 5.0D)
              .add(Attributes.KNOCKBACK_RESISTANCE, 2.0D);
   }

   @Override
   public void aiStep() {
      super.aiStep();
      if (this.isOnGround()) {
         this.setParasiteStatus(0);
         this.setSelfeState(1);
         this.dyingBurst(false, 2);
      } else {
         this.particleStatus((byte) 12);
      }
   }

   @Override
   protected void selfExplode() {
      boolean flag = ForgeEventFactory.getMobGriefingEvent(this.level, this) && SRPConfigMobs.ratholGriefing;
      ParasiteEventEntity.createExplosion(this.level, this, this.getX(), this.getY(), this.getZ(), 4.0F, flag);
      if (!this.level.isClientSide) {
         this.playSound(SRPSounds.RATHOL_BOOM.get(), 1.0F, 1.0F);
         this.dead = true;
         AxisAlignedBB axisalignedbb = (new AxisAlignedBB(this.getX(), this.getY(), this.getZ(), this.getX() + 1.0D, this.getY() + 1.0D, this.getZ() + 1.0D)).inflate(7.0D);
         List<LivingEntity> moblist = this.level.getEntitiesOfClass(LivingEntity.class, axisalignedbb);

         for (String i : SRPConfigMobs.pod1Effects) {
            if (i == null) continue;
            String[] here = i.split(";");
            if (3 > here.length) continue;
            Effect potionE = ForgeRegistries.POTIONS.getValue(new ResourceLocation(here[2]));
            if (potionE != null) {
               int duration = Integer.parseInt(here[0]) * 20;
               int amp = Integer.parseInt(here[1]);

               for (LivingEntity mob : moblist) {
                  if (mob != this && !(mob instanceof EntityParasiteBase)) {
                     mob.addEffect(new EffectInstance(potionE, duration, amp, false, false));
                  }
               }
            }
         }

         this.remove();
         this.spawnLingeringCloud();
         switch (this.owner) {
            case 62:
               int limit = 0;
               int cap = 0;
               while (SRPConfigMobs.oroncoMaxMobPod > limit && 5 > cap) {
                  if (ParasiteSummon.SummonM(this, SRPConfigMobs.oroncoMobList, 1, this.getX(), this.getY(), this.getZ(), this.getTarget(), false)) {
                     ++limit;
                  } else {
                     ++cap;
                  }
               }
               break;
            case 63:
               ParasiteSummon.spawnM(this, SRPConfigMobs.oroncoMobList, 0, false, this.getCustomName());
               break;
         }
      }
   }

   private void spawnLingeringCloud() {
      AreaEffectCloudEntity entityareaeffectcloud = new AreaEffectCloudEntity(this.level, this.getX(), this.getY(), this.getZ());
      entityareaeffectcloud.setRadius(this.getBbWidth() * 2.0F);
      entityareaeffectcloud.setWaitTime(5);
      entityareaeffectcloud.setRadiusPerTick(-entityareaeffectcloud.getRadius() / (float) entityareaeffectcloud.getDuration());
      entityareaeffectcloud.addEffect(new EffectInstance(Effects.POISON, 300, 0));
      entityareaeffectcloud.addEffect(new EffectInstance(SRPPotions.COTH_E.get(), 3600, 0, false, false));
      this.level.addFreshEntity(entityareaeffectcloud);
   }

   public void setOwner(byte in) {
      this.owner = in;
   }

   @Override
   public boolean causeFallDamage(float distance, float damageMultiplier) {
      return false;
   }

   @Override
   protected float getStandingEyeHeight(Pose poseIn, net.minecraft.entity.EntitySize sizeIn) {
      return 2.1F;
   }
}
