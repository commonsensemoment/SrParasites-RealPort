package com.example.scapeandrunparasites.entity.ai.misc;

import com.example.scapeandrunparasites.block.BlockGore;
import com.example.scapeandrunparasites.entity.EntityRemain;
import com.example.scapeandrunparasites.entity.ai.EntityAINearestAttackableTargetStatus;
import com.example.scapeandrunparasites.entity.ai.EntityAISkill;
import com.example.scapeandrunparasites.entity.monster.deterrent.EntityDodT;
import com.example.scapeandrunparasites.entity.monster.deterrent.EntityNak;
import com.example.scapeandrunparasites.entity.projectile.EntityGore;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import java.util.List;
import java.util.Random;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.BushBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.WaterMobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public abstract class EntityPPure extends EntityPMalleable implements EntityCanSummon {
    protected int totalP;
    protected int actualP;
    protected int[] mobID;
    protected int[] mobPT;
    private int ggg;

    public EntityPPure(EntityType<? extends EntityPPure> type, World worldIn) {
        super(type, worldIn);
        this.targetSelector.addGoal(4, new EntityAINearestAttackableTargetStatus(this, PlayerEntity.class, 0, SRPConfig.pureWalls, false, (Predicate<LivingEntity>) null, SRPConfig.pureSneakPen, SRPConfig.pureInviPen));
        if (SRPConfig.canOrbAttack) {
            this.goalSelector.addGoal(2, new EntityAISkill(this, 80, 5, false, 21));
        }

        if (SRPConfig.mobattacking) {
            this.targetSelector.addGoal(4, new EntityAINearestAttackableTargetStatus(this, MobEntity.class, 0, SRPConfig.pureWalls, false, new Predicate<LivingEntity>() {
                @Override
                public boolean test(@Nullable LivingEntity entity) {
                    return !(entity instanceof WaterMobEntity) && !(entity instanceof AnimalEntity) && !ParasiteEventEntity.checkEntity(entity, SRPConfig.mobattackingBlackList, SRPConfig.mobattackingBlackListWhite);
                }
            }, SRPConfig.pureSneakPen, SRPConfig.pureInviPen));
        }

        this.goalSelector.removeGoal(this.folow);
        this.xpReward = SRPAttributes.XP_ADAPTED;
        this.canD = SRPConfig.puredespawn;
        this.damageCap = SRPConfig.pureCap;
        this.canModRender = 1;
        this.fuseTime = 70;
        this.type = 51;
        this.killcount = 10.0D;
        this.fuseOrb = 20;
        this.orbStartTimer = 5;
        this.foodSteal = SRPConfig.pureFoodSteal;
        this.orbItemCool = SRPConfig.pureItemOrbCooldown * 20;
        this.pointCap = SRPConfig.purePointCap;
        this.pointReduction = SRPConfig.purePointRed;
        this.chanceLearn = SRPConfig.pureChanceLe;
        this.chanceLearnFire = SRPConfig.pureChanceLeFire;
        this.DamageTypeCap = SRPConfig.purePointDamCap;
        this.MiniDamage = SRPConfig.pureMinDamage;
        this.regen = SRPConfig.pureRegen * SRPConfig.globalHealthMultiplier;
        this.oneMindDeathValue = SRPConfig.pureOneMindDeathV;
        this.regenEff = 3;
        this.foodRott = SRPConfig.pureFoodChance;
        this.foodRootNumber = SRPConfig.pureFoodAmount;
        this.totalP = SRPConfig.pureSeiZ;
        this.mobID = new int[this.totalP];
        this.mobPT = new int[this.totalP];

        for (int i = 0; this.mobID.length > i; ++i) {
            this.mobID[i] = -777;
        }

        this.valueEvDeath = SRPConfig.pureLoosingEPValue;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        ++this.ggg;
        if (this.ggg > 60) {
            this.ggg = 0;
        }

        if (this.getTarget() != null) {
            this.summonTentacles(this.getTarget());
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
        if (flag && entityIn instanceof LivingEntity && (double) SRPConfigSystems.cothPure > this.random.nextDouble()) {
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
        boolean flag = super.hurt(source, amount);
        if (flag && source.getEntity() instanceof LivingEntity) {
            this.summonTentacles((LivingEntity) source.getEntity());
        }
        return flag;
    }

    @Override
    public boolean causeFallDamage(float distance, float damageMultiplier) {
        if (distance >= 80.0F) {
            return super.causeFallDamage(distance, damageMultiplier);
        }
        return false;
    }

    protected void summonTentacles(LivingEntity in) {
        if (this.ggg == 20) {
            if (!SRPConfigSystems.useEvolution || this.getRSChance(this.phaseCreated) != 0.0D) {
                double dis = this.distanceToSqr(in);
                boolean flag = !this.canSee(in);
                if ((!(dis > 64.0D) || !flag || this.random.nextInt(3) != 0) && this.random.nextInt(10) != 0) {
                    EffectInstance slow = in.getEffect(Effects.MOVEMENT_SLOWDOWN);
                    if (slow != null && slow.getAmplifier() == 2) {
                        return;
                    }

                    this.checkID();
                    if (this.getTotalParasites() > this.getActualParasites() && this.spawnT(in, 3, 1, 16, 1)) {
                    }
                } else {
                    this.checkID();
                    if (this.getTotalParasites() > this.getActualParasites() && this.spawnT(in, 5, 3, 2, 2)) {
                        this.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 150, 120, false, false));
                    }
                }
            }
        }
    }

    protected boolean spawnT(LivingEntity in, int range2, int mini2, int check, int type) {
        Random rand = new Random();
        double x = in.getX();
        double y = in.getY();
        double z = in.getZ();
        double randomx = (double) (rand.nextInt(range2) + mini2);
        double randomz = (double) (rand.nextInt(range2) + mini2);
        if (rand.nextInt(2) == 0) {
            randomx *= -1.0D;
        }
        if (rand.nextInt(2) == 0) {
            randomz *= -1.0D;
        }

        int limit = 0;
        EntityPStationary entityout = new EntityDodT(this.level);
        ((EntityDodT) entityout).setTele(this);
        if (type == 1) {
            entityout = new EntityNak(this.level);
        }

        while (5 > limit) {
            BlockPos pos = new BlockPos(x + randomx, y, z + randomz);
            pos = ParasiteEventEntity.getFloor(this.level, pos, 5);
            if (pos != null && this.level.getBlockState(pos.below()).isSolidRender(this.level, pos.below())) {
                AxisAlignedBB axisalignedbb = (new AxisAlignedBB((double) pos.getX(), (double) pos.getY(), (double) pos.getZ(), (double) (pos.getX() + 1), (double) (pos.getY() + 1), (double) (pos.getZ() + 1))).inflate((double) check);
                List<EntityNak> naklist = this.level.getEntitiesOfClass(EntityNak.class, axisalignedbb);
                if (naklist.size() > 10) {
                    entityout.remove();
                    return false;
                }

                axisalignedbb = (new AxisAlignedBB((double) pos.getX(), (double) pos.getY(), (double) pos.getZ(), (double) (pos.getX() + 1), (double) (pos.getY() + 1), (double) (pos.getZ() + 1))).inflate(2.0D);
                List<LivingEntity> moblist = this.level.getEntitiesOfClass(LivingEntity.class, axisalignedbb);
                if (moblist.isEmpty()) {
                    entityout.moveTo(x + randomx, y, z + randomz, this.yRot, this.xRot);
                    if (this.level.noCollision(entityout, entityout.getBoundingBox())) {
                        if (this.level instanceof IServerWorld) {
                            entityout.finalizeSpawn((IServerWorld) this.level, this.level.getCurrentDifficultyAt(entityout.blockPosition()), SpawnReason.MOB_SUMMONED, (ILivingEntityData) null, (CompoundNBT) null);
                        }
                        entityout.setTarget(in);
                        this.setActualParasites(1);
                        this.addID(entityout.getId(), 1);
                        entityout.setBuried();
                        this.level.addFreshEntity(entityout);
                        this.level.broadcastEntityEvent(entityout, (byte) 50);
                        return true;
                    }
                }
            }
            randomx = (double) (rand.nextInt(range2) + mini2);
            randomz = (double) (rand.nextInt(range2) + mini2);
            if (rand.nextInt(2) == 0) {
                randomx *= -1.0D;
            }
            if (rand.nextInt(2) == 0) {
                randomz *= -1.0D;
            }
            ++limit;
        }
        entityout.remove();
        return false;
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
            default:
                return 0.0D;
        }
    }
    protected void spawnGore() {
        int range = 4;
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
                    this.level.setBlockAndUpdate(blockpos, SRPBlocks.Gore.get().defaultBlockState().setValue(BlockGore.VARIANT, BlockGore.EnumType.PURE_FLAT));
                }
            }
        }
        BlockPos pos = this.blockPosition();
        if (this.level.getBlockState(pos.below()).isSolidRender(this.level, pos.below()) && (this.level.getBlockState(pos).getBlock() instanceof BushBlock || this.level.getBlockState(pos).getBlock() == Blocks.AIR)) {
            this.level.setBlockAndUpdate(pos, SRPBlocks.Gore.get().defaultBlockState().setValue(BlockGore.VARIANT, BlockGore.EnumType.PURE_BIG));
            EntityRemain nnn = new EntityRemain(this.level);
            nnn.moveTo((double) pos.getX() + 0.5D, (double) pos.getY(), (double) pos.getZ() + 0.5D, 0.0F, 0.0F);
            ResourceLocation reg = this.getType().getRegistryName();
            if (reg != null) {
                nnn.setParasite(reg.toString());
            }
            nnn.setSkin((byte) this.getSkin());
            nnn.setGoal(20 * SRPConfig.pureRemainValue);
            this.level.addFreshEntity(nnn);
        }
        for (int i = 0; 7 > i && SRPConfig.paraGore; ++i) {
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
            bomb.setType((byte) 4);
            bomb.copyPosition(this);
            bomb.setMotion(d3, d4, d5, 0.25D, 0.65D);
            this.level.addFreshEntity(bomb);
        }
    }
    @Override
    public int getTotalParasites() {
        return this.totalP;
    }
    @Override
    public int getActualParasites() {
        return this.actualP;
    }
    @Override
    public void setActualParasites(int i) {
        this.actualP += i;
    }
    @Override
    public void addID(int id, int points) {
        for (int i = 0; this.mobID.length > i; ++i) {
            if (this.mobID[i] == -777) {
                this.mobID[i] = id;
                this.mobPT[i] = points;
                return;
            }
        }
    }
    @Override
    public int IDable() {
        int flag = 0;
        for (int i = 0; this.mobID.length > i; ++i) {
            if (this.mobID[i] == -777) {
                ++flag;
            }
        }
        if (flag > this.totalP) {
            flag = this.totalP;
        }
        return flag;
    }
    @Override
    public void checkID() {
        for (int i = 0; this.mobID.length > i; ++i) {
            if (this.mobID[i] > 0) {
                Entity flag = this.level.getEntity(this.mobID[i]);
                if (flag == null) {
                    this.mobID[i] = -777;
                    int negative = this.mobPT[i] * -1;
                    this.setActualParasites(negative);
                }
            }
        }
    }
    @Override
    public int[] getIDList() {
        return this.mobID;
    }
    @Override
    public int[] getPointList() {
        return this.mobPT;
    }
    @OnlyIn(Dist.CLIENT)
    public void spawnEffectsGore() {
    }
    @Override
    public boolean scaryOrbEffect(LivingEntity in, int mobs) {
        boolean flag = super.scaryOrbEffect(in, mobs);
        if (flag && in instanceof PlayerEntity) {
            PlayerEntity playerIn = (PlayerEntity) in;
            if (playerIn.experienceLevel > 0) {
                playerIn.giveExperiencePoints(-SRPConfig.pureExpSteal);
                if (0.0F > playerIn.experienceProgress) {
                    --playerIn.experienceLevel;
                    playerIn.experienceProgress = 1.0F;
                }
            } else {
                playerIn.giveExperiencePoints(-SRPConfig.pureExpSteal);
                if (0.0F > playerIn.experienceProgress) {
                    playerIn.experienceProgress = 0.0F;
                }
            }
        }
        return flag;
    }
}