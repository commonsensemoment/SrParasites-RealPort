package com.example.scapeandrunparasites.entity.monster.crude;

import com.example.scapeandrunparasites.client.particle.SRPEnumParticle;
import com.example.scapeandrunparasites.entity.ai.EntityAIParasiteFollow;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.util.spawn.ParasiteSummon;
import com.example.scapeandrunparasites.world.SRPSaveData;
import com.example.scapeandrunparasites.world.SRPWorldData;
import java.util.Random;
import java.util.function.Predicate;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Pose;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.ModifiableAttributeInstance;
import net.minecraft.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.LookRandomlyGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.NearestAttackableTargetGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.monster.CreeperEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.WaterMobEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class EntityLesh extends EntityParasiteBase {
    private int noLegs;
    private int noTimes;
    private float tSize;
    private float aSize;
    private int delay;
    private boolean st1;
    private float tSpeed;
    private static final DataParameter<Float> SIZE = EntityDataManager.defineId(EntityLesh.class, DataSerializers.FLOAT);

    public EntityLesh(EntityType<? extends EntityLesh> type, World worldIn) {
        super(type, worldIn);
        this.goalSelector.removeGoal(this.folow);
        this.noLegs = (1 + this.random.nextInt(2)) * 2;
        this.noTimes = 1;
        this.st1 = false;
        this.tSize = 1.0F;
        this.aSize = 1.0F;
        this.fuseTime = 70;
        this.killcount = -10.0D;
        this.type = 100;
    }

    public EntityLesh(World worldIn) {
        this(SRPEntities.LESH.get(), worldIn);
    }

    @Override
    public int getParasiteIDRegister() {
        return 23;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new SwimGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0D, false));
        this.goalSelector.addGoal(8, new LookRandomlyGoal(this));
        this.goalSelector.addGoal(6, new EntityAIParasiteFollow(this, 1.3D, 10.0D, 2.0D, false));
        this.goalSelector.addGoal(1, new EntityAILeshCombine(this, 1.1D));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, EntityLesh.class, false, false));
        this.goalSelector.addGoal(3, new AvoidEntityGoal<>(this, LivingEntity.class, 8.0F, 1.0D, 1.0D, new Predicate<LivingEntity>() {
            @Override
            public boolean test(@Nullable LivingEntity entity) {
                return !(entity instanceof WaterMobEntity) && !(entity instanceof CreeperEntity) && !(entity instanceof EntityParasiteBase) && !(entity instanceof AnimalEntity);
            }
        }));
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(SIZE, this.tSize);
    }

    @Override
    public EntitySize getDimensions(Pose poseIn) {
        return EntitySize.scalable(0.7F + (this.getaSize() - 1.0F), 0.5F + (this.getaSize() - 1.0F));
    }

    public static AttributeModifierMap.MutableAttribute createAttributes() {
        return EntityParasiteBase.createDefaultParasiteAttributes()
                .add(Attributes.MAX_HEALTH, 15.0D)
                .add(Attributes.ARMOR, 0.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.23D)
                .add(Attributes.ATTACK_DAMAGE, 0.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.0D)
                .add(Attributes.FOLLOW_RANGE, SRPConfig.adaptedFollow);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.getTarget() != null && this.tickCount % 20 == 0) {
            if (!this.getTarget().isAlive()) {
                this.setTarget((LivingEntity) null);
            }

            if (this.getTarget() instanceof EntityLesh) {
                EntityLesh meh = (EntityLesh) this.getTarget();
                if (this.getTimes() + meh.getTimes() > 4) {
                    this.setTarget((LivingEntity) null);
                }
            }
        }

        if (this.gettSize() > this.getaSize()) {
            this.setaSize(0.01F);
            this.refreshDimensions();
        }

      if (this.getTimes() >= 4 && this.srpTicks == 10 || this.tickCount > 800 && this.getTimes() > 1) {
            ++this.delay;
            this.st1 = true;
        }

        if (this.delay >= 4 && this.st1) {
            this.setSelfeState(1);
        }

      if (!this.level.isClientSide) {
         if (SRPConfigSystems.disloGiveBodies && this.isAlive() && this.srpTicks == 10 && SRPSaveData.get(this.level).getCurrentCode(SRPSaveData.getDimId(this.level), 20) >= 1) {
            ParasiteEventEntity.spawnNext(this, ParasiteEventEntity.getRandomPrimitive(this.level), true, false);
            return;
         }

         if (!this.removed && this.getHealth() > 0.0F && this.getHealth() < this.getMaxHealth()) {
            this.setHealth(this.getHealth() + 0.007F);
        }
    }
   }

    @Override
    public void tick() {
        if (this.isAlive()) {
            this.lastActiveTime = this.timeSinceIgnited;
            this.dyingBurst(false, 2);
        }
        super.tick();
    }

    @Override
    protected void dyingBurst(boolean fromDeath, int value) {
        int i = this.getSelfeState();
        if (i > 0 && this.timeSinceIgnited == 0) {
            this.playSound(SRPSounds.FLESH_GROW.get(), 10.0F, 1.0F);
        }

        this.timeSinceIgnited += i * value;
        if (0 > this.timeSinceIgnited) {
            this.timeSinceIgnited = 0;
        }

        if (this.timeSinceIgnited >= this.fuseTime) {
            this.timeSinceIgnited = this.fuseTime;
            this.selfExplode();
        }
    }

    @Override
    protected void selfExplode() {
        if (!this.level.isClientSide) {
            this.dead = true;
            this.remove();
            this.spawnPrimitive(this, this.noLegs);
            this.playSound(SRPSounds.FLESH_PRIMITIVE.get(), 1.0F, 1.0F);
        } else {
            this.spawnParticles(SRPEnumParticle.GCLOUD, 127, 0, 0);
        }
    }

    public int getLegs() {
        return this.noLegs;
    }

    public void setLegs(int i, boolean plus) {
        if (plus) {
            this.noLegs += i;
        } else {
            this.noLegs = i;
        }
    }

    @Override
   public boolean doHurtTarget(@Nonnull Entity entityIn) {
        if (!(entityIn instanceof EntityLesh)) {
            return true;
        } else {
            ++this.delay;
            if (this.delay >= 3) {
                EntityLesh meh = (EntityLesh) entityIn;
                if (this.getaSize() >= meh.getaSize()) {
                    if (!this.hasCustomName() && meh.hasCustomName()) {
                        this.setCustomName(meh.getCustomName());
                    }

                    this.setLegs(meh.getLegs(), true);
                    this.setTimes(meh.getTimes());
                    meh.particleStatus((byte) 6);
                    meh.remove();
                    this.playSound(SRPSounds.FLESH_EAT.get(), 1.0F, 1.0F);
                    this.settSize(0.3F);
                    this.resetDelay();
                    ModifiableAttributeInstance speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
                    if (speed != null) {
                        this.settSpeed((float) (speed.getBaseValue() - 0.01D));
                        speed.setBaseValue((double) this.tSpeed);
                    }
                    this.particleStatus((byte) 5);
                    this.playSound(SRPSounds.FLESH_GROW.get(), 10.0F, 1.0F);
                }
            }
            return true;
        }
    }

    public int getTimes() {
        return this.noTimes;
    }

    public void setTimes(int in) {
        this.noTimes += in;
    }

    @Override
    protected float getStandingEyeHeight(Pose poseIn, EntitySize sizeIn) {
        return 0.3F;
    }

    public float gettSize() {
        return this.entityData.get(SIZE);
    }

    public void settSize(float in) {
        this.tSize += in;
        this.entityData.set(SIZE, this.tSize);
    }

    public void settSpeed(float in) {
        this.tSpeed = in;
    }

    public float getaSize() {
        return this.aSize;
    }

    public void setaSize(float in) {
        this.aSize += in;
    }

    public void resetDelay() {
        this.delay = 0;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SRPSounds.FLESH_GROWL.get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSourceIn) {
        return SRPSounds.FLESH_HURT.get();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SRPSounds.FLESH_DEATH.get();
    }

   protected void playStepSound(BlockPos pos, Block blockIn) {
      this.playSound(SRPSounds.LITE_FLESH_SLIDE.get(), 0.3F, 1.0F);
   }

    @Override
    public void addAdditionalSaveData(CompoundNBT compound) {
        super.addAdditionalSaveData(compound);
        compound.putFloat("leshtotalsize", this.tSize);
        compound.putFloat("leshactualsize", this.aSize);
        compound.putInt("leshlegs", this.noLegs);
        compound.putInt("leshtimes", this.noTimes);
        compound.putFloat("leshspeed", this.tSpeed);
    }

    @Override
    public void readAdditionalSaveData(CompoundNBT compound) {
        super.readAdditionalSaveData(compound);
        if (compound.contains("leshtotalsize", 99)) {
            this.tSize = compound.getFloat("leshtotalsize");
            this.entityData.set(SIZE, compound.getFloat("leshtotalsize"));
        }
        if (compound.contains("leshlegs", 99)) {
            this.noLegs = compound.getInt("leshlegs");
        }
        if (compound.contains("leshtimes", 99)) {
            this.noTimes = compound.getInt("leshtimes");
        }
        if (compound.contains("leshspeed", 99)) {
            this.tSpeed = compound.getFloat("leshspeed");
        }
    }
    @OnlyIn(Dist.CLIENT)
    public float getSelfeFlashIntensityS() {
        return this.aSize;
    }
    @OnlyIn(Dist.CLIENT)
    @Override
    public void handleEntityEvent(byte id) {
        if (id == 4) {
            this.tSize += 0.3F;
        } else {
            super.handleEntityEvent(id);
        }
    }
    private void spawnPrimitive(EntityLesh host, int code) {
        host.remove();
      this.merge(this, code, this.getCustomName());
    }

   private boolean merge(EntityParasiteBase entityin, int code, String name) {
      if (SRPConfigSystems.mergeRandom) {
         entityin.particleStatus((byte)7);
         Random rand = new Random();
         int index = rand.nextInt(SRPConfigSystems.mergeMobTable.length);
         boolean flag = true;

         for(int limit = 0; flag; ++index) {
            if (index >= SRPConfigSystems.mergeMobTable.length) {
               index = 0;
               ++limit;
            }

            if (limit == 2) {
               return false;
            }

            if (SRPConfigSystems.mergeMobTable[index] != null) {
               String[] entityC = SRPConfigSystems.mergeMobTable[index].split(";");
               ParasiteSummon.spawnM(entityin, new String[]{entityC[0] + ";1;1"}, 7, true, name);
               flag = false;
               if (SRPConfigSystems.useEvolution) {
                  SRPWorldData data = SRPWorldData.get(entityin.level);
                  SRPSaveData.get(entityin.level).setTotalKills(SRPSaveData.getDimId(entityin.level), SRPConfigSystems.valueMerge, true, entityin.level, true, 40);
               }

               return true;
            }
         }
      } else {
         for(int i = 0; i < SRPConfigSystems.mergeMobTable.length; ++i) {
            if (SRPConfigSystems.mergeMobTable[i] != null) {
               String[] entityC = SRPConfigSystems.mergeMobTable[i].split(";");
               int points = Integer.parseInt(entityC[1]);
               if (points == code) {
                  ParasiteSummon.spawnM(entityin, new String[]{entityC[0] + ";1;1"}, 7, true, name);
                  if (SRPConfigSystems.useEvolution) {
                     SRPSaveData.get(entityin.level).setTotalKills(SRPSaveData.getDimId(entityin.level), SRPConfigSystems.valueMerge, true, entityin.level, true, 41);
                  }

                  return true;
               }
            }
         }

         Random rand = new Random();
         int index = rand.nextInt(SRPConfigSystems.mergeMobTable.length);
         boolean flag = true;

         for(int limit = 0; flag; ++index) {
            if (index >= SRPConfigSystems.mergeMobTable.length) {
               index = 0;
               ++limit;
            }

            if (limit == 2) {
               return false;
            }

            if (SRPConfigSystems.mergeMobTable[index] != null) {
               String[] entityC = SRPConfigSystems.mergeMobTable[index].split(";");
               ParasiteSummon.spawnM(entityin, new String[]{entityC[0] + ";1;1"}, 7, true, name);
               flag = false;
               if (SRPConfigSystems.useEvolution) {
                  SRPSaveData.get(entityin.level).setTotalKills(SRPSaveData.getDimId(entityin.level), SRPConfigSystems.valueMerge, true, entityin.level, true, 42);
               }

               return true;
            }
         }
      }

      return false;
   }
    static class EntityAILeshCombine extends Goal {
        private final EntityLesh parent;
        public EntityAILeshCombine(EntityLesh animal, double speedIn) {
            this.parent = animal;
        }
        @Override
        public boolean canUse() {
            LivingEntity target = this.parent.getTarget();
            return target == null || !target.isAlive();
        }
        @Override
        public void tick() {
            if (this.parent.tickCount % 20 == 0) {
                ModifiableAttributeInstance followAttr = this.parent.getAttribute(Attributes.FOLLOW_RANGE);
                double range = followAttr != null ? followAttr.getValue() : 16.0D;
                AxisAlignedBB axisalignedbb = (new AxisAlignedBB(this.parent.getX(), this.parent.getY(), this.parent.getZ(), this.parent.getX() + 1.0D, this.parent.getY() + 1.0D, this.parent.getZ() + 1.0D)).inflate(range);
                for (EntityLesh mob : this.parent.level.getEntitiesOfClass(EntityLesh.class, axisalignedbb)) {
                    if (mob != this.parent && this.parent.canSee(mob) && mob.isAlive() && mob.getLastHurtByMob() == null && 4 >= mob.getTimes() + this.parent.getTimes()) {
                        this.parent.setTarget(mob);
                        mob.setTarget(this.parent);
                        return;
                    }
                }
            }
        }
    }
}