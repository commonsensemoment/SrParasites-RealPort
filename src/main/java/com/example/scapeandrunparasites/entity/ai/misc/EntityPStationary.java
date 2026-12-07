package com.example.scapeandrunparasites.entity.ai.misc;

import com.example.scapeandrunparasites.entity.ai.EntityAINearestAttackableTargetStatus;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.world.SRPSaveData;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.merchant.villager.VillagerEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.WaterMobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.particles.BlockParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.event.ForgeEventFactory;

public abstract class EntityPStationary extends EntityPMalleable {
    protected double buried;
    protected double buriedT;
    protected boolean up = false;
    protected boolean onlyPeek;
    protected int peeking;
    protected boolean relocate;
    protected int delayBuried;

    public EntityPStationary(EntityType<? extends EntityPStationary> type, World worldIn) {
        super(type, worldIn);
        this.goalSelector.removeGoal(this.jumpT);
        if (SRPConfig.mobattacking) {
            this.targetSelector.addGoal(4, new EntityAINearestAttackableTargetStatus(this, PlayerEntity.class, 0, true, true, (Predicate<LivingEntity>) null, 1.0D, 1.0F));
            this.targetSelector.addGoal(4, new EntityAINearestAttackableTargetStatus(this, MobEntity.class, 0, true, true, new Predicate<LivingEntity>() {
                @Override
                public boolean test(@Nullable LivingEntity entity) {
                    return !(entity instanceof WaterMobEntity) && !(entity instanceof AnimalEntity) && !(entity instanceof VillagerEntity) && !ParasiteEventEntity.checkEntity(entity, SRPConfig.mobattackingBlackList, SRPConfig.mobattackingBlackListWhite);
                }
            }, 1.0D, 1.0F));
        } else {
            this.targetSelector.addGoal(4, new EntityAINearestAttackableTargetStatus(this, PlayerEntity.class, 0, true, true, (Predicate<LivingEntity>) null, 1.0D, 1.0F));
        }

        this.onlyPeek = false;
        this.relocate = false;
        this.valueEvDeath = SRPConfig.turretLoosingEPValue;
        this.delayBuried = 0;
    }

    @Override
    public void aiStep() {
        if (!this.isNoAi()) {
            if (!this.level.isClientSide) {
                this.setPos(this.xo, this.getY(), this.zo);
                if (!this.onGround) {
                    this.setDeltaMovement(this.getDeltaMovement().add(0.0D, -0.5D, 0.0D));
                }

                if (SRPConfigSystems.useEvolution && this.srpTicks == 20 && SRPConfigSystems.damageStationaryRS && this.getRSChance(SRPSaveData.get(this.level).getEvolutionPhase(SRPSaveData.getDimId(this.level))) == 0.0D) {
                    this.hurt(DamageSource.OUT_OF_WORLD, 1.0F);
                }
            }

            this.buried();
            this.liquidLeap = -100;
            super.aiStep();
            if (this.onlyPeek && this.tickCount > 100) {
                if (this.getTarget() != null) {
                    if (!this.getTarget().isAlive()) {
                        this.setTarget((LivingEntity) null);
                    } else {
                        this.peeking = 0;
                    }
                } else {
                    ++this.peeking;
                    if (this.peeking > 100) {
                        this.level.broadcastEntityEvent(this, (byte) 51);
                        this.up = true;
                    }
                }
            }

            this.retreat(true);
        }
    }

    public void setPeek(boolean in) {
        this.onlyPeek = in;
    }

    @Override
    public void setTarget(@Nullable LivingEntity entitylivingbaseIn) {
        if (!(this.buried > 0.0D) && 50 >= this.peeking) {
            super.setTarget(entitylivingbaseIn);
        }
    }

    public boolean buried() {
        if (!(this.buried > 0.0D)) {
            if (this.getParasiteStatus() == 3) {
                this.setParasiteStatus(0);
            } else if (!this.up) {
                this.buried = -0.1D;
            }
            return false;
        } else {
            BlockState state = this.level.getBlockState(this.blockPosition().below());
            if (state.getBlock() != Blocks.AIR) {
                for (int i = 0; 10 > i; ++i) {
                    this.level.addParticle(
                            new BlockParticleData(ParticleTypes.BLOCK, state),
                            this.getX() + (double) (this.random.nextFloat() * this.getBbWidth() * 2.0F) - (double) this.getBbWidth(),
                            this.getY(),
                            this.getZ() + (double) (this.random.nextFloat() * this.getBbWidth() * 2.0F) - (double) this.getBbWidth(),
                            this.random.nextGaussian() * 0.02D,
                            this.random.nextGaussian() * 0.02D,
                            this.random.nextGaussian() * 0.02D
                    );
                }
            }

            --this.delayBuried;
            if (this.delayBuried > 0) {
                return true;
            } else {
                if (!this.up) {
                    this.buried -= this.getBuriedSpeed();
                }
                return true;
            }
        }
    }

    public void setBuried() {
        this.setParasiteStatus(3);
        this.buried = this.buriedT;
    }

    protected void retreat(boolean dead) {
        if (this.up) {
            this.buried += this.getBuriedSpeed();
            this.setParasiteStatus(3);
            if (this.buried > this.buriedT && !this.level.isClientSide) {
                if (dead) {
                    this.remove();
                } else if (this.getTarget() != null && ParasiteEventEntity.teleportDigging(this, 10.0F, this.getTarget().blockPosition(), 5, 2)) {
                    this.level.broadcastEntityEvent(this, (byte) 52);
                    this.up = false;
                }
            }
        }
    }

    public double getBuriedSpeed() {
        return 0.08D;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean flag = super.hurt(source, amount);
        if (flag && source == DamageSource.IN_WALL && this.getBlockH() != 0.0F) {
            this.skillBreakBlocks();
        }
        return flag;
    }

    @OnlyIn(Dist.CLIENT)
    public double getFloorTimer() {
        return this.isNoAi() ? -0.1D : this.buried;
    }

    public double getRSChance(byte in) {
        switch (in) {
            case 1:
                return SRPConfigSystems.reinforcementSystemChanceOne;
            case 2:
                return SRPConfigSystems.reinforcementSystemChanceTwo;
            case 3:
                return SRPConfigSystems.reinforcementSystemChanceThree;
            case 4:
                return SRPConfigSystems.reinforcementSystemChanceFour;
            case 5:
                return SRPConfigSystems.reinforcementSystemChanceFive;
            case 6:
                return SRPConfigSystems.reinforcementSystemChanceSix;
            case 7:
                return SRPConfigSystems.reinforcementSystemChanceSeven;
            case 8:
                return SRPConfigSystems.reinforcementSystemChanceEight;
            case 9:
                return SRPConfigSystems.reinforcementSystemChanceNine;
            case 10:
                return SRPConfigSystems.reinforcementSystemChanceTen;
            default:
                return 0.0D;
        }
    }

    @Override
    public void push(Entity entityIn) {
    }

    @Override
    protected void doPush(Entity entityIn) {
    }

    @Override
    public void knockback(float strength, double xRatio, double zRatio) {
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    public void addAdditionalSaveData(CompoundNBT compound) {
        super.addAdditionalSaveData(compound);
        compound.putBoolean("parasitedepeek", this.onlyPeek);
        compound.putBoolean("parasiteuppp", this.up);
    }

    @Override
    public void readAdditionalSaveData(CompoundNBT compound) {
        super.readAdditionalSaveData(compound);
        if (compound.contains("parasitedepeek", 99)) {
            this.setPeek(compound.getBoolean("parasitedepeek"));
        }
        if (compound.contains("parasiteuppp", 99)) {
            this.up = compound.getBoolean("parasiteuppp");
        }
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void handleEntityEvent(byte id) {
        if (id == 50) {
            this.buried = this.buriedT;
        } else if (id == 51) {
            this.up = true;
        } else if (id == 52) {
            this.onlyPeek = true;
        } else {
            super.handleEntityEvent(id);
        }
    }

    public void skillBreakBlocks() {
        if (this.getBlockH() != 0.0F) {
            int blocksbroke = 0;
            int i1 = MathHelper.floor(this.getY() + 0.1D);
            double l1 = this.getX();
            double i2 = this.getZ();
            boolean flag = false;
            int Brangeatm = this.BGrange;
            int offsetT = -1;
            for (int k2 = -1 * this.BGrange; 1 * this.BGrange >= k2; ++k2) {
                for (int l2 = -1 * this.BGrange; 1 * this.BGrange >= l2; ++l2) {
                    for (int j = 1 + offsetT; this.BGheight + offsetT >= j; ++j) {
                        double i3 = l1 + (double) k2;
                        double k = (double) (i1 + j);
                        double l = i2 + (double) l2;
                        BlockPos blockpos = new BlockPos(i3, k, l);
                        BlockState iblockstate = this.level.getBlockState(blockpos);
                        Block block = iblockstate.getBlock();
                        float bHard = iblockstate.getDestroySpeed(this.level, blockpos);
                        if (this.getBlockH() >= bHard && bHard > 0.0F && block != SRPBlocks.BiomeHeart.get() && block != SRPBlocks.ColonyHeart.get() && block != SRPBlocks.ColonyOutpost.get() && block != SRPBlocks.ParasiteRubbleDense.get() && block != SRPBlocks.ParasiteCanisterActive.get() && block != SRPBlocks.dodN.get()) {
                            String name = block.getRegistryName().toString();
                            if (!this.blockException(name) && block != Blocks.AIR && block.canEntityDestroy(iblockstate, this.level, blockpos, this) && ForgeEventFactory.onEntityDestroyBlock(this, blockpos, iblockstate)) {
                                if (!SRPConfig.cystActive) {
                                    this.destroyBlockPos(blockpos, SRPConfig.doTileDrops);
                                } else {
                                    flag = this.destroyBlockPos(blockpos, false) || flag;
                                    if (SRPConfig.doTileDrops) {
                                        this.addToBlockInv(name + ";0");
                                    }
                                }
                                ++blocksbroke;
                            }
                        }
                    }
                }
            }
            this.BGrange = Brangeatm;
            this.SkillBGflag = true;
        }
    }
    @Override
    public boolean isPickable() {
        return true;
    }
}