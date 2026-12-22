package com.example.scapeandrunparasites.entity.ai.misc;

import com.example.scapeandrunparasites.SRPMain;
import com.example.scapeandrunparasites.block.BlockGore;
import com.example.scapeandrunparasites.client.particle.SRPEnumParticle;
import com.example.scapeandrunparasites.entity.EntityRemain;
import com.example.scapeandrunparasites.entity.ai.EntityAIInfectedSearch;
import com.example.scapeandrunparasites.entity.ai.EntityAINearestAttackableTargetStatus;
import com.example.scapeandrunparasites.entity.projectile.EntityGore;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPItems;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.network.SRPPacketParticle;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.world.SRPSaveData;
import java.util.List;
import java.util.function.Predicate;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.BushBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.merchant.villager.VillagerEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.WaterMobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.Item;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Hand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fml.network.PacketDistributor;
import net.minecraftforge.registries.ForgeRegistries;

public abstract class EntityPInfected extends EntityParasiteBase implements EntityCanSpawn {
    private String host;
    private int check;
    private int timer;
    protected boolean thisMelting;

   public EntityPInfected(EntityType<? extends EntityPInfected> type, World worldIn) {
      super(type, worldIn);
      this.targetSelector.addGoal(4, new EntityAINearestAttackableTargetStatus(this, PlayerEntity.class, 0, true, false, (Predicate)null, SRPConfig.infectedSneakPen, SRPConfig.infectedInviPen));
      if (SRPConfig.mobattacking) {
         this.targetSelector.addGoal(4, new EntityAINearestAttackableTargetStatus(this, MobEntity.class, 0, true, false, new Predicate<MobEntity>() {
            public boolean apply(@Nullable MobEntity entity) {
               return !(entity instanceof WaterMobEntity) && !(entity instanceof AnimalEntity) && !(entity instanceof VillagerEntity) && !ParasiteEventEntity.checkEntity(entity, SRPConfig.mobattackingBlackList, SRPConfig.mobattackingBlackListWhite);
            }
         }, SRPConfig.infectedSneakPen, SRPConfig.infectedInviPen));
      }

      this.xpReward = SRPAttributes.XP_INFECTED;
      this.damageCap = SRPConfig.infectedCap;
      this.canD = SRPConfig.infecteddespawn;
      this.MiniDamage = SRPConfig.infectedMinDamage;
      this.oneMindDeathValue = SRPConfig.infectedOneMindDeathV;
      this.foodSteal = 0.1F;
      this.cothSpread = SRPConfigSystems.cothInfected;
      this.check = 0;
      this.timer = 0;
      this.host = "";
      this.valueEvDeath = SRPConfig.infectedLoosingEPValue;
      this.thisMelting = false;
      this.setScentHPMultiplier(2.5F);
   }

    @Override
    public int getIDSpawn() {
        return this.getParasiteIDRegister();
    }

    @Override
    public void aiStep() {
        super.aiStep();
      if (this.srpTicks == 5 && !this.level.isClientSide) {
            if (ParasiteEventEntity.canSpawnNext) {
            if (this.killcount > SRPConfig.primitiveKills && this.getLevelCreated() >= SRPConfigSystems.deveMergeUse && this.thisMelting) {
               this.goalSelector.addGoal(3, new EntityAIInfectedSearch(this, 1.1));
                    this.killcount = 0.0D;
                }

                if (this.killcount > SRPConfig.feralKills) {
               EntityPFeral out = this.getFeral(this.level);
                    if (out != null) {
                        ParasiteEventEntity.spawnNext(this, out, true, false);
                        return;
                    }
                }
            }

            if (this.host.length() != 0) {
                if (this.check == 0) {
                    EntityType<?> hostType = ForgeRegistries.ENTITIES.getValue(new ResourceLocation(this.host));
                    Entity entityout = hostType != null ? hostType.create(this.level) : null;
                    if (entityout instanceof LivingEntity && !(entityout instanceof MonsterEntity) && SRPConfig.infectedAssimilation) {
                        this.check = 2;
                        this.level.broadcastEntityEvent(this, (byte) 14);
                    } else {
                        this.check = 1;
                        this.level.broadcastEntityEvent(this, (byte) 15);
                    }
                }

                ++this.timer;
            if (this.check >= 2 && this.timer > 5) {
                    if (SRPConfigSystems.useEvolution) {
                        if (SRPConfigSystems.evolutionAssimilatedDehiding > this.phaseCreated) {
                            this.transform();
                        }
                    } else {
                        this.transform();
                    }
                }
            }

            this.InfectNearby(this, SRPConfigSystems.cothAura);
        }

        if (this.check >= 3 && this.level.isClientSide) {
            this.spawnParticles(SRPEnumParticle.GSPLASH, 0, 0, 0);
        }
    }

    @Override
    public void setTarget(@Nullable LivingEntity entitylivingbaseIn) {
        super.setTarget(entitylivingbaseIn);
        this.check = 0;
        this.level.broadcastEntityEvent(this, (byte) 17);
    }

   protected void fearPlayer(LivingEntity player) {
   }

   protected void fearPlayer(LivingEntity player, float damageDealt) {
      if (player != null && !player.level.isClientSide) {
         if (!(damageDealt <= 8.0F)) {
            int level = 1 + Math.max(0, (int)Math.floor((double)((damageDealt - 8.0F) / 4.0F)));
            int cap = 3;
            level = Math.min(level, cap);
            int duration = 300 + 40 * (level - 1);
            duration = MathHelper.clamp(duration, 200, 500);
            int amplifier = level - 1;
            player.addEffect(new EffectInstance(SRPPotions.FEAR_E.get(), duration, amplifier, false, true));
         }
      }
   }

    private void transform() {
        if (this.getTarget() == null && !this.hasEffect(SRPPotions.EPEL_E.get())) {
         AxisAlignedBB axisalignedbb = (new AxisAlignedBB(this.getX(), this.getY(), this.getZ(), this.getX() + (double)1.0F, this.getY() + (double)1.0F, this.getZ() + (double)1.0F)).inflate((double)10.0F, (double)5.0F, (double)10.0F);
            List<LivingEntity> moblist = this.level.getEntitiesOfClass(LivingEntity.class, axisalignedbb);
            boolean flag = true;

            for (LivingEntity mob : moblist) {
                if (mob != this && !(mob instanceof EntityParasiteBase)) {
                    if (mob instanceof PlayerEntity) {
                        PlayerEntity player = (PlayerEntity) mob;
                        if (player.isCreative()) {
                            continue;
                        }
                    }

                    CompoundNBT tags = mob.getPersistentData();
                    if (!tags.contains("srpcothimmunity") || tags.getInt("srpcothimmunity") == 0) {
                        flag = false;
                        this.check = 2;
                        this.timer = 0;
                        this.level.broadcastEntityEvent(this, (byte) 14);
                        break;
                    }
                }
            }

            if (flag) {
                ++this.check;
                this.level.broadcastEntityEvent(this, (byte) 16);
                this.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 60, 3, false, false));
                SRPMain.NETWORK.send(PacketDistributor.ALL.noArg(), new SRPPacketParticle(this.getX(), this.getY(), this.getZ(), this.getBbWidth(), this.getBbHeight(), (byte) 1));
            if (this.timer < 8) {
                    return;
                }

                EntityType<?> hostType = ForgeRegistries.ENTITIES.getValue(new ResourceLocation(this.host));
                Entity created = hostType != null ? hostType.create(this.level) : null;
                if (created instanceof LivingEntity) {
                    LivingEntity entityout = (LivingEntity) created;
                    entityout.copyPosition(this);
                    this.particleStatus((byte) 7);
                    this.remove();
                    if (this.hasCustomName()) {
                        entityout.setCustomName(this.getCustomName());
                        entityout.setCustomNameVisible(this.isCustomNameVisible());
                    }

                    entityout.addEffect(new EffectInstance(SRPPotions.COTH_E.get(), 3600, 2, false, false));
                    this.level.addFreshEntity(entityout);
                    this.level.levelEvent((PlayerEntity) null, 1026, entityout.blockPosition(), 0);
                }
            }
        } else {
         this.timer = -1;
        }
    }

   public boolean doHurtTarget(@Nonnull Entity entityIn) {
      if (entityIn instanceof LivingEntity) {
         LivingEntity target = (LivingEntity)entityIn;
         float before = target.getHealth();
         boolean hit = super.doHurtTarget(entityIn);
         if (hit && !this.level.isClientSide) {
            float dealt = Math.max(0.0F, before - target.getHealth());
            if (dealt > 0.0F) {
               this.fearPlayer(target, dealt);
            }
         }

         return hit;
      } else {
         return super.doHurtTarget(entityIn);
      }
   }

   public boolean hurt(@Nonnull DamageSource source, float amount) {
      this.timer = -200;
      return super.hurt(source, amount);
   }

   protected void attackEntityFromEffects(int range, int count) {
      this.particleStatus((byte)51);
      double i1 = (double)MathHelper.floor(this.getY() + 0.1);
      double l1 = this.getX();
      double i2 = this.getZ();
      int counttt = 0;

      for(int k2 = -1 * range; k2 <= 1 * range && SRPConfig.paraGore; ++k2) {
         for(int l2 = -1 * range; l2 <= 1 * range; ++l2) {
            double i3 = l1 + (double)k2;
            double l = i2 + (double)l2;
            BlockPos blockpos = new BlockPos(i3, i1, l);
            Block block = this.level.getBlockState(blockpos).getBlock();
            Block blockDown = this.level.getBlockState(blockpos.below()).getBlock();
            if (block == Blocks.AIR && blockDown != Blocks.AIR && this.level.getBlockState(blockpos.below()).isSolidRender() && blockDown != SRPBlocks.InfestedStain.get() && this.level.random.nextInt(4) == 0) {
               this.level.setBlock(blockpos, SRPBlocks.goreSim.get().defaultBlockState().setValue(BlockGore.VARIANT, BlockGore.EnumType.FLAT));
               ++counttt;
               if (counttt >= count) {
                  return;
               }
            }
         }
      }

   }

   protected void attackEntityFromCap(int go) {
      for(int i = 0; i < go && SRPConfig.paraGore; ++i) {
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
         double d7 = 0.8 / (d6 / (double)4.0F + 0.1);
         d7 *= (double)(this.level.random.nextFloat() * this.level.random.nextFloat() + 0.3F);
         d3 *= d7;
         d4 = d4 * d7 * (double)2.0F;
         d5 *= d7;
         EntityGore bomb = new EntityGore(this.level);
         bomb.setType((byte)1);
         bomb.copyPosition(this);
         bomb.setMotion(d3, d4, d5, 0.2, 0.8);
         this.level.addFreshEntity(bomb);
      }

   }

   public void killed(LivingEntity entityLivingIn) {
      super.killed(entityLivingIn);
      this.particleStatus((byte)5);
      if (!this.level.isClientSide && this.killcount > SRPConfig.primitiveKills && this.getLevelCreated() >= SRPConfigSystems.deveMergeUse && this.thisMelting) {
         this.goalSelector.addGoal(3, new EntityAIInfectedSearch(this, 1.1));
         this.killcount = (double)0.0F;
      }

   }

   private void InfectNearby(LivingEntity entity, int range) {
      if (SRPConfigSystems.cothAura != 0) {
         AxisAlignedBB axisalignedbb = (new AxisAlignedBB(entity.getX(), entity.getY(), entity.getZ(), entity.getX() + (double)1.0F, entity.getY() + (double)1.0F, entity.getZ() + (double)1.0F)).inflate((double)range);

         for(LivingEntity mob : entity.level.getEntitiesOfClass(LivingEntity.class, axisalignedbb)) {
            if (mob != entity && !mob.hasEffect(SRPPotions.COTH_E.get()) && !mob.hasEffect(SRPPotions.EPEL_E.get())) {
               mob.addEffect(new EffectInstance(SRPPotions.COTH_E.get(), 4800, 0, false, false));
            }
         }

      }
   }
    public void setHost(String mobname) {
        this.host = mobname;
    }
    public String getHost() {
        return this.host;
    }
    @Override
    protected ActionResultType mobInteract(PlayerEntity player, Hand hand) {
        Item wea = player.getItemBySlot(EquipmentSlotType.MAINHAND).getItem();
        if (wea == SRPItems.itemAssimilate.get() && this.host.length() != 0 && hand == Hand.MAIN_HAND) {
            this.level.broadcastEntityEvent(this, (byte) 16);
            this.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 60, 3, false, false));
            SRPMain.NETWORK.send(PacketDistributor.ALL.noArg(), new SRPPacketParticle(this.getX(), this.getY(), this.getZ(), this.getBbWidth(), this.getBbHeight(), (byte) 1));
            EntityType<?> hostType = ForgeRegistries.ENTITIES.getValue(new ResourceLocation(this.host));
            Entity created = hostType != null ? hostType.create(this.level) : null;
            if (created instanceof LivingEntity) {
                LivingEntity entityout = (LivingEntity) created;
                entityout.copyPosition(this);
                this.particleStatus((byte) 7);
                this.remove();
                if (this.hasCustomName()) {
                    entityout.setCustomName(this.getCustomName());
                    entityout.setCustomNameVisible(this.isCustomNameVisible());
                }
                entityout.addEffect(new EffectInstance(SRPPotions.COTH_E.get(), 3600, 2, false, false));
                this.level.addFreshEntity(entityout);
                this.level.levelEvent((PlayerEntity) null, 1026, entityout.blockPosition(), 0);
            }
            return ActionResultType.SUCCESS;
        } else {
            return super.mobInteract(player, hand);
        }
    }

   public EntityPFeral getFeral(World in) {
      return null;
   }

   public int canSpawnByIDData() {
      return 0;
   }

   protected boolean onDeathDislo(DamageSource cause) {
      if (!SRPConfigSystems.disloDeathHighVerions) {
         return false;
      } else {
         int goo = SRPSaveData.get(this.level).getCurrentCode(SRPSaveData.getDimId(this.level), 10);
         if (goo != 0 && this.level.random.nextDouble() < SRPConfigSystems.disloDeathHighVerionsChance) {
            EntityParasiteBase halo = ParasiteEventEntity.getRandomPrimitive(this.level);
            if (goo >= SRPConfigSystems.disloDeathHighVerionsValue1) {
               halo = ParasiteEventEntity.getRandomAdapted(this.level);
            }

            if (goo >= SRPConfigSystems.disloDeathHighVerionsValue2) {
               halo = ParasiteEventEntity.getRandomPure(this.level);
            }

            halo.copyPosition(this);
            halo.finalizeSpawn(this.level.finalizeSpawn(new BlockPos(this)), (ILivingEntityData)null);
            this.level.addFreshEntity(halo);
            this.level.levelEvent((PlayerEntity)null, 1026, new BlockPos(halo), 0);
            halo.particleStatus((byte)7);
            halo.addEffect(new EffectInstance(SRPPotions.EPEL_E.get(), 600, 0, false, false));
         }

         return super.onDeathDislo(cause);
      }
   }

   protected void spawnGore() {
      this.attackEntityFromEffects(2, 100);
      if (this.level.getBlockState(this.blockPosition().below()).isSolidRender() && (this.level.getBlockState(this.blockPosition()).getBlock() instanceof BushBlock || this.level.getBlockState(this.blockPosition()).getBlock() == Blocks.AIR)) {
         this.level.setBlock(this.blockPosition(), SRPBlocks.goreSim.get().defaultBlockState().setValue(BlockGore.VARIANT, BlockGore.EnumType.BIG));
         EntityRemain nnn = new EntityRemain(this.level);
         nnn.moveTo((double)this.blockPosition().getX() + (double)0.5F, (double)this.blockPosition().getY(), (double)this.blockPosition().getZ() + (double)0.5F, 0.0F, 0.0F);
         nnn.setParasite(EntityList.getType(this).toString());
         nnn.setSkin((byte)this.getSkin());
         nnn.setGoal(20 * SRPConfig.infectedRemainValue);
         this.level.addFreshEntity(nnn);
      }

      this.attackEntityFromCap(3);
   }
    @OnlyIn(Dist.CLIENT)
    public void spawnEffectsGore() {
        for (int i = 0; 100 >= i; ++i) {
            if (i % 5 == 0) {
                this.spawnParticlesGore(SRPEnumParticle.GSPLASH, 0, -1, -1);
            }
        }
        for (int i = 0; 20 >= i; ++i) {
            if (i % 5 == 0) {
                this.spawnParticles(SRPEnumParticle.GCLOUD, 127, 0, 0);
            }
            if (i % 5 == 0) {
                this.spawnParticles(SRPEnumParticle.GSPLASH, 0, -1, -1);
            }
        }
    }
    @Override
    public void addAdditionalSaveData(CompoundNBT compound) {
        super.addAdditionalSaveData(compound);
        compound.putString("parasitehost", this.host);
    }
    @Override
    public void readAdditionalSaveData(CompoundNBT compound) {
        super.readAdditionalSaveData(compound);
        if (compound.contains("parasitehost", 8)) {
            this.setHost(compound.getString("parasitehost"));
        }
    }
    @OnlyIn(Dist.CLIENT)
    @Override
    public void handleEntityEvent(byte id) {
        if (id == 14) {
            this.check = 2;
        } else if (id == 15) {
            this.check = 1;
        } else if (id == 16) {
            ++this.check;
        } else if (id == 17) {
            this.check = 0;
        } else {
            super.handleEntityEvent(id);
        }
    }
}