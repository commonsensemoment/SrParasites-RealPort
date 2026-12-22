package com.example.scapeandrunparasites.entity.monster.infected;

import com.example.scapeandrunparasites.client.particle.SRPEnumParticle;
import com.example.scapeandrunparasites.entity.ai.EntityAIAttackMeleeStatus;
import com.example.scapeandrunparasites.entity.ai.EntityAIGetFollowers;
import com.example.scapeandrunparasites.entity.ai.EntityAISwimmingDiving;
import com.example.scapeandrunparasites.entity.ai.misc.EntityCanMelt;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPFeral;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPInfected;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.entity.monster.crude.EntityLesh;
import com.example.scapeandrunparasites.entity.monster.feral.EntityFerSheep;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import com.example.scapeandrunparasites.util.spawn.ParasiteSummon;
import javax.annotation.Nullable;
import net.minecraft.block.BlockState;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.Pose;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.goal.HurtByTargetGoal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Hand;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class EntityInfSheep extends EntityPInfected implements EntityCanMelt {
    private static final DataParameter<Float> HEIGH = EntityDataManager.defineId(EntityInfSheep.class, DataSerializers.FLOAT);
    private static final DataParameter<Boolean> MELTING = EntityDataManager.defineId(EntityInfSheep.class, DataSerializers.BOOLEAN);
   private static final DataParameter<Integer> TEX_VARIANT;
    private float aSize;
    private int sound;

    public EntityInfSheep(EntityType<? extends EntityInfSheep> type, World worldIn) {
        super(type, worldIn);
        this.aSize = 1.0F;
        this.canModRender = 1;
        this.type = 12;
        this.fuseTime = 40;
        this.thisMelting = true;
    }

    public EntityInfSheep(World worldIn) {
        this(SRPEntities.INF_SHEEP.get(), worldIn);
    }

    @Override
    public int getParasiteIDRegister() {
        return 14;
    }

    @Override
    public int canSpawnByIDData() {
        return SRPConfigMobs.infsheepCanSpawnAssimilatedNat;
    }

    @Override
    protected void registerGoals() {
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.goalSelector.addGoal(0, new EntityAISwimmingDiving(this, 0.08D));
        this.goalSelector.addGoal(3, new EntityAIAttackMeleeStatus(this, 1.5D, false, 0.0D));
        this.goalSelector.addGoal(8, new LookRandomlyGoal(this));
        this.goalSelector.addGoal(6, new EntityAIGetFollowers(this, 1, 16));
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return EntityParasiteBase.createDefaultParasiteAttributes()
                .add(Attributes.MAX_HEALTH, SRPAttributes.INFSHEEP_HEALTH)
                .add(Attributes.ARMOR, SRPAttributes.INFSHEEP_ARMOR)
                .add(Attributes.MOVEMENT_SPEED, 0.23D)
                .add(Attributes.KNOCKBACK_RESISTANCE, SRPAttributes.INFSHEEP_KD_RESISTANCE)
                .add(Attributes.ATTACK_DAMAGE, SRPAttributes.INFSHEEP_ATTACK_DAMAGE)
                .add(Attributes.FOLLOW_RANGE, SRPConfig.infectedFollow);
    }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(HEIGH, 0.0F);
      this.entityData.define(MELTING, false);
      this.entityData.define(TEX_VARIANT, 0);
   }

   public int getTextureVariant() {
      return (Integer)this.entityData.get(TEX_VARIANT);
   }

   public void setTextureVariant(int v) {
      if (v < 0) {
         v = 0;
      }

      if (v > 2) {
         v = 2;
      }

      this.entityData.set(TEX_VARIANT, v);
   }

   private void rollTextureVariantWeighted() {
      float r = this.random.nextFloat();
      if (r < 0.1F) {
         this.setTextureVariant(2);
      } else if (r < 0.4F) {
         this.setTextureVariant(1);
      } else {
         this.setTextureVariant(0);
      }

   }

    @Override
    public EntitySize getDimensions(Pose poseIn) {
        float h = this.isMelting() && this.getTHeigh() > 0.0F ? this.getTHeigh() : 1.3F;
        return EntitySize.scalable(0.9F, h);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        this.melting();
    }

   @Nullable
   public ILivingEntityData finalizeSpawn(DifficultyInstance difficulty, @Nullable ILivingEntityData livingdata) {
      livingdata = super.finalizeSpawn(difficulty, livingdata);
      if (!this.level.isClientSide) {
         this.rollTextureVariantWeighted();
      }

      return livingdata;
   }

    @Override
    protected void tickDeath() {
        super.tickDeath();
        if (1.57F > this.getTHeigh() && !this.level.isClientSide) {
            this.setTHeigh(0.17F);
        }

        if (this.deathTime == 20 && !this.level.isClientSide && SRPAttributes.INFSHEEP_HEADCHANCE >= this.random.nextDouble()) {
         ParasiteSummon.spawnM(this, new String[]{"srparasites:sim_sheephead;1;1"}, 0, false, this.getCustomName());
        }
    }

   public void addAdditionalSaveData(CompoundNBT compound) {
      super.addAdditionalSaveData(compound);
      compound.putInt("TextureVariant", this.getTextureVariant());
   }

   public void readAdditionalSaveData(CompoundNBT compound) {
      super.readAdditionalSaveData(compound);
      if (compound.contains("TextureVariant", 3)) {
         this.setTextureVariant(compound.getInt("TextureVariant"));
      }

   }

    @Override
    public void melt() {
        this.setWait(1000);
        this.entityData.set(HEIGH, 1.3F);
        this.entityData.set(MELTING, true);
    }

    @Override
    public void melting() {
        if (this.isMelting()) {
            if (this.sound % 20 == 0) {
                this.playSound(SRPSounds.INFECTED_MELT.get(), 1.0F, 1.0F);
            }

            ++this.sound;
            if ((double) this.getTHeigh() > 0.7D) {
                this.setaSize(-0.005F);
                this.setTHeigh(-0.01F);
                this.refreshDimensions();
            }

            if (!this.level.isClientSide) {
                if (0.7D >= (double) this.getTHeigh() || this.sound >= 63) {
                    EntityLesh out = new EntityLesh(this.level);
                    out.moveTo(this.getX(), this.getY(), this.getZ(), this.yRot, this.xRot);
                    if (this.hasCustomName()) {
                        out.setCustomName(this.getCustomName());
                    }

                    this.remove();
                    this.level.addFreshEntity(out);
                    out.setLegs(SRPAttributes.INFSHEEP_V, false);
                }
            } else {
                this.spawnParticles(SRPEnumParticle.GCLOUD, 127, 106, 0);
                this.spawnParticles(SRPEnumParticle.GCLOUD, 127, 0, 0);
            }
        }
    }

    @Override
    public boolean isMelting() {
        return this.entityData.get(MELTING);
    }

    @Override
    public float getTHeigh() {
        return this.entityData.get(HEIGH);
    }

    @Override
    public void setTHeigh(float in) {
        in += this.getTHeigh();
        this.entityData.set(HEIGH, in);
    }

    @Override
    public float getaSize() {
        return this.aSize;
    }

    @Override
    public void setaSize(float in) {
        this.aSize += in;
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public float getSelfeFlashIntensity2() {
        return this.aSize;
    }

    @Override
    protected void selfExplode() {
        super.selfExplode();
      ParasiteSummon.spawnM(this, new String[]{SRPConfigMobs.infsheepmob}, 0, false, this.getCustomName());
    }

    @Override
    protected float getStandingEyeHeight(Pose poseIn, EntitySize sizeIn) {
        return 0.95F * sizeIn.height;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.getParasiteStatus() != 0 ? SRPSounds.MOBSILENCE.get() : SRPSounds.INFECTEDSHEEP_GROWL.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
        return SRPSounds.INFECTEDSHEEP_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SRPSounds.INFECTEDSHEEP_DEATH.get();
    }

   public EntityPFeral getFeral(World in) {
      return new EntityFerSheep(in);
   }

    @Override
    protected void playStepSound(BlockPos pos, BlockState blockIn) {
        this.playSound(SoundEvents.SHEEP_STEP, 0.15F, 1.0F);
    }

   private void cycleTextureVariant() {
      int v = this.getTextureVariant();
      v = (v + 1) % 3;
      this.setTextureVariant(v);
   }

   public boolean mobInteract(PlayerEntity player, Hand hand) {
      ItemStack stack = player.getItemInHand(hand);
      if (super.mobInteract(player, hand)) {
         return true;
      } else if (stack.isEmpty()) {
         return false;
      } else if (stack.getItem() != Items.BONE_MEAL) {
         return false;
      } else {
         int desired = this.variantFromDyeMeta(stack.getDamageValue());
         if (desired < 0) {
            return false;
         } else {
            if (!this.level.isClientSide) {
               int before = this.getTextureVariant();
               if (before != desired) {
                  this.setTextureVariant(desired);
                  if (!player.abilities.instabuild) {
                     stack.shrink(1);
                  }
               }
            }

            return true;
         }
      }
   }

   private int variantFromDyeMeta(int meta) {
      if (meta == DyeColor.WHITE.func_176767_b()) {
         return 0;
      } else if (meta == DyeColor.GRAY.func_176767_b()) {
         return 1;
      } else if (meta == DyeColor.SILVER.func_176767_b()) {
         return 1;
      } else {
         return meta == DyeColor.BLACK.func_176767_b() ? 2 : -1;
      }
   }

   static {
      HEIGH = EntityDataManager.defineId(EntityInfSheep.class, DataSerializers.FLOAT);
      MELTING = EntityDataManager.defineId(EntityInfSheep.class, DataSerializers.BOOLEAN);
      TEX_VARIANT = EntityDataManager.defineId(EntityInfSheep.class, DataSerializers.INT);
   }
}
