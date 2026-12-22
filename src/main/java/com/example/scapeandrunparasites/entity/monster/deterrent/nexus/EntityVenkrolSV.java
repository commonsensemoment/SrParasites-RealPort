package com.example.scapeandrunparasites.entity.monster.deterrent.nexus;

import com.example.scapeandrunparasites.entity.EntityBodyModel;
import com.example.scapeandrunparasites.entity.ai.EntityAIBlockInfest;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPBeckon;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPStationaryArchitect;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Pose;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerBossInfo;

public class EntityVenkrolSV extends EntityPBeckon {

   public EntityVenkrolSV(EntityType<? extends EntityVenkrolSV> type, World worldIn) {
      super(type, worldIn);
      this.bossInfo = (ServerBossInfo)(new ServerBossInfo(this.getDisplayName(), Color.RED, Overlay.PROGRESS)).setDarkenScreen(false);
      this.noCulling = true;
      this.xpReward = SRPAttributes.XP_ADAPTED * 4;
      this.buried = 0.1;
      this.setParasiteStatus(3);
      this.damageCap = SRPConfig.nexussivCap;
      this.pointCap = SRPConfig.nexussivPointCap;
      this.pointReduction = SRPConfig.nexussivPointRed;
      this.chanceLearn = SRPConfig.nexussivChanceLe;
      this.chanceLearnFire = SRPConfig.nexussivChanceLeFire;
      this.DamageTypeCap = SRPConfig.nexussivPointDamCap;
      this.head = new EntityBodyModel(this, 2.2F, 3.7F, 1.0F, 0.0F, 13.3F, -1, 1, false, 0.2F);
      this.head.setSkin(3);
      this.base = new EntityBodyModel(this, 3.2F, 1.2F, 1.0F, 0.0F, 0.0F, -1, 2, false, 0.2F);
      this.base.setSkin(2);
      this.valueEvDeath = SRPConfig.nexussivLoosingEPValue;
   }

   public EntityVenkrolSV(World worldIn) {
      this(SRPEntities.VENKROLSV.get(), worldIn);
   }

   @Override
   public int getParasiteIDRegister() {
      return 42;
   }

   @Override
   protected void registerGoals() {
      this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
   }

   public static AttributeModifierMap.MutableAttribute createAttributes() {
      return EntityParasiteBase.createDefaultParasiteAttributes()
            .add(Attributes.MAX_HEALTH, SRPAttributes.VENKROLSII_HEALTH)
            .add(Attributes.ARMOR, SRPAttributes.VENKROLSII_ARMOR)
            .add(Attributes.MOVEMENT_SPEED, 0.0D)
            .add(Attributes.ATTACK_DAMAGE, SRPAttributes.VENKROLSII_ATTACK_DAMAGE)
            .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
            .add(Attributes.FOLLOW_RANGE, 24.0D);
   }

   public void aiStep() {
      super.aiStep();
      this.head.tick();
      this.base.tick();
   }

   @Override
   protected float getStandingEyeHeight(Pose poseIn, EntitySize sizeIn) {
      return 8.5F;
   }

   public void remove() {
      if (this.head != null) {
         this.level.remove(this.head);
      }

      if (this.base != null) {
         this.level.remove(this.base);
      }

      super.remove();
   }

   @Override
   public float getBombDamage() {
      return (float) SRPAttributes.VENKROLSIV_ATTACK_DAMAGE;
   }
   private EntityBodyModel head;
   private EntityBodyModel base;
   private int ticksss;
   private final ServerBossInfo bossInfo;
}