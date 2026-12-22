package com.example.scapeandrunparasites.entity.monster;

import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.world.SRPSaveData;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.FlowingFluidBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.ModifiableAttributeInstance;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.particles.BlockParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.EffectInstance;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

public class EntityWave extends EntityParasiteBase {
   private int raaa;
   private LivingEntity target;
   private int duration;

   public EntityWave(EntityType<? extends EntityWave> type, World worldIn) {
      super(type, worldIn);
      this.goalSelector.removeGoal(this.aiWander);
      this.goalSelector.removeGoal(this.folow);
      this.killcount = -10.0D;
      this.MiniDamage = 0.1F;
      this.duration = 1;
   }

   public EntityWave(World worldIn) {
      this(SRPEntities.WAVE.get(), worldIn);
   }

   @Override
   protected void registerGoals() {
      this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.0D, false));
   }

   public void applyBonuses(SRPSaveData saveData, World world) {
   }

   public static AttributeModifierMap.MutableAttribute createAttributes() {
      return EntityParasiteBase.createDefaultParasiteAttributes()
              .add(Attributes.MAX_HEALTH, 1.0D)
              .add(Attributes.MOVEMENT_SPEED, 0.45D)
              .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
              .add(Attributes.FOLLOW_RANGE, 20.0D);
   }

   public void setDamages(double baseDamage, float min, int range, int durationF) {
      ModifiableAttributeInstance dmg = this.getAttribute(Attributes.ATTACK_DAMAGE);
      if (dmg != null) {
         dmg.setBaseValue(baseDamage);
      }
      this.MiniDamage = min;
      this.raaa = range;
      this.duration = durationF;
   }

   @Override
   public int getParasiteIDRegister() {
      return 211;
   }

   @Override
   public void tick() {
      super.tick();
      if (this.level.isClientSide) {
         BlockState state = this.level.getBlockState(this.blockPosition().below());
         if (state.getBlock() != Blocks.AIR) {
            for (int i = 0; 15 > i; ++i) {
               this.level.addParticle(
                       new BlockParticleData(ParticleTypes.BLOCK, state),
                       this.getX() + (double) (this.random.nextFloat() * this.getBbWidth() * 2.0F) - (double) this.getBbWidth(),
                       this.getY(),
                       this.getZ() + (double) (this.random.nextFloat() * this.getBbWidth() * 2.0F) - (double) this.getBbWidth(),
                       this.random.nextGaussian() * 0.02D,
                       this.random.nextGaussian() + 20.0D,
                       this.random.nextGaussian() * 0.02D
               );
            }
         }
      } else {
         if (this.target != null && !this.target.isAlive()) {
            this.remove();
            return;
         }

         if (this.tickCount > 40) {
            if (this.getX() == this.xo || this.getZ() == this.zo) {
               this.remove();
            }

            if (this.tickCount > 20 * this.duration) {
               this.remove();
               return;
            }
         }

         if (this.level.getBlockState(this.blockPosition()).getBlock() instanceof FlowingFluidBlock) {
            this.remove();
            return;
         }

         float f = this.getBbWidth() / 2.0F;
         float f1 = this.getBbHeight();
         AxisAlignedBB axisalignedbb = (new AxisAlignedBB(this.getX() - (double) f, this.getY(), this.getZ() - (double) f, this.getX() + (double) f, this.getY() + (double) f1, this.getZ() + (double) f)).inflate(0.4D, 0.2D, 0.4D);

         for (LivingEntity mob : this.level.getEntitiesOfClass(LivingEntity.class, axisalignedbb)) {
            if (!(mob instanceof EntityParasiteBase)) {
               this.attackEntityAsMobMinimum(mob, this.MiniDamage);
            }
         }
      }
   }

   @Override
   protected void jumpFromGround() {
      this.remove();
   }

   public boolean hurt(@Nonnull DamageSource source, float amount) {
      return false;
   }

   @Override
   public boolean canBeAffected(EffectInstance potioneffectIn) {
      return false;
   }

   public boolean doHurtTarget(@Nonnull Entity entityIn) {
      return false;
   }

   @Override
   public AxisAlignedBB getBoundingBoxForCulling() {
      return new AxisAlignedBB(0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D);
   }

   @Override
   protected void doPush(Entity entityIn) {
   }

   @Override
   protected void pushEntities() {
   }

   @Override
   public void killed(ServerWorld world, LivingEntity entityLivingIn) {
      super.killed(world, entityLivingIn);
      if (!this.level.isClientSide && this.target == entityLivingIn) {
         this.remove();
      }
   }

   @Override
   public void setTarget(@Nullable LivingEntity entitylivingbaseIn) {
      if (this.tickCount > 40) {
         this.remove();
      }
      super.setTarget(entitylivingbaseIn);
      this.target = entitylivingbaseIn;
   }
}
