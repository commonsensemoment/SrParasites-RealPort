package com.example.scapeandrunparasites.entity;

import com.example.scapeandrunparasites.client.particle.ParticleSpawner;
import com.example.scapeandrunparasites.client.particle.SRPEnumParticle;
import com.example.scapeandrunparasites.entity.ai.misc.EntityPCosmical;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.block.material.PushReaction;
import net.minecraft.command.arguments.ParticleArgument;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.Pose;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.network.IPacket;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.particles.IParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionUtils;
import net.minecraft.potion.Potions;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fml.network.NetworkHooks;

public class EntityToxicCloud extends Entity {
    private static final DataParameter<Float> DATA_RADIUS = EntityDataManager.defineId(EntityToxicCloud.class, DataSerializers.FLOAT);
    private static final DataParameter<Float> DATA_HEIGHT = EntityDataManager.defineId(EntityToxicCloud.class, DataSerializers.FLOAT);
    private static final DataParameter<Byte> DATA_COLOR = EntityDataManager.defineId(EntityToxicCloud.class, DataSerializers.BYTE);
    private static final DataParameter<Boolean> DATA_WAITING = EntityDataManager.defineId(EntityToxicCloud.class, DataSerializers.BOOLEAN);
    private static final DataParameter<IParticleData> DATA_PARTICLE = EntityDataManager.defineId(EntityToxicCloud.class, DataSerializers.PARTICLE);
    private Potion potion = Potions.EMPTY;
    private final List<EffectInstance> effects = Lists.newArrayList();
    private final Map<Entity, Integer> victims = Maps.newHashMap();
    private int duration = 600;
    private int waitTime = 20;
    private int reapplicationDelay = 20;
    private float radiusOnUse;
    private float radiusPerTick;
   private EntityParasiteBase owner;
   public int effectParticles;
    private UUID ownerUUID;

    public EntityToxicCloud(EntityType<? extends EntityToxicCloud> type, World worldIn) {
        super(type, worldIn);
        this.noPhysics = true;
        this.setRadius(3.0F, 0.5F);
    }

    public EntityToxicCloud(World worldIn) {
        this(SRPEntities.TOXIC_CLOUD.get(), worldIn);
    }

    public EntityToxicCloud(World worldIn, double x, double y, double z) {
        this(worldIn);
        this.setPos(x, y, z);
    }

    @Override
    protected void defineSynchedData() {
        this.getEntityData().define(DATA_COLOR, (byte) 0);
        this.getEntityData().define(DATA_RADIUS, 0.5F);
        this.getEntityData().define(DATA_HEIGHT, 0.5F);
        this.getEntityData().define(DATA_WAITING, false);
        this.getEntityData().define(DATA_PARTICLE, ParticleTypes.ENTITY_EFFECT);
    }

    public void setRadius(float radiusIn, float heightIn) {
        double d0 = this.getX();
        double d1 = this.getY();
        double d2 = this.getZ();
        this.refreshDimensions();
        this.setPos(d0, d1, d2);
        if (!this.level.isClientSide) {
            this.getEntityData().set(DATA_RADIUS, radiusIn);
            this.getEntityData().set(DATA_HEIGHT, heightIn);
        }
    }

    @Override
    public EntitySize getDimensions(Pose poseIn) {
        return EntitySize.scalable(this.getRadius() * 2.0F, this.getHeight());
    }

    public float getRadius() {
        return this.getEntityData().get(DATA_RADIUS);
    }

    public float getHeight() {
        return this.getEntityData().get(DATA_HEIGHT);
    }

    public void setPotion(Potion potionIn) {
        this.potion = potionIn;
    }

    public void addEffect(EffectInstance effect) {
        this.effects.add(effect);
    }

    public byte getColor() {
        return this.getEntityData().get(DATA_COLOR);
    }

    public void setColor(int colorIn) {
        this.getEntityData().set(DATA_COLOR, (byte) colorIn);
    }

    public IParticleData getParticle() {
        return this.getEntityData().get(DATA_PARTICLE);
    }

    public void setParticle(IParticleData particleIn) {
        this.getEntityData().set(DATA_PARTICLE, particleIn);
    }

    protected void setWaiting(boolean ignoreRadius) {
        this.getEntityData().set(DATA_WAITING, ignoreRadius);
    }

    public boolean isWaiting() {
        return this.getEntityData().get(DATA_WAITING);
    }

    public int getDuration() {
        return this.duration;
    }

    public void setDuration(int durationIn) {
        this.duration = durationIn;
    }

    @Override
    public void tick() {
        super.tick();
        boolean flag = this.isWaiting();
        float f = this.getRadius();
        if (this.level.isClientSide) {
            IParticleData iparticledata = this.getParticle();
            if (flag) {
                if (this.random.nextInt(3) != 0) {
                    for (int i = 0; 2 > i; ++i) {
                        float f1 = this.random.nextFloat() * ((float) Math.PI * 2.0F);
                        float f2 = MathHelper.sqrt(this.random.nextFloat()) * 0.2F;
                        float f3 = MathHelper.cos(f1) * f2;
                        float f4 = MathHelper.sin(f1) * f2;
                        if (iparticledata.getType() == ParticleTypes.ENTITY_EFFECT) {
                            int j = this.random.nextBoolean() ? 16777215 : this.getColor();
                            int k = j >> 16 & 255;
                            int l = j >> 8 & 255;
                            int i1 = j & 255;
                            this.level.addAlwaysVisibleParticle(iparticledata, this.getX() + (double) f3, this.getY() + (double) (this.random.nextFloat() * this.getBbHeight()), this.getZ() + (double) f4, (double) ((float) k / 255.0F), (double) ((float) l / 255.0F), (double) ((float) i1 / 255.0F));
                        } else {
                            this.level.addAlwaysVisibleParticle(iparticledata, this.getX() + (double) f3, this.getY() + (double) (this.random.nextFloat() * this.getBbHeight()), this.getZ() + (double) f4, 0.0D, 0.0D, 0.0D);
                        }
                    }
                }
            } else {
                float f5 = (float) Math.PI * f * f;

                for (int k1 = 0; f5 > (float) k1; ++k1) {
                    if (this.random.nextInt(3) == 0) {
                        float f6 = this.random.nextFloat() * ((float) Math.PI * 2.0F);
                        float f7 = MathHelper.sqrt(this.random.nextFloat()) * f;
                        float f8 = MathHelper.cos(f6) * f7;
                        float f9 = MathHelper.sin(f6) * f7;
                        if (iparticledata.getType() == ParticleTypes.ENTITY_EFFECT) {
                            int l1 = this.getColor();
                            int i2 = l1 >> 16 & 255;
                            int j2 = l1 >> 8 & 255;
                            int j1 = l1 & 255;
                     double d11 = this.getX() + (double)f8 * (double)1.0F;
                     double d22 = this.getY() + (double)(this.random.nextFloat() * this.height);
                     double d33 = this.getZ() + (double)f9 * (double)1.0F;
                     double d44 = (double)((float)i2 / 255.0F);
                     double d55 = (double)((float)j2 / 255.0F);
                     double d66 = (double)((float)j1 / 255.0F);
                     if (this.effectParticles == 1) {
                        this.level.addAlwaysVisibleParticle(ParticleTypes.FLAME.func_179348_c(), d11, d22, d33, d44, d55, d66, new int[0]);
                        this.spawnParticles(SRPEnumParticle.GCLOUD, 0, 0, 0, d11, d22 + (double)0.5F, d33, d44, d55, d66);
                     } else {
                        this.level.addAlwaysVisibleParticle(ParticleTypes.SPELL_MOB.func_179348_c(), d11, d22, d33, d44, d55, d66, new int[0]);
                     }
                        } else {
                            this.level.addAlwaysVisibleParticle(iparticledata, this.getX() + (double) f8, this.getY() + (double) (this.random.nextFloat() * this.getBbHeight()), this.getZ() + (double) f9, (0.5D - this.random.nextDouble()) * 0.15D, 0.01D, (0.5D - this.random.nextDouble()) * 0.15D);
                        }
                    }
                }
            }
        } else {
            if (this.tickCount >= this.waitTime + this.duration) {
                this.remove();
                return;
            }

            boolean flag1 = this.waitTime > this.tickCount;
            if (flag != flag1) {
                this.setWaiting(flag1);
            }

            if (flag1) {
                return;
            }

            if (this.radiusPerTick != 0.0F) {
                f += this.radiusPerTick;
                if (0.5F > f) {
                    this.remove();
                    return;
                }

                this.setRadius(f, this.getHeight());
            }

            if (this.tickCount % 5 == 0) {
                this.victims.entrySet().removeIf((entry) -> this.tickCount >= entry.getValue());
                List<EffectInstance> potions = Lists.newArrayList();

                for (EffectInstance potioneffect1 : this.potion.getEffects()) {
                    potions.add(new EffectInstance(potioneffect1.getEffect(), potioneffect1.getDuration() / 4, potioneffect1.getAmplifier(), potioneffect1.isAmbient(), potioneffect1.isVisible()));
                }

                potions.addAll(this.effects);
                if (potions.isEmpty()) {
                    this.victims.clear();
                } else {
                    List<LivingEntity> list = this.level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox());
                    if (!list.isEmpty()) {
                        for (LivingEntity entitylivingbase : list) {
                     boolean pb = entitylivingbase instanceof EntityParasiteBase;
                     if (this.owner != null) {
                        if (!pb) {
                           this.owner.attackEntityAsMobMinimum(entitylivingbase, this.owner.getMiniDamage() / 2.0F);
                        }

                        if (!(entitylivingbase instanceof EntityPCosmical)) {
                           entitylivingbase.hurt(DamageSource.field_188407_q, 10.0F);
                        }
                     }

                     if (!pb && !this.reapplicationDelayMap.containsKey(entitylivingbase) && entitylivingbase.isAffectedByPotions()) {
                                double d0 = entitylivingbase.getX() - this.getX();
                                double d1 = entitylivingbase.getZ() - this.getZ();
                                double d2 = d0 * d0 + d1 * d1;
                                if ((double) (f * f) >= d2) {
                                    this.victims.put(entitylivingbase, this.tickCount + this.reapplicationDelay);
                                    for (EffectInstance potioneffect : potions) {
                                        if (potioneffect.getEffect().isInstantenous()) {
                                            potioneffect.getEffect().applyInstantenousEffect(this, this.getOwner(), entitylivingbase, potioneffect.getAmplifier(), 0.5D);
                                        } else {
                                            SRPPotions.applyStackPotion(potioneffect.getEffect(), entitylivingbase, potioneffect.getDuration(), potioneffect.getAmplifier());
                                        }
                                    }
                                    if (this.radiusOnUse != 0.0F) {
                                        f += this.radiusOnUse;
                                        if (0.5F > f) {
                                            this.remove();
                                            return;
                                        }
                                        this.setRadius(f, this.getHeight());
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    public void setRadiusOnUse(float radiusOnUseIn) {
        this.radiusOnUse = radiusOnUseIn;
    }
    public void setRadiusPerTick(float radiusPerTickIn) {
        this.radiusPerTick = radiusPerTickIn;
    }
    public void setWaitTime(int waitTimeIn) {
        this.waitTime = waitTimeIn;
    }

   public void setOwner(@Nullable EntityParasiteBase ownerIn) {
      this.owner = ownerIn;
      this.ownerUniqueId = ownerIn == null ? null : ownerIn.getUUID();
   }
    public void setOwner(@Nullable LivingEntity ownerIn) {
        this.owner = ownerIn;
        this.ownerUUID = ownerIn == null ? null : ownerIn.getUUID();
    }

   @Nullable
   public EntityParasiteBase getOwner() {
      if (this.owner == null && this.ownerUniqueId != null && this.level instanceof ServerWorld) {
         Entity entity = ((ServerWorld)this.level).getEntity(this.ownerUniqueId);
         if (entity instanceof EntityParasiteBase) {
            this.owner = (EntityParasiteBase)entity;
         }
      }

      return this.owner;
   }

   public void handleEntityEvent(byte id) {
      if (id == 77) {
         this.effectParticles = 1;
      } else {
         super.handleEntityEvent(id);
      }

   }
    @Override
    protected void readAdditionalSaveData(CompoundNBT compound) {
        this.tickCount = compound.getInt("Age");
        this.duration = compound.getInt("Duration");
        this.waitTime = compound.getInt("WaitTime");
        this.reapplicationDelay = compound.getInt("ReapplicationDelay");
        this.radiusOnUse = compound.getFloat("RadiusOnUse");
        this.radiusPerTick = compound.getFloat("RadiusPerTick");
        this.setRadius(compound.getFloat("Radius"), compound.getFloat("heig"));
        if (compound.hasUUID("Owner")) {
            this.ownerUUID = compound.getUUID("Owner");
        }
        if (compound.contains("Particle", 8)) {
            try {
                this.setParticle(ParticleArgument.readParticle(new StringReader(compound.getString("Particle"))));
            } catch (CommandSyntaxException var5) {
            }
        }
        if (compound.contains("Color", 99)) {
            this.setColor(compound.getInt("Color"));
        }
        if (compound.contains("Potion", 8)) {
            this.setPotion(PotionUtils.getPotion(compound));
        }
        if (compound.contains("Effects", 9)) {
            ListNBT listnbt = compound.getList("Effects", 10);
            this.effects.clear();
            for (int i = 0; listnbt.size() > i; ++i) {
                EffectInstance effectinstance = EffectInstance.load(listnbt.getCompound(i));
                if (effectinstance != null) {
                    this.addEffect(effectinstance);
                }
            }
        }
    }
    @Override
    protected void addAdditionalSaveData(CompoundNBT compound) {
        compound.putInt("Age", this.tickCount);
        compound.putInt("Duration", this.duration);
        compound.putInt("WaitTime", this.waitTime);
        compound.putInt("ReapplicationDelay", this.reapplicationDelay);
        compound.putFloat("RadiusOnUse", this.radiusOnUse);
        compound.putFloat("RadiusPerTick", this.radiusPerTick);
        compound.putFloat("Radius", this.getRadius());
        compound.putFloat("heig", this.getHeight());
        compound.putString("Particle", this.getParticle().writeToString());
        if (this.ownerUUID != null) {
            compound.putUUID("Owner", this.ownerUUID);
        }
        if (this.potion != Potions.EMPTY && this.potion != null) {
            ResourceLocation loc = Registry.POTION.getKey(this.potion);
            if (loc != null) {
                compound.putString("Potion", loc.toString());
            }
        }
        if (!this.effects.isEmpty()) {
            ListNBT listnbt = new ListNBT();
            for (EffectInstance effectinstance : this.effects) {
                listnbt.add(effectinstance.save(new CompoundNBT()));
            }
            compound.put("Effects", listnbt);
        }
    }

   @OnlyIn(Dist.CLIENT)
   public void spawnParticles(SRPEnumParticle particleType, int r, int g, int b, double d0, double d1, double d2, double d3, double d4, double d5) {
      ParticleSpawner.spawnParticle(particleType, d0, d1, d2, d3, d4, d5, r, g, b);
   }
    @Override
    public void onSyncedDataUpdated(DataParameter<?> key) {
        if (DATA_RADIUS.equals(key) || DATA_HEIGHT.equals(key)) {
            this.refreshDimensions();
        }
        super.onSyncedDataUpdated(key);
    }
    @Override
    public PushReaction getPistonPushReaction() {
        return PushReaction.IGNORE;
    }
    @Override
    public IPacket<?> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
    @Override
    public boolean fireImmune() {
        return true;
    }
}