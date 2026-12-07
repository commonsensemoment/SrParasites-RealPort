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

public abstract class EntityPPrimitive extends EntityPMalleable {
    public EntityPPrimitive(EntityType<? extends EntityPPrimitive> type, World worldIn) {
        super(type, worldIn);
        this.targetSelector.addGoal(4, new EntityAINearestAttackableTargetStatus(this, PlayerEntity.class, 0, SRPConfig.primitiveWalls, false, (Predicate<LivingEntity>) null, SRPConfig.primitiveSneakPen, SRPConfig.primitiveInviPen));
        if (SRPConfig.canOrbAttack) {
            this.goalSelector.addGoal(2, new EntityAISkill(this, 100, 4, false, 21));
        }

        if (SRPConfig.mobattacking) {
            this.targetSelector.addGoal(4, new EntityAINearestAttackableTargetStatus(this, MobEntity.class, 0, SRPConfig.primitiveWalls, false, new Predicate<LivingEntity>() {
                @Override
                public boolean test(@Nullable LivingEntity entity) {
                    return !(entity instanceof WaterMobEntity) && !(entity instanceof AnimalEntity) && !(entity instanceof VillagerEntity) && !ParasiteEventEntity.checkEntity(entity, SRPConfig.mobattackingBlackList, SRPConfig.mobattackingBlackListWhite);
                }
            }, SRPConfig.primitiveSneakPen, SRPConfig.primitiveInviPen));
        }

        this.xpReward = SRPAttributes.XP_PRIMITIVE;
        this.damageCap = SRPConfig.primitiveCap;
        this.canD = SRPConfig.primitivedespawn;
        this.canModRender = 1;
        this.type = 31;
        this.fuseOrb = 8;
        this.orbStartTimer = 30;
        this.foodSteal = SRPConfig.primitiveFoodSteal;
        this.orbItemCool = SRPConfig.primitiveItemOrbCooldown * 20;
        this.pointCap = SRPConfig.primitivePointCap;
        this.pointReduction = SRPConfig.primitivePointRed;
        this.chanceLearn = SRPConfig.primitiveChanceLe;
        this.chanceLearnFire = SRPConfig.primitiveChanceLeFire;
        this.DamageTypeCap = SRPConfig.primitivePointDamCap;
        this.MiniDamage = SRPConfig.primitiveMinDamage;
        this.regen = SRPConfig.primitiveRegen * SRPConfig.globalHealthMultiplier;
        this.oneMindDeathValue = SRPConfig.primitiveOneMindDeathV;
        this.regenEff = 1;
        this.foodRott = SRPConfig.primitiveFoodChance;
        this.foodRootNumber = SRPConfig.primitiveFoodAmount;
        this.valueEvDeath = SRPConfig.primitiveLoosingEPValue;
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
            if (fear == null || 1 > fear.getAmplifier()) {
                player.addEffect(new EffectInstance(SRPPotions.FEAR_E.get(), 300, 1, false, false));
            }
        } catch (Exception var3) {
        }
    }

    @Override
    public boolean doHurtTarget(Entity entityIn) {
        boolean flag = super.doHurtTarget(entityIn);
        if (flag && entityIn instanceof LivingEntity && (double) SRPConfigSystems.cothPrimitive > this.random.nextDouble()) {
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
        if (distance >= 40.0F) {
            return super.causeFallDamage(distance, damageMultiplier);
        }
        return false;
    }

    protected void spawnGore() {
        int range = 2;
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
                if (block == Blocks.AIR && blockDown != Blocks.AIR && this.level.getBlockState(blockpos.below()).isSolidRender(this.level, blockpos.below()) && blockDown != SRPBlocks.InfestedStain.get() && this.level.random.nextInt(3) == 0) {
                    this.level.setBlockAndUpdate(blockpos, SRPBlocks.Gore.get().defaultBlockState().setValue(BlockGore.VARIANT, BlockGore.EnumType.PRI_FLAT));
                }
            }
        }

        BlockPos pos = this.blockPosition();
        if (this.level.getBlockState(pos.below()).isSolidRender(this.level, pos.below()) && (this.level.getBlockState(pos).getBlock() instanceof BushBlock || this.level.getBlockState(pos).getBlock() == Blocks.AIR)) {
            this.level.setBlockAndUpdate(pos, SRPBlocks.Gore.get().defaultBlockState().setValue(BlockGore.VARIANT, BlockGore.EnumType.PRI_BIG));
            EntityRemain nnn = new EntityRemain(this.level);
            nnn.moveTo((double) pos.getX() + 0.5D, (double) pos.getY(), (double) pos.getZ() + 0.5D, 0.0F, 0.0F);
            ResourceLocation reg = this.getType().getRegistryName();
            if (reg != null) {
                nnn.setParasite(reg.toString());
            }
            nnn.setSkin((byte) this.getSkin());
            nnn.setGoal(20 * SRPConfig.primitiveRemainValue);
            this.level.addFreshEntity(nnn);
        }

        for (int i = 0; 4 > i && SRPConfig.paraGore; ++i) {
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
            bomb.setType((byte) 2);
            bomb.copyPosition(this);
            bomb.setMotion(d3, d4, d5, 0.15D, 0.55D);
            this.level.addFreshEntity(bomb);
        }
    }

    @OnlyIn(Dist.CLIENT)
    public void spawnEffectsGore() {
        for (int i = 0; 60 >= i; ++i) {
            if (i % 4 == 0) {
                this.spawnParticles(SRPEnumParticle.GCLOUD, 150, 0, 0);
            }
            if (i % 5 == 0) {
                this.spawnParticles(SRPEnumParticle.GSPLASH, 2, -1, -1);
            }
        }
    }

    @Override
    public boolean scaryOrbEffect(LivingEntity in, int mobs) {
        return super.scaryOrbEffect(in, mobs);
    }
}