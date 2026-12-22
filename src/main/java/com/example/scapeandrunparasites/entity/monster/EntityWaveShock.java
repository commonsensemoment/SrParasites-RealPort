package com.example.scapeandrunparasites.entity.monster;

import com.example.scapeandrunparasites.block.IMetaName;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.world.SRPSaveData;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.EndGatewayBlock;
import net.minecraft.block.EndPortalFrameBlock;
import net.minecraft.block.FlowingFluidBlock;
import net.minecraft.block.NetherPortalBlock;
import net.minecraft.block.material.Material;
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
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.event.ForgeEventFactory;

public class EntityWaveShock extends EntityParasiteBase {
   private int raaa;
   private double targetX;
   private double targetY;
   private double targetZ;
   private int duration;
   private boolean canTarget;
   EntityParasiteBase caster;

   public EntityWaveShock(EntityType<? extends EntityWaveShock> type, World worldIn) {
      super(type, worldIn);
      this.goalSelector.removeGoal(this.aiWander);
      this.goalSelector.removeGoal(this.folow);
      this.killcount = -10.0D;
      this.MiniDamage = 0.1F;
      this.canTarget = true;
      this.duration = 1;
   }

   public EntityWaveShock(World worldIn) {
      this(SRPEntities.WAVE_SHOCK.get(), worldIn);
   }

   public EntityWaveShock(World worldIn, EntityParasiteBase father) {
      this(worldIn);
      this.caster = father;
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
              .add(Attributes.MOVEMENT_SPEED, 0.5D)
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
      return 213;
   }

   @Override
   public void tick() {
      super.tick();
      if (this.level.isClientSide) {
         BlockState state = this.level.getBlockState(this.blockPosition().below());
         if (state.getBlock() != Blocks.AIR) {
            for (int i = 0; 35 > i; ++i) {
               this.level.addParticle(
                       new BlockParticleData(ParticleTypes.BLOCK, state),
                       this.getX() + (double) this.random.nextFloat() * (double) this.getBbWidth() * 1.2D * 2.0D - (double) this.getBbWidth() * 1.2D,
                       this.getY(),
                       this.getZ() + (double) this.random.nextFloat() * (double) this.getBbWidth() * 1.2D * 2.0D - (double) this.getBbWidth() * 1.2D,
                       this.random.nextGaussian() * 0.02D,
                       this.random.nextGaussian() + 140.0D,
                       this.random.nextGaussian() * 0.02D
               );
            }
         }
      } else {
         if (this.targetX == 0.0D || this.caster == null) {
            this.remove();
            return;
         }

         if (this.level.getBlockState(this.blockPosition()).getBlock() instanceof FlowingFluidBlock) {
            this.remove();
            return;
         }

         if (this.tickCount > 20) {
            if (this.getX() == this.xo || this.getZ() == this.zo) {
               this.remove();
            }

            if (this.tickCount > 20 * this.duration) {
               this.remove();
               return;
            }
         }

         this.skillBreakBlocks();
         float f = this.getBbWidth() / 2.0F;
         float f1 = this.getBbHeight();
         AxisAlignedBB axisalignedbb = (new AxisAlignedBB(this.getX() - (double) f, this.getY(), this.getZ() - (double) f, this.getX() + (double) f, this.getY() + (double) f1, this.getZ() + (double) f)).inflate(1.5D, 0.2D, 1.5D);

         for (LivingEntity mob : this.level.getEntitiesOfClass(LivingEntity.class, axisalignedbb)) {
            if (!(mob instanceof EntityParasiteBase)) {
               this.doHurtTarget(mob);
            }
         }

         if (this.distanceToSqr(this.targetX, this.targetY, this.targetZ) > 2.0D) {
            this.getMoveControl().setWantedPosition(this.targetX, this.targetY, this.targetZ, 0.6D);
         }

         if (this.getX() == this.targetX && this.getZ() == this.targetZ) {
            this.remove();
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

   @Override
   public boolean doHurtTarget(@Nonnull Entity entityIn) {
      if (this.caster == null) {
         return false;
      } else {
         boolean flag = this.caster.doHurtTarget(entityIn);
         if (flag) {
            entityIn.setDeltaMovement(entityIn.getDeltaMovement().add(0.0D, 0.64645D, 0.0D));
         }
         return flag;
      }
   }

   @Override
   protected void doPush(Entity entityIn) {
   }

   @Override
   protected void pushEntities() {
   }

   @Override
   public AxisAlignedBB getBoundingBoxForCulling() {
      return new AxisAlignedBB(0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D);
   }

   @Override
   public void setTarget(@Nullable LivingEntity entitylivingbaseIn) {
      if (40 >= this.tickCount && this.caster != null && entitylivingbaseIn != null) {
         if (this.canTarget) {
            this.targetX = entitylivingbaseIn.getX();
            this.targetY = this.caster.getY();
            this.targetZ = entitylivingbaseIn.getZ();
            this.blockH = this.caster.getBlockH();
            this.BGrange = 2;
            this.BGheight = 3;
            this.canTarget = false;
         }
      } else {
         this.remove();
      }
   }

   public void skillBreakBlocks() {
      if (!this.removed && this.caster != null) {
         int blocksbroke = 0;
         if (ForgeEventFactory.getMobGriefingEvent(this.level, this)) {
            int i1 = MathHelper.floor(this.getY());
            double l1 = this.getX();
            double i2 = this.getZ();
            boolean flag = false;
            int Brangeatm = this.BGrange;
            int offsetT = 0;

            for(int k2 = -1 * this.BGrange; k2 <= 1 * this.BGrange; ++k2) {
               for(int l2 = -1 * this.BGrange; l2 <= 1 * this.BGrange; ++l2) {
                  for(int j = offsetT; j <= this.BGheight + offsetT; ++j) {
                     double i3 = l1 + (double)k2;
                     double k = (double)(i1 + j);
                     double l = i2 + (double)l2;
                     BlockPos blockpos = new BlockPos(i3, k, l);
                     BlockState iblockstate = this.level.getBlockState(blockpos);
                     Block block = iblockstate.getBlock();
                     float bHard = iblockstate.getDestroySpeed(this.level, blockpos);
                     if (bHard <= this.blockH && bHard >= 0.0F && (!(block instanceof IMetaName) || block == SRPBlocks.ParasiteCanister.get()) && block != SRPBlocks.BiomeHeart.get() && block != SRPBlocks.ColonyHeart.get() && block != SRPBlocks.ParasiteRubbleDense.get() && block != SRPBlocks.ParasiteCanisterActive.get() && block != SRPBlocks.dodN.get() && !(block instanceof FlowingFluidBlock) && !(block instanceof BlockPortal) && !(block instanceof BlockEndGateway) && !(block instanceof BlockEndPortalFrame) && iblockstate.getMaterial() != Material.field_151567_E) {
                        String name = block.getRegistryName().toString();
                        if (!this.blockException(name) && block != Blocks.AIR && block.canEntityDestroy(iblockstate, this.level, blockpos, this) && ForgeEventFactory.onEntityDestroyBlock(this, blockpos, iblockstate)) {
                           if (!SRPConfig.cystActive) {
                              this.destroyBlockPos(blockpos, SRPConfig.doTileDrops);
                           } else {
                              int meta = block.getValue(iblockstate);
                              flag = this.destroyBlockPos(blockpos, false) || flag;
                              if (SRPConfig.doTileDrops) {
                                 this.caster.addToBlockInv(name + ";" + meta);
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
   }
}