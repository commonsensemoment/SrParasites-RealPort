package com.example.scapeandrunparasites.entity.ai.misc;

import com.example.scapeandrunparasites.entity.ai.EntityAINearestAttackableTargetStatus;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.merchant.villager.VillagerEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.WaterMobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.potion.EffectInstance;
import net.minecraft.world.World;

public abstract class EntityPAncient extends EntityPMalleable {
    public EntityPAncient(EntityType<? extends EntityPAncient> type, World worldIn) {
        super(type, worldIn);
        this.targetSelector.addGoal(4, new EntityAINearestAttackableTargetStatus(this, PlayerEntity.class, 0, false, false, (Predicate<LivingEntity>) null, SRPConfig.preeminentSneakPen, SRPConfig.preeminentInviPen));
        if (SRPConfig.mobattacking) {
            this.targetSelector.addGoal(4, new EntityAINearestAttackableTargetStatus(this, MobEntity.class, 0, !SRPConfigSystems.useOneMind, !SRPConfigSystems.useOneMind, new Predicate<LivingEntity>() {
                @Override
                public boolean test(@Nullable LivingEntity entity) {
                    return !(entity instanceof WaterMobEntity) && !(entity instanceof AnimalEntity) && !(entity instanceof VillagerEntity) && !ParasiteEventEntity.checkEntity(entity, SRPConfig.mobattackingBlackList, SRPConfig.mobattackingBlackListWhite);
                }
            }, SRPConfig.preeminentSneakPen, SRPConfig.preeminentInviPen));
        }

        this.xpReward = SRPAttributes.XP_ADAPTED;
        this.canD = SRPConfig.ancientdespawn;
        this.damageCap = SRPConfig.ancientCap;
        this.canModRender = 1;
        this.killcount = -10.0D;
        this.noCulling = true;
        this.pointCap = SRPConfig.ancientPointCap;
        this.pointReduction = SRPConfig.ancientPointRed;
        this.chanceLearn = SRPConfig.ancientChanceLe;
        this.chanceLearnFire = SRPConfig.ancientChanceLeFire;
        this.DamageTypeCap = SRPConfig.ancientPointDamCap;
        this.MiniDamage = SRPConfig.ancientMinDamage;
        this.regen = SRPConfig.ancientRegen * SRPConfig.globalHealthMultiplier;
        this.oneMindDeathValue = SRPConfig.ancientOneMindDeathV;
        this.valueEvDeath = SRPConfig.ancientLoosingEPValue;
    }

    protected void fearPlayer(LivingEntity player) {
        try {
            if (player == null) {
                return;
            }
            if (!this.canSee(player)) {
                return;
            }
            EffectInstance fear = player.getEffect(SRPPotions.FEAR_E.get());
            if (fear == null || 3 > fear.getAmplifier()) {
                player.addEffect(new EffectInstance(SRPPotions.FEAR_E.get(), 300, 3, false, false));
            }
        } catch (Exception var3) {
        }
    }

    @Override
    public boolean doHurtTarget(Entity entityIn) {
        boolean flag = super.doHurtTarget(entityIn);
        if (flag && entityIn instanceof LivingEntity && 1.0D > this.random.nextDouble()) {
            LivingEntity target = (LivingEntity) entityIn;
            if (!target.hasEffect(SRPPotions.COTH_E.get())) {
                if (target.hasEffect(SRPPotions.EPEL_E.get())) {
                    if (this.random.nextDouble() >= SRPConfigSystems.epelChanceCOTH) {
                        target.addEffect(new EffectInstance(SRPPotions.COTH_E.get(), 3600, 0, false, false));
                    }
                } else {
                    target.addEffect(new EffectInstance(SRPPotions.COTH_E.get(), 3600, 0, false, false));
                }
            }
        }
        return flag;
    }

    @Override
    public boolean causeFallDamage(float distance, float damageMultiplier) {
        if (distance >= 100.0F) {
            return super.causeFallDamage(distance, damageMultiplier);
        }
        return false;
    }

    @Override
    public boolean scaryOrbEffect(LivingEntity in, int mobs) {
        return super.scaryOrbEffect(in, mobs);
    }
}
