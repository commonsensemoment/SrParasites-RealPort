package com.example.scapeandrunparasites.entity;

import com.example.scapeandrunparasites.block.BlockGore;
import com.example.scapeandrunparasites.client.particle.ParticleSpawner;
import com.example.scapeandrunparasites.client.particle.SRPEnumParticle;
import com.example.scapeandrunparasites.entity.ai.misc.EntityParasiteBase;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPEntities;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigMobs;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.world.SRPSaveData;
import java.util.List;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.Pose;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.network.IPacket;
import net.minecraft.potion.EffectInstance;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fml.network.NetworkHooks;
import net.minecraftforge.registries.ForgeRegistries;

public class EntityRemain extends Entity {
    private int plus;
    private int count;
    private int goal;
    private boolean active;
    private String parasite;
    private float health;
    private byte skin;

    public EntityRemain(EntityType<? extends EntityRemain> type, World in) {
        super(type, in);
        this.active = false;
    }

    public EntityRemain(World in) {
        this(SRPEntities.ENTITY_REMAIN.get(), in);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level.isClientSide) {
         if (this.tickCount % 20 == 0) {
            if (!(this.level.getBlockState(this.blockPosition()).getBlock() instanceof BlockGore) || this.parasite == null) {
                this.remove();
            }

            if (!this.getActive() && SRPConfigSystems.disloGiveBodies && SRPSaveData.get(this.level).getCurrentCode(SRPSaveData.getDimId(this.level), 20) >= 1) {
               this.setPlus(SRPConfigMobs.canraadaptedremainplus);
               this.setHealth(SRPConfigMobs.canraadaptedremainhealth);
            }
            }

            if (this.active) {
                this.count += this.plus;
                if (this.count > this.goal) {
               List<Entity> serverList = this.level.field_72996_f;
               int count = 0;

               for(int x = 0; x < serverList.size(); ++x) {
                  if (serverList.get(x) instanceof EntityParasiteBase) {
                     ++count;
                  }

                  if (count > SRPConfig.worldMobCap) {
                     this.count = 0;
                     return;
                  }
               }
                  return;
               }

               if (!out.level.noCollision(out, out.getBoundingBox()).isEmpty()) {
                  out.remove();
                    EntityType<?> paraType = ForgeRegistries.ENTITIES.getValue(new ResourceLocation(this.parasite));
                    Entity created = paraType != null ? paraType.create(this.level) : null;
                    if (!(created instanceof EntityParasiteBase)) {
                        return;
                    }

                    EntityParasiteBase out = (EntityParasiteBase) created;
                    out.copyPosition(this);
                    if (this.level instanceof IServerWorld) {
                        out.finalizeSpawn((IServerWorld) this.level, this.level.getCurrentDifficultyAt(out.blockPosition()), SpawnReason.CONVERSION, (ILivingEntityData) null, (CompoundNBT) null);
                    }
                    out.setSkin(this.skin);
                    out.setHealth(out.getMaxHealth() * this.health);
               this.level.playSound((PlayerEntity)null, this.blockPosition(), SRPSounds.RESURRECT.get(), SoundCategory.HOSTILE, 1.0F, 1.0F);
                    this.level.addFreshEntity(out);
                    out.particleStatus((byte) 7);
                    out.addEffect(new EffectInstance(SRPPotions.DEBAR_E.get(), 400, 0, false, false));
                    this.level.setBlockAndUpdate(this.blockPosition(), Blocks.AIR.defaultBlockState());
                    this.remove();
                }

                if (this.count % 10 == 0) {
                    this.level.broadcastEntityEvent(this, (byte) 18);
                }
            }
        }
    }

    @Override
    public float getEyeHeight(Pose poseIn) {
        return this.getBbHeight();
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    public void setParasite(String in) {
        this.parasite = in;
    }

    public void setGoal(int g) {
        this.goal = g;
    }

    public void setPlus(int p) {
        if (p > this.plus) {
            this.plus = p;
            this.active = true;
        }
    }

    public void setSkin(byte in) {
        this.skin = in;
    }

    public void setHealth(float in) {
        if (!(this.health >= in)) {
            this.health = in;
        }
    }

    public boolean getActive() {
        return this.active;
    }

    @Override
    protected void readAdditionalSaveData(CompoundNBT compound) {
        if (compound.contains("parasiteparasite", 8)) {
            this.parasite = compound.getString("parasiteparasite");
        }
        if (compound.contains("parasiteactive", 99)) {
            this.active = compound.getBoolean("parasiteactive");
        }
        if (compound.contains("parasitepoint", 99)) {
            this.count = compound.getInt("parasitepoint");
        }
        if (compound.contains("parasiteplus", 99)) {
            this.plus = compound.getInt("parasiteplus");
        }
        if (compound.contains("parasitegoal", 99)) {
            this.goal = compound.getInt("parasitegoal");
        }
        if (compound.contains("parasiteskin", 99)) {
            this.skin = compound.getByte("parasiteskin");
        }
        if (compound.contains("parasitehealth", 99)) {
            this.health = compound.getFloat("parasitehealth");
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundNBT compound) {
        if (this.parasite != null) {
            compound.putString("parasiteparasite", this.parasite);
        }
        compound.putBoolean("parasiteactive", this.active);
        compound.putInt("parasitepoint", this.count);
        compound.putInt("parasiteplus", this.plus);
        compound.putInt("parasitegoal", this.goal);
        compound.putByte("parasiteskin", this.skin);
        compound.putFloat("parasitehealth", this.health);
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == 18) {
            for (int i = 0; 1 >= i; ++i) {
                this.spawnParticles(SRPEnumParticle.BIOMASS, 0, 0, 0);
            }
        } else {
            super.handleEntityEvent(id);
        }
    }

    @OnlyIn(Dist.CLIENT)
    public void spawnParticles(SRPEnumParticle particleType, int r, int g, int b) {
        double d0 = this.random.nextGaussian() * 0.02D;
        double d1 = this.random.nextGaussian() * 0.02D;
        double d2 = this.random.nextGaussian() * 0.02D;
        ParticleSpawner.spawnParticle(
                particleType,
                this.getX() + (double) (this.random.nextFloat() * this.getBbWidth() * 2.0F) - (double) this.getBbWidth(),
                this.getY() + 0.5D + (double) (this.random.nextFloat() * (this.getBbHeight() + 0.5F)),
                this.getZ() + (double) (this.random.nextFloat() * this.getBbWidth() * 2.0F) - (double) this.getBbWidth(),
                d0, d1, d2, r, g, b
        );
    }

    @Override
    protected void defineSynchedData() {
    }

    @Override
    public IPacket<?> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }
}