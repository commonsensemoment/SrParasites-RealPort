package com.example.scapeandrunparasites.entity.ai.misc;

import com.example.scapeandrunparasites.block.BlockGore;
import com.example.scapeandrunparasites.client.particle.SRPEnumParticle;
import com.example.scapeandrunparasites.entity.EntityRemain;
import com.example.scapeandrunparasites.entity.ai.EntityAIEvade;
import com.example.scapeandrunparasites.entity.ai.EntityAINearestAttackableTargetStatus;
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
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.WaterMobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.potion.EffectInstance;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public abstract class EntityPFeral extends EntityParasiteBase implements EntityCanSpawn {
    public EntityPFeral(EntityType<? extends EntityPFeral> type, World worldIn) {
        super(type, worldIn);
        this.targetSelector.addGoal(4, new EntityAINearestAttackableTargetStatus(this, PlayerEntity.class, 0, true, false, (Predicate<LivingEntity>) null, SRPConfig.feralSneakPen, SRPConfig.feralInviPen));
        if (SRPConfig.mobattacking) {
            this.targetSelector.addGoal(4, new EntityAINearestAttackableTargetStatus(this, MobEntity.class, 0, true, false, new Predicate<LivingEntity>() {
                @Override
                public boolean test(@Nullable LivingEntity entity) {
                    return !(entity instanceof WaterMobEntity) && !(entity instanceof AnimalEntity) && !ParasiteEventEntity.checkEntity(entity, SRPConfig.mobattackingBlackList, SRPConfig.mobattackingBlackListWhite);
                }
            }, SRPConfig.feralSneakPen, SRPConfig.feralInviPen));
        }

        this.goalSelector.addGoal(2, new EntityAIEvade(this, 30, 5, 3));
        this.goalSelector.removeGoal(this.folow);
        this.xpReward = SRPAttributes.XP_FERAL;
        this.damageCap = SRPConfig.feralCap;
        this.canD = SRPConfig.feraldespawn;
        this.MiniDamage = SRPConfig.feralMinDamage;
        this.oneMindDeathValue = SRPConfig.feralOneMindDeathV;
        this.foodSteal = 0.1F;
        this.valueEvDeath = SRPConfig.feralLoosingEPValue;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level.isClientSide && this.random.nextInt(25) == 0) {
            for (int i = 0; 1 >= i; ++i) {
                this.spawnParticlesGoreBox(SRPEnumParticle.GSPLASH, 0, -1, -1, 0.1D, 0.0D);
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
            if (fear == null || 0 > fear.getAmplifier()) {
                player.addEffect(new EffectInstance(SRPPotions.FEAR_E.get(), 300, 0, false, false));
            }
        } catch (Exception var3) {
        }
    }

    @Override
    public boolean doHurtTarget(Entity entityIn) {
        boolean flag = super.doHurtTarget(entityIn);
        if (flag && entityIn instanceof LivingEntity && (double) SRPConfigSystems.cothInfected > this.random.nextDouble()) {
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
    public boolean hurt(DamageSource source, float amount) {
        return super.hurt(source, amount);
    }

    @Override
    public void killed(net.minecraft.world.server.ServerWorld world, LivingEntity entityLivingIn) {
        super.killed(world, entityLivingIn);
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
                if (block == Blocks.AIR && blockDown != Blocks.AIR && this.level.getBlockState(blockpos.below()).isSolidRender(this.level, blockpos.below()) && blockDown != SRPBlocks.InfestedStain.get() && this.level.random.nextInt(6) == 0) {
                    this.level.setBlockAndUpdate(blockpos, SRPBlocks.Gore.get().defaultBlockState().setValue(BlockGore.VARIANT, BlockGore.EnumType.SIM_FLAT));
                }
            }
        }

        BlockPos pos = this.blockPosition();
        if (this.level.getBlockState(pos.below()).isSolidRender(this.level, pos.below()) && (this.level.getBlockState(pos).getBlock() instanceof BushBlock || this.level.getBlockState(pos).getBlock() == Blocks.AIR)) {
            this.level.setBlockAndUpdate(pos, SRPBlocks.Gore.get().defaultBlockState().setValue(BlockGore.VARIANT, BlockGore.EnumType.SIM_BIG));
            EntityRemain nnn = new EntityRemain(this.level);
            nnn.moveTo((double) pos.getX() + 0.5D, (double) pos.getY(), (double) pos.getZ() + 0.5D, 0.0F, 0.0F);
            ResourceLocation reg = this.getType().getRegistryName();
            if (reg != null) {
                nnn.setParasite(reg.toString());
            }
            nnn.setSkin((byte) this.getSkin());
            nnn.setGoal(20 * SRPConfig.feralRemainValue);
            this.level.addFreshEntity(nnn);
        }

        for (int i = 0; 3 > i && SRPConfig.paraGore; ++i) {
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
            bomb.setType((byte) 1);
            bomb.copyPosition(this);
            bomb.setMotion(d3, d4, d5, 0.1D, 0.5D);
            this.level.addFreshEntity(bomb);
        }
    }

    @OnlyIn(Dist.CLIENT)
    public void spawnEffectsGore() {
        for (int i = 0; 100 >= i; ++i) {
            if (i % 5 == 0) {
                this.spawnParticlesGore(SRPEnumParticle.GSPLASH, 0, -1, -1);
            }
        }

        for (int i = 0; 20 >= i; ++i) {
            if (i % 5 == 0) {
                this.spawnParticles(SRPEnumParticle.GCLOUD, 127, 0, 0);
            }
            if (i % 5 == 0) {
                this.spawnParticles(SRPEnumParticle.GSPLASH, 0, -1, -1);
            }
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundNBT compound) {
        super.addAdditionalSaveData(compound);
    }

    @Override
    public void readAdditionalSaveData(CompoundNBT compound) {
        super.readAdditionalSaveData(compound);
    }
}

