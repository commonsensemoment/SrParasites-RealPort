package com.example.scapeandrunparasites.entity.ai.misc;

import com.example.scapeandrunparasites.entity.EntityOrbScary;
import com.example.scapeandrunparasites.entity.ai.EntityAIBlockLight;
import com.example.scapeandrunparasites.entity.monster.crude.EntityCruxB;
import com.example.scapeandrunparasites.init.SRPItems;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.world.SRPSaveData;
import java.util.ArrayList;
import java.util.Objects;
import javax.annotation.Nonnull;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.entity.item.ExperienceOrbEntity;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.CooldownTracker;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Hand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.World;
import net.minecraftforge.event.ForgeEventFactory;

public abstract class EntityPMalleable extends EntityParasiteBase {
   protected static final DataParameter<Byte> HIT;
    private ArrayList<String> resistanceS = new ArrayList<>();
    private ArrayList<Integer> resistanceI = new ArrayList<>();
    protected int newDamageCooldown = 0;
    protected float pointReduction = 0.1F;
    protected int pointCap = 10;
    protected int DamageTypeCap = 5;
    protected double chanceLearn = 0.5D;
    protected double chanceLearnFire = 0.0D;
    private int onFireA;
    private int onProj;
    protected float adaptationCap = 1.0F;
    protected float regen = 0.0F;
    protected int regenEff = 1;
    protected int regenUse = 1;
    private int stun;
    public boolean colonySpawned;
    protected int fuseOrb;
    protected int orbStartTimer;
    protected int orbItemCool;
   protected int orbVersionCooldown;
   protected float damageAmountReduced;
   protected boolean geneAdaptation = true;
   protected boolean geneBlocksearch = true;
   protected boolean geneResidue = true;
   protected boolean geneOrbbox = true;
   protected int limitOrb;
    protected int borderOrb;
   protected boolean skillOrb;

   public EntityPMalleable(EntityType<? extends EntityPMalleable> type, World worldIn) {
      super(type, worldIn);
      this.foodRott = (double)0.0F;
      this.foodRootNumber = 1;
      if (SRPConfig.canTargetBlock) {
         this.goalSelector.addGoal(7, new EntityAIBlockLight(this, 20, 5));
      }

      this.setScentHPMultiplier(2.5F);
   }

   public void die(DamageSource cause) {
      super.die(cause);
      if (!this.level.isClientSide) {
         ParasiteEventEntity.checkColony(this.level, cause, this);
         if (this.level.random.nextInt(3) == 0 && this.isOnFire() && this.canModRender == 1) {
            this.madeRng = 0;
            this.level.broadcastEntityEvent(this, (byte)40);
         }
      }

   }

   protected void selfExplode() {
      super.selfExplode();
      if (!this.level.isClientSide && this.isOnFire()) {
         EntityCruxB lol = new EntityCruxB(this.level);
         lol.copyPosition(this);
         this.level.addFreshEntity(lol);
      }

   }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(HIT, (byte) 0);
    }

   public boolean getGeneMod(int id) {
      switch (id) {
         case 6:
            return this.geneAdaptation;
         case 7:
            return this.geneBlocksearch;
         case 8:
            return this.geneResidue;
         case 9:
            return this.geneOrbbox;
         default:
            return super.getGeneMod(id);
      }
   }

   public void applyGene(boolean[] kool, float[] goon) {
      if (SRPConfigSystems.generationUse) {
         this.geneMindam = kool[0];
         this.geneDamcap = kool[1];
         this.geneLookwall = kool[2];
         this.geneSprinting = kool[3];
         this.geneWaterleap = kool[4];
         this.geneSpecialmove = kool[5];
         this.geneAdaptation = kool[6];
         this.geneBlocksearch = kool[7];
         this.geneResidue = kool[8];
         this.geneOrbbox = kool[9];
         this.genePoisonHealing = goon[0];
         this.geneMobHealing = goon[1];
         this.geneAttackSpeed = goon[2];
      }
   }

   public void aiStep() {
      super.aiStep();
      if (!this.level.isClientSide) {
         if (this.srpTicks == 10) {
            if (this.hasEffect(SRPPotions.RES_E.get())) {
               this.removeAllResistance(1);
            }

            if (this.orbVersionCooldown > 0) {
               --this.orbVersionCooldown;
            }

            if (!this.removed && this.getHealth() > 0.0F && !this.isOnFire() && this.regen > 0.0F && this.killcount > (double)1.0F && this.getHealth() < this.getMaxHealth()) {
               this.setHealth(this.getHealth() + this.regen);
               --this.regenUse;
               if (this.regenUse <= 0) {
                  --this.killcount;
                  this.regenUse = this.regenEff;
               }
            }
         }

         if (this.onFireA > 0) {
            --this.onFireA;
         }

         if (this.onProj > 0) {
            --this.onProj;
         }

         if (this.newDamageCooldown > 0) {
            --this.newDamageCooldown;
         }

         if (this.stun >= 0 && --this.stun < 0 && this.getParasiteStatus() == 25) {
            this.setParasiteStatus(0);
         }
      }

   }

   public boolean hurt(@Nonnull DamageSource source, float amount) {
      if (this.level.isClientSide) {
         return false;
      } else {
         this.entityData.set(HIT, (byte)0);
         if (SRPConfigSystems.useOneMind && source.getEntity() instanceof LivingEntity && ParasiteEventEntity.alertOthers(this, (LivingEntity)source.getEntity(), this.level, 7)) {
            SRPPotions.applySense(this, 400, this.distanceToSqr(source.getEntity()), SRPConfigSystems.oneMinRangeCap);
         }

         if (source == DamageSource.MAGIC && this.hasEffect(Effects.POISON) && amount == 1.0F) {
            this.heal(this.genePoisonHealing);
            return false;
         } else if (source != DamageSource.OUT_OF_WORLD && source != DamageSource.IN_WALL) {
            if ((source == DamageSource.IN_FIRE || source == DamageSource.ON_FIRE) && this.random.nextDouble() < this.chanceLearnFire) {
               this.onFireA = SRPConfig.fireTickWindow;
            }

            Entity immediate = source.getEntity();
            Entity trueSrc = source.getEntity();
            float times;
            if (immediate instanceof LivingEntity) {
               if (immediate instanceof PlayerEntity) {
                  ItemStack stack = ((PlayerEntity)immediate).getItemBySlot(EquipmentSlotType.MAINHAND);
                  times = !stack.isEmpty() && stack.getItem().getRegistryName() != null ? (float)this.hasResistance(stack.getItem().getRegistryName().toString(), (byte)1) : (float)this.hasResistance(source.getMsgId(), (byte)2);
               } else {
                  ResourceLocation key = EntityList.getType(immediate);
                  times = key == null ? (float)this.hasResistance(source.getMsgId(), (byte)2) : (float)this.hasResistance(key.toString(), (byte)0);
               }
            } else if (trueSrc instanceof LivingEntity) {
               if (trueSrc instanceof PlayerEntity) {
                  ItemStack stack = ((PlayerEntity)trueSrc).getItemBySlot(EquipmentSlotType.MAINHAND);
                  times = !stack.isEmpty() && stack.getItem().getRegistryName() != null ? (float)this.hasResistance(stack.getItem().getRegistryName().toString(), (byte)1) : (float)this.hasResistance(source.getMsgId(), (byte)2);
               } else {
                  ResourceLocation key = EntityList.getType(trueSrc);
                  times = key == null ? (float)this.hasResistance(source.getMsgId(), (byte)2) : (float)this.hasResistance(key.toString(), (byte)0);
               }
            } else {
               times = (float)this.hasResistance(source.getMsgId(), (byte)2);
            }

            float bonus = times * this.pointReduction * amount;
            float amountTwo = amount;
            amount = Math.max(amount - bonus * this.adaptationCap, 0.0F);
            this.damageAmountReduced = amountTwo - amount;
            if (bonus != 0.0F && amount != 0.0F) {
               this.particleStatus((byte)9);
               this.particleStatus((byte)9);
            }

            if (amount == 0.0F) {
               this.particleStatus((byte)9);
               this.particleStatus((byte)9);
            }

            boolean flag = super.hurt(source, amount);
            SoundEvent sound = SRPSounds.MOBSILENCE.get();
            if (flag) {
               switch (this.getHitStatus()) {
                  case 1:
                     sound = SRPSounds.ADAPTATION_P.get();
                     break;
                  case 2:
                     sound = SRPSounds.ADAPTATION_F.get();
                     break;
                  case 3:
                     sound = SRPSounds.CYST_EATING.get();
               }
            }

            if (sound.equals(SRPSounds.MOBSILENCE.get())) {
               this.playSound(sound, this.getSoundVolume(), (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
            }

            return flag;
         } else {
            return super.hurt(source, amount);
         }
      }
   }

   protected boolean mobInteract(PlayerEntity player, Hand hand) {
      if (hand == Hand.MAIN_HAND && !this.level.isClientSide) {
         Item wea = player.getItemBySlot(EquipmentSlotType.MAINHAND).getItem();
         if (wea != SRPItems.itembase.get()) {
            return super.mobInteract(player, hand);
         } else {
            StringBuilder out = new StringBuilder("Current adaptation for " + Objects.requireNonNull(EntityList.getType(this)) + " (Damage type, points): ");

            for(int i = 0; i < this.resistanceS.size(); ++i) {
               out.append("[").append((String)this.resistanceS.get(i)).append(", ").append(this.resistanceI.get(i)).append("] ");
            }

            player.sendFailure(new StringTextComponent(out.toString()));
            return true;
         }
      } else {
         return super.mobInteract(player, hand);
      }
   }

   public boolean doHurtTarget(@Nonnull Entity entityIn) {
      return this.borderOrb > 0 ? false : super.doHurtTarget(entityIn);
   }

    public boolean attackEntityAsMobFood(Entity target, boolean hit) {
        if (this.random.nextDouble() >= this.foodRott && hit) return false;
        if (!(target instanceof PlayerEntity) || this.foodRootNumber <= 0) return false;

        PlayerEntity player = (PlayerEntity) target;
        if (player.abilities.invulnerable) return false;

        for (int i = 0; i < player.inventory.items.size(); ++i) {
            ItemStack invStack = player.inventory.items.get(i);
            if (!invStack.isEmpty() && invStack.isEdible()) {
                int amm = this.random.nextInt(this.foodRootNumber) + 1;
                invStack.shrink(amm);
                ItemStack stack = new ItemStack(SRPItems.infected_drop.get(), amm);
                ItemEntity entityitem = new ItemEntity(this.level, target.getX(), target.getY(), target.getZ(), stack);
                entityitem.setDefaultPickUpDelay();
                this.level.addFreshEntity(entityitem);
                return true;
            }
        }
        ItemStack offhand = player.getOffhandItem();
        if (!offhand.isEmpty() && offhand.isEdible()) {
            int amm = this.random.nextInt(this.foodRootNumber) + 1;
            offhand.shrink(amm);
            ItemStack stack = new ItemStack(SRPItems.infected_drop.get(), amm);
            ItemEntity entityitem = new ItemEntity(this.level, target.getX(), target.getY(), target.getZ(), stack);
            entityitem.setDefaultPickUpDelay();
            this.level.addFreshEntity(entityitem);
            return true;
        }
        return false;
    }

   protected int hasResistance(String damage, byte type) {
      if (!this.geneAdaptation) {
         return 0;
      } else if (!this.hasEffect(SRPPotions.RES_E.get()) && !this.dead) {
         if (this.checkList(damage, type)) {
            return 0;
         } else if (this.DamageTypeCap <= 0) {
            return 0;
         } else {
            if (this.random.nextDouble() < this.getChanceLearn()) {
               this.addResistance(damage);
            }

            for(int i = 0; i < this.resistanceS.size(); ++i) {
               if (((String)this.resistanceS.get(i)).equals(damage)) {
                  int dama = (Integer)this.resistanceI.get(i);
                  this.entityData.set(HIT, dama <= this.pointCap ? 1 : 2);
                  return Math.min(dama, this.pointCap);
               }
            }

            return 0;
         }
      } else {
         return 0;
      }
   }

   private double getChanceLearn() {
      double bonus = (double)0.0F;
      if (SRPConfig.adaptationDimStrong.length > 0) {
         for(int i = 0; i < SRPConfig.adaptationDimStrong.length; ++i) {
            String[] here = SRPConfigSystems.evolutionDimStart[i].split(";");
            int dim = Integer.parseInt(here[0]);
            double b = Double.parseDouble(here[1]);
            if (dim == SRPSaveData.getDimId(this.level)) {
               bonus = b;
               break;
            }
         }
      }

      return this.chanceLearn + this.chanceLearn * bonus;
   }
    public void addResistance(String damage) {
        if (this.onFireA > 0 || this.newDamageCooldown > 0) return;
        for (int i = 0; i < this.resistanceS.size(); ++i) {
            if (this.resistanceS.get(i).equals(damage)) {
                int next = this.resistanceI.get(i) + 1;
                this.resistanceI.set(i, next);
                if (next <= this.pointCap) {
                    this.particleStatus((byte) 5);
                    this.particleStatus((byte) 5);
                }
                this.newDamageCooldown = SRPConfig.adaptationNewDamageCooldon;
                return;
            }
        }
        if (this.resistanceS.size() >= this.DamageTypeCap) return;
        this.resistanceS.add(damage);
        this.resistanceI.add(1);
        this.particleStatus((byte) 5);
        this.particleStatus((byte) 5);
        this.newDamageCooldown = SRPConfig.adaptationNewDamageCooldon;
    }
    public void removeAllResistance(int value) {
        for (int i = this.resistanceS.size() - 1; i >= 0; --i) {
            int next = this.resistanceI.get(i) - value;
            if (next <= 0) {
            this.removeResistance(i);
            --i;
            } else {
                this.resistanceI.set(i, next);
            }
        }
    }
    public ArrayList getResistanceS() { return this.resistanceS; }
    public ArrayList getResistanceI() { return this.resistanceI; }
    public void copyResistancesFrom(EntityPMalleable in) {
        this.resistanceS = new ArrayList<>(in.getResistanceS());
        this.resistanceI = new ArrayList<>(in.getResistanceI());
    }
    public void increaseAllResistances() {
      this.resistanceI.replaceAll((integer) -> integer + 1);
        }
    public void cutResistances(int in) {
        if (this.DamageTypeCap <= 0) return;
        this.stun += 40;
        this.addEffect(new EffectInstance(Effects.MOVEMENT_SLOWDOWN, 40, 100, false, false));
        this.setParasiteStatus(25);
        this.playSound(SRPSounds.TENDRIL.get(), 3.0F, 1.0F);
        if (SRPConfigSystems.rageEnable) {
            this.addEffect(new EffectInstance(SRPPotions.RAGE_E.get(), 200, 1, false, false));
        }
        SRPPotions.applyStackPotion(SRPPotions.BLEED_E.get(), this, 100, 0);
        if (in % 2 != 0) ++in;
        this.DamageTypeCap -= in;
        if (this.resistanceI.size() != this.resistanceS.size()) {
            this.resistanceI = new ArrayList<>();
            this.resistanceS = new ArrayList<>();
                  this.removeResistance(0);
        } else {
            int size = this.resistanceS.size() - in;
            if (size <= 0) {
                this.resistanceI = new ArrayList<>();
                this.resistanceS = new ArrayList<>();
            } else {
                while (in > 0 && !this.resistanceI.isEmpty()) {
                    --in;
                }
            }
        }
    }

   public void removeResistance(int index) {
      this.resistanceI.remove(index);
      this.resistanceS.remove(index);
   }
    public void increaseDamageCap(int in) {
        this.DamageTypeCap += in;
    }
    private boolean checkList(String damage, byte type) {
        switch (type) {
            case 0:
                if (ParasiteEventEntity.checkName(damage, SRPConfig.damageTypeBlackListMob, SRPConfig.damageTypeBlackListWhite)) return true;
            case 1:
                if (ParasiteEventEntity.checkName(damage, SRPConfig.damageTypeBlackListItem, SRPConfig.damageTypeBlackListWhite)) return true;
            case 2:
                if (ParasiteEventEntity.checkName(damage, SRPConfig.damageTypeBlackListElse, SRPConfig.damageTypeBlackListWhite)) return true;
            default:
                return false;
        }
    }
    private void outOfRange(DamageSource source) {
        if (this.getTarget() == null) {
         if (source.getEntity() != null) {
                Entity sss = source.getEntity();
                if (sss instanceof PlayerEntity) {
                    PlayerEntity pl = (PlayerEntity) sss;
                    if (pl.abilities.invulnerable || pl.isSpectator()) return;
                }
                if (this.canSee(sss) && SRPPotions.applySense(this, 600, this.distanceToSqr(sss), 50)) {
                    this.getNavigation().moveTo(sss.getX(), sss.getY(), sss.getZ(), 1.3D);
                }
            } else if (this.getNavigation().getPath() == null) {
                Vector3d vec3d = RandomPositionGenerator.getPos(this, 16, 7);
                if (vec3d != null && !this.getNavigation().moveTo(vec3d.x, vec3d.y, vec3d.z, 1.3D) && this.tickCount % 20 == 0) {
                    this.getNavigation().stop();
                    double dd0 = vec3d.x - this.getX();
                    double dd1 = vec3d.z - this.getZ();
                    float f = MathHelper.sqrt(dd0 * dd0 + dd1 * dd1);
                    if (f > 0.001F) {
                        this.setDeltaMovement(
                                this.getDeltaMovement().x * 0.2D + (dd0 / (double) f) * 0.8D,
                                0.15D,
                                this.getDeltaMovement().z * 0.2D + (dd1 / (double) f) * 0.8D
                        );
                    }
                }
            }
        }
    }
    public byte getHitStatus() { return this.entityData.get(HIT); }
    public void setOrbVersionCooldown(int in) { this.orbVersionCooldown = in; }
    public String getMostCommonDamage() {
        if (this.hasEffect(SRPPotions.RES_E.get())) return null;
        String atm = null;
        int times = 0;
        for (int i = 0; i < this.resistanceS.size(); ++i) {
            if (this.resistanceI.get(i) > times) {
                times = this.resistanceI.get(i);
                atm = this.resistanceS.get(i);
            }
        }
        return atm;
    }
    public void removeCommonDamage(String damage, int times) {
        for (int i = this.resistanceS.size() - 1; i >= 0; --i) {
            if (this.resistanceS.get(i).equals(damage)) {
                int next = this.resistanceI.get(i) - times;
                if (next <= 0) {
               this.removeResistance(i);
               --i;
                } else {
                    this.resistanceI.set(i, next);
                }
            }
        }
    }
    public boolean scaryOrbEffect(LivingEntity in, int totalMobs) {
        if (in instanceof PlayerEntity) {
            PlayerEntity player = (PlayerEntity) in;
            if (player.abilities.invulnerable) return false;
            player.causeFoodExhaustion(this.foodSteal * (float) SRPConfig.orbFoodMult);
            if (this.orbItemCool > 0) {
                CooldownTracker track = player.getCooldowns();
                for (ItemStack invStack : player.inventory.items) {
                    if (!invStack.isEmpty() && track.getCooldownPercent(invStack.getItem(), 1.0F) == 0.0F) {
                        track.addCooldown(invStack.getItem(), this.orbItemCool);
                    }
                }
            }
         this.attackEntityAsMobFood(player, false, this.foodRootNumber, this.foodRott);
        } else {
            if (in == this) return false;
         if (in instanceof EntityPCosmical && ((EntityPCosmical)in).getCloneC()) {
            }
        }
        in.addEffect(new EffectInstance(SRPPotions.COTH_E.get(), 1200, 3, false, false));
      if (!(in instanceof EntityParasiteBase)) {
         this.attackEntityAsMobMinimum(in, this.getMiniDamage() * 0.5F);
      }

      SRPPotions.applyStackPotion(Effects.POISON, in, 100, 0);
        return true;
    }
    @Override
    protected void onDeathUpdateOG() {
        ++this.deathTime;
        if (this.deathTime == 20) {
            if (!this.level.isClientSide && (this.lastHurtByPlayerTime > 0 || this.isAlwaysExperienceDropper())) {
                int i = this.getExperienceReward(this.lastHurtByPlayer);
                i = ForgeEventFactory.getExperienceDrop(this, this.lastHurtByPlayer, i);
                while (i > 0) {
                    int j = ExperienceOrbEntity.getExperienceValue(i);
                    i -= j;
                    this.level.addFreshEntity(new ExperienceOrbEntity(this.level, this.getX(), this.getY(), this.getZ(), j));
                }
            }
            this.remove();
            if (this.level.isClientSide) {
                for (int k = 0; 20 > k; ++k) {
                    this.spawnParticles(ParticleTypes.POOF);
                }
            }
        }
    }
    @Override
    public void addAdditionalSaveData(CompoundNBT compound) {
        super.addAdditionalSaveData(compound);
        compound.putBoolean("paracolony", this.colonySpawned);
        if (this.resistanceS.size() == this.resistanceI.size()) {
            ListNBT allResS = new ListNBT();
            ListNBT allResI = new ListNBT();
            for (int i = 0; i < this.resistanceS.size(); ++i) {
                CompoundNBT resT = new CompoundNBT();
                resT.putString("resistance" + i, this.resistanceS.get(i));
                allResS.add(resT);
                CompoundNBT resU = new CompoundNBT();
                resU.putInt("resistance" + i, this.resistanceI.get(i));
                allResI.add(resU);
            }
            compound.putInt("damagetypecap", this.DamageTypeCap);
            compound.put("sprresistances", allResS);
            compound.put("sprresistancei", allResI);
        }
    }
    @Override
    public void readAdditionalSaveData(CompoundNBT compound) {
        super.readAdditionalSaveData(compound);
        if (compound.contains("paracolony")) this.colonySpawned = compound.getBoolean("paracolony");
        if (compound.contains("damagetypecap")) this.DamageTypeCap = compound.getInt("damagetypecap");
        if (compound.contains("sprresistances")) {
            ListNBT allResS = compound.getList("sprresistances", 10);
            ListNBT allResI = compound.getList("sprresistancei", 10);
            if (allResS.size() == allResI.size()) {
                for (int i = 0; i < allResS.size(); ++i) {
                    this.resistanceS.add(i, allResS.getCompound(i).getString("resistance" + i));
                    this.resistanceI.add(i, allResI.getCompound(i).getInt("resistance" + i));
                }
            }
        }
    }
    @Override
    public boolean getFinished(byte attID) {
      return attID == 21 ? this.skillOrb : super.getFinished(attID);
    }
    @Override
    public void setFinished(byte attID, boolean in) {
      if (attID == 21) {
            this.skillOrb = in;
      } else {
        }
        super.setFinished(attID, in);
    }

   public void doSpecialSkill(byte id) {
      if (id == 21) {
         this.scaryOrb();
      } else {
         super.doSpecialSkill(id);
      }
   }

   private void scaryOrb() {
      if (!this.geneOrbbox) {
         this.skillOrb = true;
      } else if (this.borderOrb != -1 && (this.orbVersionCooldown <= 0 || this.borderOrb != 0)) {
         if (this.borderOrb == 0) {
            AxisAlignedBB axisalignedbb = (new AxisAlignedBB(this.getX(), this.getY(), this.getZ(), this.getX() + (double)1.0F, this.getY() + (double)1.0F, this.getZ() + (double)1.0F)).inflate((double)this.fuseOrb / (double)2.0F + (double)1.0F);

            for(EntityPMalleable mob : this.level.getEntitiesOfClass(EntityPMalleable.class, axisalignedbb)) {
               if (mob != this && mob.getParasiteType() <= this.getParasiteType()) {
                  mob.setOrbVersionCooldown(4);
               }
            }
         }

         this.setParasiteStatus(9);
         this.getNavigation().stop();
         if (this.tickCount % 20 == 0) {
            ++this.borderOrb;
            if (this.borderOrb == 1) {
               Entity ttt = new EntityOrbScary(this.level, this, this.fuseOrb, this.orbStartTimer);
               ttt.copyPosition(this);
               this.level.addFreshEntity(ttt);
               this.playSound(SRPSounds.ORB_S.get(), 1.0F, 1.0F);
            }

            if (this.borderOrb > 3) {
               this.skillOrb = true;
               this.setParasiteStatus(0);
               this.borderOrb = 0;
               this.limitOrb = 0;
            }

         }
      } else {
         this.skillOrb = true;
      }
   }
}