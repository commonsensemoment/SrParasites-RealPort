package com.example.scapeandrunparasites.entity.ai.misc;

import com.example.scapeandrunparasites.block.BlockGore;
import com.example.scapeandrunparasites.client.particle.SRPEnumParticle;
import com.example.scapeandrunparasites.entity.EntityRemain;
import com.example.scapeandrunparasites.entity.ai.EntityAINearestAttackableTargetStatus;
import com.example.scapeandrunparasites.entity.ai.EntityAISkill;
import com.example.scapeandrunparasites.entity.projectile.EntityGore;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.world.SRPSaveData;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.BushBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.merchant.villager.VillagerEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.WaterMobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.potion.EffectInstance;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.eventbus.api.Event;

public abstract class EntityPAdapted extends EntityPMalleable {
    public EntityPAdapted(EntityType<? extends EntityPAdapted> type, World worldIn) {
        super(type, worldIn);
        this.targetSelector.addGoal(4, new EntityAINearestAttackableTargetStatus(this, PlayerEntity.class, 0, SRPConfig.adaptedWalls, false, (Predicate<LivingEntity>) null, SRPConfig.adaptedSneakPen, SRPConfig.adaptedInviPen));
        if (SRPConfig.canOrbAttack) {
            this.goalSelector.addGoal(2, new EntityAISkill(this, 80, 4, false, 21));
        }

        if (SRPConfig.mobattacking) {
            this.targetSelector.addGoal(4, new EntityAINearestAttackableTargetStatus(this, MobEntity.class, 0, SRPConfig.adaptedWalls, false, new Predicate<LivingEntity>() {
                @Override
                public boolean test(@Nullable LivingEntity entity) {
                    return !(entity instanceof WaterMobEntity) && !(entity instanceof AnimalEntity) && !(entity instanceof VillagerEntity) && !ParasiteEventEntity.checkEntity(entity, SRPConfig.mobattackingBlackList, SRPConfig.mobattackingBlackListWhite);
                }
            }, SRPConfig.adaptedSneakPen, SRPConfig.adaptedInviPen));
        }

        this.xpReward = SRPAttributes.XP_ADAPTED;
        this.canD = SRPConfig.adapteddespawn;
        this.damageCap = SRPConfig.adaptedCap;
        this.canModRender = 1;
        this.type = 41;
        this.fuseOrb = 13;
        this.orbStartTimer = 15;
        this.foodSteal = SRPConfig.adaptedFoodSteal;
        this.orbItemCool = SRPConfig.adaptedItemOrbCooldown * 20;
        this.pointCap = SRPConfig.adaptedPointCap;
        this.pointReduction = SRPConfig.adaptedPointRed;
        this.chanceLearn = SRPConfig.adaptedChanceLe;
        this.chanceLearnFire = SRPConfig.adaptedChanceLeFire;
        this.DamageTypeCap = SRPConfig.adaptedPointDamCap;
        this.MiniDamage = SRPConfig.adaptedMinDamage;
        this.regen = SRPConfig.adaptedRegen * SRPConfig.globalHealthMultiplier;
        this.oneMindDeathValue = SRPConfig.adaptedOneMindDeathV;
        this.regenEff = 2;
        this.foodRott = SRPConfig.adaptedFoodChance;
        this.foodRootNumber = SRPConfig.adaptedFoodAmount;
        this.valueEvDeath = SRPConfig.adaptedLoosingEPValue;
    }

    @Override
    public void aiStep() {
        super.aiStep();
    }

    @Override
    public void checkDespawn() {
        if (!SRPConfigSystems.useEvolution) {
            super.checkDespawn();
        } else {
            Event.Result result = null;
            boolean flag = this.isPersistenceRequired();
            if (this.isNoAi()) {
                this.noActionTime = 0;
            } else if ((this.noActionTime & 31) == 31 && (result = ForgeEventFactory.canEntityDespawn(this)) != Event.Result.DEFAULT) {
                if (result == Event.Result.DENY) {
                    this.noActionTime = 0;
                } else {
                    SRPSaveData data = SRPSaveData.get(this.level);
                    data.setTotalKills(SRPSaveData.getDimId(this.level), SRPConfigSystems.valueEvolutionDespawn, true, this.level, true);
                    this.spawnCyst();
                    this.storeBefDes();
                    this.remove();
                }
            } else {
                Entity entity = this.level.getNearestPlayer(this, -1.0D);
                if (entity != null) {
                    double d0 = entity.getX() - this.getX();
                    double d1 = entity.getY() - this.getY();
                    double d2 = entity.getZ() - this.getZ();
                    double d3 = d0 * d0 + d1 * d1 + d2 * d2;
                    if (!flag && d3 > 16384.0D) {
                        SRPSaveData data = SRPSaveData.get(this.level);
                        data.setTotalKills(SRPSaveData.getDimId(this.level), SRPConfigSystems.valueEvolutionDespawn, true, this.level, true);
                        this.spawnCyst();
                        this.storeBefDes();
                        this.remove();
                    }

                    if (this.noActionTime > 600 && this.random.nextInt(800) == 0 && d3 > 1024.0D && !flag) {
                        SRPSaveData data = SRPSaveData.get(this.level);
                        data.setTotalKills(SRPSaveData.getDimId(this.level), SRPConfigSystems.valueEvolutionDespawn, true, this.level, true);
                        this.spawnCyst();
                        this.storeBefDes();
                        this.remove();
                    } else if (1024.0D > d3) {
                        this.noActionTime = 0;
                    }
                }
            }
        }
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
            if (fear == null || 2 > fear.getAmplifier()) {
                player.addEffect(new EffectInstance(SRPPotions.FEAR_E.get(), 300, 2, false, false));
            }
        } catch (Exception var3) {
        }
    }

    @Override
    public boolean doHurtTarget(Entity entityIn) {
        boolean flag = super.doHurtTarget(entityIn);
        if (flag && entityIn instanceof LivingEntity && (double) SRPConfigSystems.cothAdapted > this.random.nextDouble()) {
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
        if (distance >= 60.0F) {
            return super.causeFallDamage(distance, damageMultiplier);
        }
        return false;
    }

    protected void spawnGore() {
        int range = 3;
        double i1 = (double) MathHelper.floor(this.getY() + 0.1D);
        double l1 = this.getX();
        double i2 = this.getZ();

        for (int k2 = -1 * range; 1 * range >= k2 && SRPConfig.paraGore; ++k2) {
            for (int l2 = -1 * range; 1 * range >= l2; ++l2) {
                double i3 = l1 + (double) k2;
                double l = i2 + (double) l2;
                BlockPos blockpos = new BlockPos(i3, i1, l);
                Block block = this.level.getBlockState(blockpos).getBlock();
                Block blockDown = this.level.getBlockState(blockpos.below()).getBlock();
                if (block == Blocks.AIR && blockDown != Blocks.AIR && this.level.getBlockState(blockpos.below()).isSolidRender(this.level, blockpos.below()) && blockDown != SRPBlocks.InfestedStain.get() && this.level.random.nextInt(4) == 0) {
                    this.level.setBlockAndUpdate(blockpos, SRPBlocks.Gore.get().defaultBlockState().setValue(BlockGore.VARIANT, BlockGore.EnumType.ADA_FLAT));
                }
            }
        }

        BlockPos pos = this.blockPosition();
        if (this.level.getBlockState(pos.below()).isSolidRender(this.level, pos.below()) && (this.level.getBlockState(pos).getBlock() instanceof BushBlock || this.level.getBlockState(pos).getBlock() == Blocks.AIR)) {
            this.level.setBlockAndUpdate(pos, SRPBlocks.Gore.get().defaultBlockState().setValue(BlockGore.VARIANT, BlockGore.EnumType.ADA_BIG));
            EntityRemain nnn = new EntityRemain(this.level);
            nnn.moveTo((double) pos.getX() + 0.5D, (double) pos.getY(), (double) pos.getZ() + 0.5D, 0.0F, 0.0F);
            ResourceLocation reg = this.getType().getRegistryName();
            if (reg != null) {
                nnn.setParasite(reg.toString());
            }
            nnn.setSkin((byte) this.getSkin());
            nnn.setGoal(20 * SRPConfig.adaptedRemainValue);
            this.level.addFreshEntity(nnn);
        }
        for (int i = 0; 5 > i && SRPConfig.paraGore; ++i) {
            double d0 = (double) ((float) this.getX() + this.level.random.nextFloat());
            double d1 = (double) ((float) this.getY() + this.level.random.nextFloat());
            double d2 = (double) ((float) this.getZ() + this.level.random.nextFloat());
            double d3 = d0 - this.getX();
            double d4 = d1 - this.getY();
            double d5 = d2 - this.getZ();
            double d6 = (double) MathHelper.sqrt(d3 * d3 + d4 * d4 + d5 * d5);
            d3 /= d6;
            d4 /= d6;
            d5 /= d6;
            double d7 = 0.5D / (d6 / 4.0D + 0.1D);
            d7 *= (double) (this.level.random.nextFloat() * this.level.random.nextFloat() + 0.3F);
            d3 *= d7;
            d4 = d4 * d7 * 2.0D;
            d5 *= d7;
            EntityGore bomb = new EntityGore(this.level);
            bomb.setType((byte) 3);
            bomb.copyPosition(this);
            bomb.setMotion(d3, d4, d5, 0.2D, 0.6D);
            this.level.addFreshEntity(bomb);
        }
    }
    @OnlyIn(Dist.CLIENT)
    public void spawnEffectsGore() {
        for (int i = 0; 80 >= i; ++i) {
            if (i % 3 == 0) {
                this.spawnParticles(SRPEnumParticle.GCLOUD, 200, 200, 0);
            }
            if (i % 5 == 0) {
                this.spawnParticles(SRPEnumParticle.GSPLASH, 3, -1, -1);
            }
        }
    }
    @Override
    public boolean scaryOrbEffect(LivingEntity in, int mobs) {
        return super.scaryOrbEffect(in, mobs);
    }
}