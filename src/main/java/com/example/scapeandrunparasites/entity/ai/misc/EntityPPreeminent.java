package com.example.scapeandrunparasites.entity.ai.misc;

import com.example.scapeandrunparasites.block.BlockGore;
import com.example.scapeandrunparasites.entity.EntityRemain;
import com.example.scapeandrunparasites.entity.ai.EntityAINearestAttackableTargetStatus;
import com.example.scapeandrunparasites.entity.monster.pure.preeminent.EntityFlam;
import com.example.scapeandrunparasites.entity.projectile.EntityGore;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import java.util.function.Predicate;
import javax.annotation.Nonnull;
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
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public abstract class EntityPPreeminent extends EntityPMalleable implements EntityCanSummon, EntityCanColony {
    protected int totalP;
    protected int actualP;
    protected int[] mobID;
    protected int[] mobPT;
    private int ggg;
    protected boolean canTeleportToo;

   public EntityPPreeminent(EntityType<? extends EntityPPreeminent> type, World worldIn) {
      super(type, worldIn);
      this.targetSelector.addGoal(4, new EntityAINearestAttackableTargetStatus(this, PlayerEntity.class, 0, SRPConfig.preeminentWalls, false, (Predicate)null, SRPConfig.preeminentSneakPen, SRPConfig.preeminentInviPen));
      if (SRPConfig.mobattacking) {
         this.targetSelector.addGoal(4, new EntityAINearestAttackableTargetStatus(this, MobEntity.class, 0, SRPConfig.preeminentWalls, false, new Predicate<MobEntity>() {
            public boolean apply(@Nullable MobEntity entity) {
               return !(entity instanceof WaterMobEntity) && !(entity instanceof AnimalEntity) && !(entity instanceof VillagerEntity) && !ParasiteEventEntity.checkEntity(entity, SRPConfig.mobattackingBlackList, SRPConfig.mobattackingBlackListWhite);
            }
         }, SRPConfig.preeminentSneakPen, SRPConfig.preeminentInviPen));
      }

      this.goalSelector.removeGoal(this.folow);
      this.borderOrb = -1;
      this.canModRender = 0;
      this.xpReward = SRPAttributes.XP_PREE;
      this.canD = SRPConfig.preeminentdespawn;
      this.damageCap = SRPConfig.preeminentCap;
      this.fuseTime = 70;
      this.type = 61;
      this.killcount = (double)10.0F;
      this.fuseOrb = 13;
      this.orbStartTimer = 15;
      this.foodSteal = SRPConfig.preeminentFoodSteal;
      this.orbItemCool = SRPConfig.preeminentItemOrbCooldown * 20;
      this.pointCap = SRPConfig.preeminentPointCap;
      this.pointReduction = SRPConfig.preeminentPointRed;
      this.chanceLearn = SRPConfig.preeminentChanceLe;
      this.chanceLearnFire = SRPConfig.preeminentChanceLeFire;
      this.DamageTypeCap = SRPConfig.preeminentPointDamCap;
      this.MiniDamage = SRPConfig.preeminentMinDamage;
      this.regen = SRPConfig.preeminentRegen * SRPConfig.globalHealthMultiplier;
      this.oneMindDeathValue = SRPConfig.preeminentOneMindDeathV;
      this.regenEff = 25;
      this.foodRott = SRPConfig.preeminentFoodChance;
      this.foodRootNumber = SRPConfig.preeminentFoodAmount;
      this.cothSpread = SRPConfigSystems.cothPure;
      this.totalP = SRPConfig.preeminentFlamTotal;
      this.mobID = new int[this.totalP];
      this.mobPT = new int[this.totalP];

      for(int i = 0; i < this.mobID.length; ++i) {
         this.mobID[i] = -777;
      }

      this.valueEvDeath = SRPConfig.preeminentLoosingEPValue;
      this.setScentHPMultiplier(0.25F);
   }

   public boolean onlySpawnInside() {
      return false;
   }

    @Override
    public void aiStep() {
        super.aiStep();
        ++this.ggg;
        if (this.ggg > 80) {
            this.ggg = 0;
        }

        if (this.getTarget() != null) {
            this.summonFlam(this.getTarget());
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
   public boolean hurt(@Nonnull DamageSource source, float amount) {
        return super.hurt(source, amount);
    }

    @Override
    public boolean causeFallDamage(float distance, float damageMultiplier) {
        if (distance >= 150.0F) {
            return super.causeFallDamage(distance, damageMultiplier);
        }
        return false;
    }

    protected boolean summonFlam(LivingEntity in) {
        if (!this.level.isClientSide && SRPConfigMobs.flamEnabled) {
            if (this.ggg != 40) {
                return false;
            } else {
                this.checkID();
                if (this.getActualParasites() >= this.getTotalParasites()) {
                    return false;
                } else {
                    this.setNoActionTime(0);
                    EntityFlam wa = new EntityFlam(this.level);
                    float f19 = MathHelper.sin(this.yRot * ((float) Math.PI / 180.0F) - this.yBodyRot * 0.01F);
                    float f14 = 0.17453292F;
                    float f16 = MathHelper.cos(f14);
                    float f4 = MathHelper.cos(this.yRot * ((float) Math.PI / 180.0F) - this.yBodyRot * 0.01F);
                    wa.setPos(this.getX() - (double) (f19 * 4.0F * f16), this.getY() + (double) this.getEyeHeight(), this.getZ() + (double) (f4 * 4.0F * f16));
                    this.setActualParasites(1);
                    this.addID(wa.getId(), 1);
                    wa.setDamageATT(this);
                    this.level.addFreshEntity(wa);
                    wa.particleStatus((byte) 8);
                    wa.particleStatus((byte) 8);
                    wa.particleStatus((byte) 8);
                    wa.particleStatus((byte) 8);
                    wa.setTarget(this.getTarget());
                    byte typeF = (byte) (this.random.nextInt(3) + 1);
                    if (typeF == 3) {
                        if (!(100.0D > this.getTarget().distanceToSqr(this)) && this.getTarget().isOnGround() && !this.canTeleportToo) {
                            this.canTeleportToo = true;
                        } else {
                            typeF = (byte) (this.random.nextInt(2) + 1);
                        }
                    }

                    wa.setFatherTo(this, typeF);
                    if (this.hasEffect(Effects.INVISIBILITY)) {
                        wa.addEffect(new EffectInstance(Effects.INVISIBILITY, 60, 0, false, false));
                    }

                    this.ggg -= 100;
                    return true;
                }
            }
        } else {
            return false;
        }
    }

    public void setTeleFlam(boolean in) {
        this.canTeleportToo = in;
    }

    public boolean getTeleFlam() {
        return this.canTeleportToo;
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
               this.level.setBlock(blockpos, SRPBlocks.gorePur.get().defaultBlockState().setValue(BlockGore.VARIANT, BlockGore.EnumType.FLAT));
                }
            }
        }
        BlockPos pos = this.blockPosition();
        if (this.level.getBlockState(pos.below()).isSolidRender(this.level, pos.below()) && (this.level.getBlockState(pos).getBlock() instanceof BushBlock || this.level.getBlockState(pos).getBlock() == Blocks.AIR)) {
         this.level.setBlock(this.blockPosition(), SRPBlocks.gorePur.get().defaultBlockState().setValue(BlockGore.VARIANT, BlockGore.EnumType.BIG));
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
                playerIn.giveExperiencePoints(-SRPConfig.preeminentExpSteal);
                if (0.0F > playerIn.experienceProgress) {
                    --playerIn.experienceLevel;
                    playerIn.experienceProgress = 1.0F;
                }
            } else {
                playerIn.giveExperiencePoints(-SRPConfig.preeminentExpSteal);
                if (0.0F > playerIn.experienceProgress) {
                    playerIn.experienceProgress = 0.0F;
                }
            }
        }
        return flag;
    }
}