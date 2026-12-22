package com.example.scapeandrunparasites.entity.monster.crude;

import com.example.scapeandrunparasites.block.BlockGore;
import com.example.scapeandrunparasites.client.particle.SRPEnumParticle;
import com.example.scapeandrunparasites.entity.EntityRemain;
import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeStatus;
import com.example.scapeandrunparasites.entity.ai.EntityAIFollowBodies;
import com.example.scapeandrunparasites.entity.ai.EntityAINearestAttackableTargetStatus;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCanHaveBodies;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.projectile.EntityGore;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import java.util.List;
import java.util.UUID;
import java.util.function.Predicate;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.BushBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.merchant.villager.VillagerEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.WaterMobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.pathfinding.PathNodeType;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class EntityQuac extends EntityParasiteBase implements EntityCanHaveBodies {
   private UUID following;
   private boolean canF;
   private BlockPos digTarget;
   public float diggingModel;
   public final float heightTwo = 2.4F;
   private int bodiesT;
   private int bodiesTOut;
   private static final DataParameter<Byte> PART;
   private static final DataParameter<Boolean> TAIL;
   private static final DataParameter<Boolean> DIG;

   public EntityQuac(EntityType<? extends EntityQuac> type, World worldIn) {
      super(type, worldIn);
      this.maxUpStep = 1.0F;
      this.canModRender = 1;
      this.goalSelector.removeGoal(this.folow);
      this.setPathfindingMalus(PathNodeType.WATER, -1.0F);
      this.targetSelector.addGoal(4, new EntityAINearestAttackableTargetStatus(this, PlayerEntity.class, 0, SRPConfig.primitiveWalls, false, (Predicate)null, SRPConfig.adaptedSneakPen, SRPConfig.adaptedInviPen));
      if (SRPConfig.mobattacking) {
         this.targetSelector.addGoal(4, new EntityAINearestAttackableTargetStatus(this, MobEntity.class, 0, SRPConfig.primitiveWalls, false, new Predicate<MobEntity>() {
            public boolean apply(@Nullable MobEntity entity) {
               return !(entity instanceof WaterMobEntity) && !(entity instanceof AnimalEntity) && !(entity instanceof VillagerEntity) && !ParasiteEventEntity.checkEntity(entity, SRPConfig.mobattackingBlackList, SRPConfig.mobattackingBlackListWhite);
            }
         }, SRPConfig.primitiveSneakPen, SRPConfig.primitiveInviPen));
      }

      this.xpReward = SRPAttributes.XP_PRIMITIVE;
      this.damageCap = SRPConfig.primitiveCap;
      this.canD = SRPConfig.primitivedespawn;
      this.type = 31;
      this.foodSteal = SRPConfig.primitiveFoodSteal;
      this.MiniDamage = SRPConfig.primitiveMinDamage;
      this.oneMindDeathValue = SRPConfig.primitiveOneMindDeathV;
      this.valueEvDeath = SRPConfig.primitiveLoosingEPValue;
      this.diggingModel = 0.0F;
      this.canF = true;
      this.bodiesT = 0;
   }
   
   public EntityQuac(World worldIn) {
      this(SRPEntities.QUAC.get(), worldIn);
   }

   public int getParasiteIDRegister() {
      return 327;
   }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(PART, (byte)0);
      this.entityData.define(TAIL, false);
      this.entityData.define(DIG, false);
   }

   protected void registerGoals() {
      this.goalSelector.addGoal(1, new EntityAIFollowBodies(this, (double)1.9F, 0.33, 7, (double)10000.0F, 120));
      this.targetSelector.addGoal(2, new HurtByTargetGoal(this, true, new Class[0]));
      this.goalSelector.addGoal(0, new SwimGoal(this));
      this.goalSelector.addGoal(3, new EntityAIAttackMeleeStatus(this, 1.3, false, (double)0.0F));
   }

   public static AttributeModifierMap.MutableAttribute createAttributes() {
      return EntityParasiteBase.createDefaultParasiteAttributes();
   }

   public void aiStep() {
      super.aiStep();
      this.handleDigging();
   }

   public boolean isPersistenceRequired() {
      return super.isPersistenceRequired() && this.following == null;
   }

   public boolean doHurtTarget(@Nonnull Entity entityIn) {
      if (this.getDigging()) {
         return false;
      } else {
         boolean flag = super.doHurtTarget(entityIn);
         if (flag) {
         }

         return flag;
      }
   }

   public boolean hurt(@Nonnull DamageSource source, float amount) {
      this.madeRng = 0;
      if (source == DamageSource.IN_WALL) {
         return false;
      } else if (this.bodiesT - 1 >= this.getBodyNumber()) {
         return false;
      } else {
         boolean flag = super.hurt(source, amount);
         if (flag && this.following != null) {
            Entity follo = this.getFather(this.following);
            if (follo == null) {
               this.following = null;
               return flag;
            }

            if (!follo.isAlive()) {
               this.following = null;
               return flag;
            }

            follo.hurt(source, amount * 0.5F);
         }

         return flag;
      }
   }

   protected void attackEntityFromCap(int go) {
      if (this.getBodyNumber() == 0) {
         super.attackEntityFromCap(go);
      }
   }

   public void push(Entity entityIn) {
      if (!this.getDigging()) {
         super.push(entityIn);
      }
   }

   public float getStandingEyeHeight() {
      return 1.0F;
   }

   protected void playStepSound(BlockPos pos, Block blockIn) {
   }

   protected void spawnGore() {
      int range = 2;
      double i1 = (double)MathHelper.floor(this.getY() + 0.1);
      double l1 = this.getX();
      double i2 = this.getZ();

      for(int k2 = -1 * range; k2 <= 1 * range && SRPConfig.paraGore; ++k2) {
         for(int l2 = -1 * range; l2 <= 1 * range; ++l2) {
            double i3 = l1 + (double)k2;
            double l = i2 + (double)l2;
            BlockPos blockpos = new BlockPos(i3, i1, l);
            Block block = this.level.getBlockState(blockpos).getBlock();
            Block blockDown = this.level.getBlockState(blockpos.below()).getBlock();
            if (block == Blocks.AIR && blockDown != Blocks.AIR && this.level.getBlockState(blockpos.below()).isSolidRender() && blockDown != SRPBlocks.InfestedStain.get() && this.level.random.nextInt(3) == 0) {
               this.level.setBlock(blockpos, SRPBlocks.goreFer.get().defaultBlockState().setValue(BlockGore.VARIANT, BlockGore.EnumType.FLAT));
            }
         }
      }

      if (this.level.getBlockState(this.blockPosition().below()).isSolidRender() && (this.level.getBlockState(this.blockPosition()).getBlock() instanceof BushBlock || this.level.getBlockState(this.blockPosition()).getBlock() == Blocks.AIR)) {
         this.level.setBlock(this.blockPosition(), SRPBlocks.goreFer.get().defaultBlockState().setValue(BlockGore.VARIANT, BlockGore.EnumType.BIG));
         EntityRemain nnn = new EntityRemain(this.level);
         nnn.moveTo((double)this.blockPosition().getX() + (double)0.5F, (double)this.blockPosition().getY(), (double)this.blockPosition().getZ() + (double)0.5F, 0.0F, 0.0F);
         nnn.setParasite(EntityList.getType(this).toString());
         nnn.setSkin((byte)this.getSkin());
         nnn.setGoal(20 * SRPConfig.primitiveRemainValue);
         this.level.addFreshEntity(nnn);
      }

      for(int i = 0; i < 4 && SRPConfig.paraGore; ++i) {
         double d0 = (double)((float)this.getX() + this.level.random.nextFloat());
         double d1 = (double)((float)this.getY() + this.level.random.nextFloat());
         double d2 = (double)((float)this.getZ() + this.level.random.nextFloat());
         double d3 = d0 - this.getX();
         double d4 = d1 - this.getY();
         double d5 = d2 - this.getZ();
         double d6 = (double)MathHelper.sqrt(d3 * d3 + d4 * d4 + d5 * d5);
         d3 /= d6;
         d4 /= d6;
         d5 /= d6;
         double d7 = (double)0.5F / (d6 / (double)4.0F + 0.1);
         d7 *= (double)(this.level.random.nextFloat() * this.level.random.nextFloat() + 0.3F);
         d3 *= d7;
         d4 = d4 * d7 * (double)2.0F;
         d5 *= d7;
         EntityGore bomb = new EntityGore(this.level);
         bomb.setType((byte)2);
         bomb.copyPosition(this);
         bomb.setMotion(d3, d4, d5, 0.15, 0.55);
         this.level.addFreshEntity(bomb);
      }

   }

   public ILivingEntityData finalizeSpawn(DifficultyInstance difficulty, ILivingEntityData livingdata) {
      ILivingEntityData floo = super.finalizeSpawn(difficulty, livingdata);
      return floo;
   }

   @OnlyIn(Dist.CLIENT)
   public void spawnEffectsGore() {
      for(int i = 0; i <= 60; ++i) {
         if (i % 4 == 0) {
            this.spawnParticles(SRPEnumParticle.GCLOUD, 150, 0, 0);
         }

         if (i % 5 == 0) {
            this.spawnParticles(SRPEnumParticle.GSPLASH, 2, -1, -1);
         }
      }

   }

   public void addAdditionalSaveData(CompoundNBT compound) {
      super.addAdditionalSaveData(compound);
      if (this.following != null) {
         compound.putUUID("wormhead", this.following);
      }

      compound.putBoolean("wormcanf", this.canF);
      compound.putByte("wormpart", this.getBodyNumber());
      compound.putBoolean("wormtail", this.getBodyTail());
   }

   public void readAdditionalSaveData(CompoundNBT compound) {
      super.readAdditionalSaveData(compound);
      if (compound.hasUUID("wormhead")) {
         this.following = compound.getUUID("wormhead");
      }

      if (compound.contains("wormcanf", 99)) {
         this.canF = compound.getBoolean("wormcanf");
      }

      if (compound.contains("wormpart", 99)) {
         this.setBodyNumber(compound.getByte("wormpart"));
      }

      if (compound.contains("wormtail", 99)) {
         this.setBodyTail(compound.getBoolean("wormtail"));
      }

   }

   public void skillBreakBlocks() {
      if (this.getBodyNumber() == 0) {
         super.skillBreakBlocks();
      }

   }

   public void killed(LivingEntity entityLivingIn) {
      if (this.getBodyNumber() == 0) {
         super.killed(entityLivingIn);
      } else {
         EntityParasiteBase head = this.getHead();
         if (head != null) {
            head.setKillC((double)1.0F);
         }

      }
   }

   public void setTarget(LivingEntity entitylivingbaseIn) {
      if (this.getBodyNumber() == 0) {
         super.setTarget(entitylivingbaseIn);
      }

   }

   public void setTargetPos(BlockPos in) {
      this.digTarget = in;
   }

   public BlockPos getTargetPos() {
      return this.digTarget;
   }

   public boolean getDigging() {
      return (Boolean)this.entityData.get(DIG);
   }

   public void setDigging(boolean in) {
      if (in) {
         this.playSound(SRPSounds.QUAC_DIG.get(), 2.0F, this.getVoicePitch());
      }

      this.entityData.set(DIG, in);
   }

   public float getDigModel() {
      return this.diggingModel;
   }

   public int getBodiesT() {
      return this.bodiesT;
   }

   public void setBodiesT(int in) {
      this.bodiesT = in;
   }

   public byte getBodyNumber() {
      return (Byte)this.entityData.get(PART);
   }

   public void setBodyNumber(int texture) {
      this.entityData.set(PART, (byte)texture);
   }

   public boolean getBodyTail() {
      return (Boolean)this.entityData.get(TAIL);
   }

   public void setBodyTail(boolean in) {
      this.entityData.set(TAIL, in);
   }

   public void setFollowing(EntityCanHaveBodies in) {
      if (in != null) {
         this.following = in.getEntity().getUUID();
      }
   }

   public UUID getFollowing() {
      return this.following;
   }

   public int getBodyLength() {
      return 4;
   }

   public EntityCanHaveBodies getAnotherBody(World in) {
      return new EntityQuac(in);
   }

   public void copyCopy(EntityCanHaveBodies in) {
      this.copyPosition(in.getEntity());
   }

   public Entity getEntity() {
      return this;
   }

   public void onSpawn(DifficultyInstance difficulty, ILivingEntityData livingdata) {
      this.finalizeSpawn(difficulty, livingdata);
   }

   public void setCanF(boolean in) {
      this.canF = in;
   }

   public boolean getCanF() {
      return this.canF;
   }

   public void bodyPartEffect() {
   }

   private void spawnGroundParticles() {
      BlockState state = this.level.getBlockState(this.blockPosition().below());
      if (state.getBlock() != Blocks.AIR) {
         int id = Block.getId(state);

         for(int i = 0; i < 15; ++i) {
            this.level.addParticle(ParticleTypes.BLOCK_CRACK, this.getX() + (double)(this.random.nextFloat() * this.orbHeight * 3.0F) - (double)this.orbHeight, this.getY(), this.getZ() + (double)(this.random.nextFloat() * this.orbHeight * 3.0F) - (double)this.orbHeight, this.random.nextGaussian() * 0.02, this.random.nextGaussian() * 0.02, this.random.nextGaussian() * 0.02, new int[]{id});
         }
      }

   }

   public double getKillPoints() {
      return this.killcount;
   }

   public EntityParasiteBase getEvolution(World in) {
      return null;
   }

   public EntityParasiteBase getHead() {
      if (this.following != null) {
         EntityCanHaveBodies follo = (EntityCanHaveBodies)this.getFather(this.following);
         if (follo == null) {
            return null;
         } else {
            return !follo.getEntity().isAlive() ? null : follo.getHead();
         }
      } else {
         return this;
      }
   }

   public Entity getFather(UUID uuid) {
      List<Entity> serverList = this.level.field_72996_f;

      for(int x = 0; x < serverList.size(); ++x) {
         if (uuid.equals(((Entity)serverList.get(x)).getUUID())) {
            return (Entity)serverList.get(x);
         }
      }

      return null;
   }

   public void handleDigging() {
      if (this.getDigging()) {
         this.bodiesTOut = 0;
         if (this.getBodyNumber() == 0) {
            this.spawnGroundParticles();
            if (this.height > 0.25F) {
               this.refreshDimensions(this.orbHeight, this.height - 0.15F);
            }

            if (this.diggingModel < 2.4F) {
               this.diggingModel += 0.08F;
            }
         } else {
            if (this.srpTicks == 10) {
               ++this.bodiesT;
            }

            if (this.bodiesT >= this.getBodyNumber()) {
               this.spawnGroundParticles();
               if (this.height > 0.25F) {
                  this.refreshDimensions(this.orbHeight, this.height - 0.15F);
               }

               if (this.diggingModel < 2.4F) {
                  this.diggingModel += 0.08F;
               }
            }
         }
      } else {
         this.bodiesT = 0;
         if (this.getBodyNumber() == 0) {
            if (this.height < 1.2F) {
               this.refreshDimensions(this.orbHeight, this.height + 0.13F);
               this.spawnGroundParticles();
            }

            if (this.diggingModel >= 0.0F) {
               this.diggingModel -= 0.08F;
            }
         } else if (this.getX() != this.xo && this.getZ() != this.zo) {
            if (this.height < 1.2F) {
               this.refreshDimensions(this.orbHeight, this.height + 0.13F);
               this.spawnGroundParticles();
            }

            if (this.diggingModel >= 0.0F) {
               this.diggingModel -= 0.08F;
            }
         }
      }

   }

   static {
      PART = EntityDataManager.defineId(EntityQuac.class, DataSerializers.BYTE);
      TAIL = EntityDataManager.defineId(EntityQuac.class, DataSerializers.BOOLEAN);
      DIG = EntityDataManager.defineId(EntityQuac.class, DataSerializers.BOOLEAN);
   }
}
