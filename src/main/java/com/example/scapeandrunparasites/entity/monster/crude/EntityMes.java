package com.example.scapeandrunparasites.entity.monster.crude;

import com.example.scapeandrunparasites.block.BlockGore;
import com.example.scapeandrunparasites.client.particle.SRPEnumParticle;
import com.example.scapeandrunparasites.entity.EntityRemain;
import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeStatus;
import com.example.scapeandrunparasites.entity.ai.EntityAIGetFollowers;
import com.example.scapeandrunparasites.entity.ai.EntityAINearestAttackableTargetStatus;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPMalleable;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.monster.infected.EntityInfPlayer;
import com.example.scapeandrunparasites.entity.projectile.EntityGore;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.ParasiteEventWorld;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.SRPReference;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.BushBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.Pose;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.ModifiableAttributeInstance;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.merchant.villager.VillagerEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.WaterMobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.potion.EffectInstance;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class EntityMes extends EntityPMalleable {
    public EntityMes(EntityType<? extends EntityMes> type, World worldIn) {
        super(type, worldIn);
        this.borderOrb = -1;
        this.canModRender = 1;
        this.targetSelector.addGoal(4, new EntityAINearestAttackableTargetStatus(this, PlayerEntity.class, 0, SRPConfig.primitiveWalls, false, (Predicate<LivingEntity>) null, SRPConfig.adaptedSneakPen, SRPConfig.adaptedInviPen));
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
        this.type = 31;
        this.foodSteal = SRPConfig.primitiveFoodSteal;
        this.pointCap = SRPConfig.primitivePointCap;
        this.pointReduction = SRPConfig.primitivePointRed;
        this.chanceLearn = SRPConfig.primitiveChanceLe;
        this.chanceLearnFire = SRPConfig.primitiveChanceLeFire;
        this.DamageTypeCap = SRPConfig.primitivePointDamCap;
        this.MiniDamage = SRPConfig.primitiveMinDamage;
        this.regen = SRPConfig.primitiveRegen * SRPConfig.globalHealthMultiplier;
        this.oneMindDeathValue = SRPConfig.primitiveOneMindDeathV;
        this.regenEff = 1;
        this.valueEvDeath = SRPConfig.primitiveLoosingEPValue;
    }

    public EntityMes(World worldIn) {
        this(SRPEntities.MES.get(), worldIn);
    }

    @Override
    public int getParasiteIDRegister() {
        return 80;
    }

    @Override
    protected void registerGoals() {
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.goalSelector.addGoal(0, new SwimGoal(this));
        this.goalSelector.addGoal(3, new EntityAIAttackMeleeStatus(this, 1.0D, false, 0.0D));
        this.goalSelector.addGoal(8, new LookRandomlyGoal(this));
        this.goalSelector.addGoal(6, new EntityAIGetFollowers(this, 1, 16));
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return EntityParasiteBase.createDefaultParasiteAttributes()
                .add(Attributes.MAX_HEALTH, SRPAttributes.THRALL_HEALTH)
                .add(Attributes.ARMOR, SRPAttributes.THRALL_ARMOR)
                .add(Attributes.MOVEMENT_SPEED, 0.4D)
                .add(Attributes.KNOCKBACK_RESISTANCE, SRPAttributes.THRALL_KD_RESISTANCE)
                .add(Attributes.ATTACK_DAMAGE, SRPAttributes.THRALL_ATTACK_DAMAGE)
                .add(Attributes.FOLLOW_RANGE, SRPConfig.primitiveFollow);
    }

    @Override
    public boolean doHurtTarget(Entity entityIn) {
        boolean flag = super.doHurtTarget(entityIn);
        if (flag) {
            if (entityIn instanceof PlayerEntity && entityIn.getName().getString().equals(this.getName().getString())) {
                ModifiableAttributeInstance dmgAttr = this.getAttribute(Attributes.ATTACK_DAMAGE);
                float dmg = dmgAttr != null ? (float) (dmgAttr.getValue() * 0.5D) : 1.0F;
                entityIn.hurt(DamageSource.mobAttack(this), dmg);
            }

            if (entityIn instanceof LivingEntity && (double) SRPConfigSystems.cothPrimitive > this.random.nextDouble()) {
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
        }
        return flag;
    }

    @Override
    protected float getStandingEyeHeight(Pose poseIn, EntitySize sizeIn) {
        return 1.73F;
    }

    @Override
    public void die(DamageSource cause) {
        if (!this.level.isClientSide) {
            if (SRPConfigWorld.coloniesActivated) {
                if (ParasiteEventWorld.numberofColonies(this.level) >= 1) {
                    ParasiteEventEntity.checkColony(this.level, cause, this);
                    ParasiteEventEntity.spawnNext(this, new EntityInfPlayer(this.level), true, false);
                } else {
                    super.die(cause);
                }
            } else {
                super.die(cause);
            }
        }
    }

    protected SoundEvent getStepSound() {
        return SoundEvents.ZOMBIE_VILLAGER_STEP;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState blockIn) {
        this.playSound(this.getStepSound(), 0.15F, 1.0F);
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
    protected boolean applyColdBiome() {
        Biome c = this.level.getBiome(this.blockPosition());
        boolean flag = this.canChangeVariant;
        if (!(0.15F > c.getTemperature(this.blockPosition())) && c.getPrecipitation() != Biome.RainType.SNOW && !flag) {
            return false;
        } else {
            ModifiableAttributeInstance dmgAttr = this.getAttribute(Attributes.ATTACK_DAMAGE);
            ModifiableAttributeInstance speedAttr = this.getAttribute(Attributes.MOVEMENT_SPEED);
            ModifiableAttributeInstance followAttr = this.getAttribute(Attributes.FOLLOW_RANGE);
            switch (this.random.nextInt(5)) {
                case 0:
                    this.setSkin(121);
                    break;
                case 1:
                    this.setSkin(122);
                    break;
                case 2:
                    this.setSkin(123);
                    break;
                case 3:
                    this.setSkin(124);
                    break;
                case 4:
                    if (dmgAttr != null) dmgAttr.setBaseValue(dmgAttr.getBaseValue() * 1.5D);
                    this.setSkin(125);
                    break;
            }
            if (speedAttr != null) speedAttr.setBaseValue(speedAttr.getBaseValue() * 0.6D);
            if (dmgAttr != null) dmgAttr.setBaseValue(dmgAttr.getBaseValue() * 1.4D);
            if (followAttr != null) followAttr.setBaseValue(followAttr.getBaseValue() * 1.3D);
            return true;
        }
    }
    @Nullable
    @Override
    public ILivingEntityData finalizeSpawn(IServerWorld worldIn, DifficultyInstance difficulty, SpawnReason reason, @Nullable ILivingEntityData livingdata, @Nullable CompoundNBT dataTag) {
        ILivingEntityData floo = super.finalizeSpawn(worldIn, difficulty, reason, livingdata, dataTag);
        SRPReference.setSimPlayerNameSub1(this);
        if (SRPConfig.variantChance > this.random.nextDouble() || this.phaseCreated >= SRPConfigSystems.evolutionParasiteAlwaysVariant) {
            this.setSkin(1);
            ModifiableAttributeInstance hpAttr = this.getAttribute(Attributes.MAX_HEALTH);
            ModifiableAttributeInstance dmgAttr = this.getAttribute(Attributes.ATTACK_DAMAGE);
            if (hpAttr != null) {
                hpAttr.setBaseValue(SRPAttributes.THRALL_HEALTH * 0.5D);
                this.setHealth((float) hpAttr.getBaseValue());
            }
            if (dmgAttr != null) {
                dmgAttr.setBaseValue(SRPAttributes.THRALL_ATTACK_DAMAGE * 1.5D);
            }
        }
        return floo;
    }
}