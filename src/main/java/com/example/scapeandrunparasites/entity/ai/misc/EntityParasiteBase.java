package com.example.scapeandrunparasites.entity.ai.misc;

import com.example.scapeandrunparasites.block.IMetaName;
import com.example.scapeandrunparasites.client.particle.ParticleSpawner;
import com.example.scapeandrunparasites.client.particle.SRPEnumParticle;
import com.example.scapeandrunparasites.entity.EntityHitbox;
import com.example.scapeandrunparasites.entity.EntityToxicCloud;
import com.example.scapeandrunparasites.entity.IHitboxedEntity;
import com.example.scapeandrunparasites.entity.ai.EntityAINearestAttackableTargetStatus;
import com.example.scapeandrunparasites.entity.ai.EntityAIParasiteFollow;
import com.example.scapeandrunparasites.entity.ai.EntityAIWanderStatus;
import com.example.scapeandrunparasites.entity.projectile.EntityGore;
import com.example.scapeandrunparasites.init.SRPBlocks;
import com.example.scapeandrunparasites.init.SRPItems;
import com.example.scapeandrunparasites.init.SRPPotions;
import com.example.scapeandrunparasites.init.SRPSounds;
import com.example.scapeandrunparasites.item.tool.WeaponToolMeleeBase;
import com.example.scapeandrunparasites.item.tool.WeaponToolRangeBase;
import com.example.scapeandrunparasites.util.ParasiteEventEntity;
import com.example.scapeandrunparasites.util.ParasiteEventWorld;
import com.example.scapeandrunparasites.util.SRPAttributes;
import com.example.scapeandrunparasites.util.config.SRPConfig;
import com.example.scapeandrunparasites.util.config.SRPConfigSystems;
import com.example.scapeandrunparasites.util.config.SRPConfigWorld;
import com.example.scapeandrunparasites.world.SRPSaveData;
import com.example.scapeandrunparasites.world.SRPWorldData;
import com.example.scapeandrunparasites.world.biome.BiomeParasiteBase;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.EndGatewayBlock;
import net.minecraft.block.EndPortalFrameBlock;
import net.minecraft.block.FlowingFluidBlock;
import net.minecraft.block.NetherPortalBlock;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.CreatureAttribute;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.attributes.ModifiableAttributeInstance;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.item.BoatEntity;
import net.minecraft.entity.item.ExperienceOrbEntity;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.entity.item.minecart.AbstractMinecartEntity;
import net.minecraft.entity.merchant.villager.VillagerEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.ShieldItem;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.particles.BlockParticleData;
import net.minecraft.particles.IParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.pathfinding.FlyingPathNavigator;
import net.minecraft.pathfinding.GroundPathNavigator;
import net.minecraft.potion.Effect;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.stats.Stats;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Hand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.IServerWorld;
import net.minecraft.world.LightType;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.eventbus.api.Event.Result;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.registries.ForgeRegistries;

public abstract class EntityParasiteBase extends MonsterEntity implements IHitboxedEntity {
    protected double killcount = 0.0D;
    protected boolean canD = true;
    private int waitInt;
    private boolean canWorkTask;
    private EntityParasiteBase owner;
    private EntityParasiteBase notOwner;
   public boolean canChangeVariant;
   protected float scentHPMultiplier = 2.5F;
   protected int foodRootNumber;
   protected double foodRott;
   public boolean disloNumberTwo = false;
   public boolean disloNumberThree = false;
   public boolean disloNumberFour = false;
   public boolean disloNumberSix = false;
   public boolean disloNumberSeven = false;
   public boolean disloNumberEight = false;
   public boolean disloNumberNine = false;
   public int disloNumberEleven = 0;
   public int disloNumberFifteen = 0;
   public static final DataParameter<Boolean> DISLO15;
   public int disloNumberSixteen = 0;
   public float distanceWalkedOnStepModifiedDislo;
   public int disloNumberSeventeen = 0;
   public boolean disloNumberEighteen = false;
   public int disloNumberNineteen = 0;
   public double disloNumberNineteenValue = (double)0.0F;
   public boolean disloNumberTwentyone = false;
   public boolean disloNumberTwentytwo = false;
   protected boolean geneMindam = true;
   protected boolean geneDamcap = true;
   protected boolean geneLookwall = true;
   protected boolean geneSprinting = true;
   protected boolean geneWaterleap = true;
   protected boolean geneSpecialmove = true;
   protected float genePoisonHealing = 2.5F;
   protected float geneMobHealing = 3.0F;
   protected float geneAttackSpeed = 0.5F;
    private static final DataParameter<Byte> SPECIAL = EntityDataManager.defineId(EntityParasiteBase.class, DataSerializers.BYTE);
    private static final DataParameter<Integer> SELFE = EntityDataManager.defineId(EntityParasiteBase.class, DataSerializers.INT);
    private static final DataParameter<Byte> SKIN = EntityDataManager.defineId(EntityParasiteBase.class, DataSerializers.BYTE);
    private static final DataParameter<Boolean> COLD_L = EntityDataManager.defineId(EntityParasiteBase.class, DataSerializers.BOOLEAN);
   public int srpTicks;
    protected int lastActiveTime;
    protected int timeSinceIgnited;
    protected int fuseTime = 40;
    protected byte canModRender = 0;
    protected int attackCooldown;
   protected byte madeRng = -1;
   protected byte paraGeneration = 0;
   public boolean spawnedByColo;
    protected byte type = 0;
   public int damageCap = 1;
    protected float MiniDamage = 0.0F;
    protected float miniCap;
    protected boolean miniCapA = false;
    protected byte phaseCreated;
   protected byte levelCreated;
    protected EntityAIJumping jumpT;
    protected EntityAIWait wait;
   public EntityAIParasiteFollow folow = new EntityAIParasiteFollow(this, 1.3, (double)16.0F, (double)6.0F, true);
   public EntityAIWanderStatus aiWander = new EntityAIWanderStatus(this, (double)1.0F, 120, 0.001F, true);
    protected int oneMindDeathValue;
    protected float foodSteal;
    private float aniticks;
    private boolean still;
    private int stillTicks;
    private int canBeStored;
    private int dodFatherID = 0;
    public boolean canSpawnSpawn;
    protected int valueEvDeath;
    protected int liquidLeap;
   protected float cothSpread;
   private LivingEntity last;
   public int targetNewCool;
    protected float blockH;
    protected int BGheight;
    protected int BGrange;
    protected boolean SkillBGflag;
    private ArrayList<String> inbBlockName = new ArrayList<>();
    private ArrayList<Integer> inbBlockNumber = new ArrayList<>();
    protected int attacking;
    protected double targetX;
    protected double targetZ;
    protected float leapMotionY;
    protected double jumpSpeed;
    protected int jumpR;
    protected boolean SkillLeapFlag;
   public EntityHitbox[] hitboxes;
   public float prevHitboxScale;

    public EntityParasiteBase(EntityType<? extends MonsterEntity> type, World worldIn) {
        super(type, worldIn);
        this.canBeStored = 0;
        this.attackCooldown = 0;
        this.canWorkTask = true;
        this.srpTicks = 0;
        this.madeRng = -1;
        this.foodSteal = 0.001F;
        this.spawnedByColo = false;
        this.SkillBGflag = false;
        this.SkillLeapFlag = false;
        this.canChangeVariant = false;
        this.oneMindDeathValue = 1;
      this.foodRootNumber = 0;
      this.foodRott = (double)0.0F;
      this.attackSpeedT = 20;
        this.canSpawnSpawn = true;
        this.still = false;
        this.miniCap = SRPConfig.miniminiCap;
      this.setScentHPMultiplier(2.5F);
    }

   public void setCreatedPhase(int in, int ud) {
      this.phaseCreated = (byte)in;
      this.levelCreated = (byte)ud;
   }

   public void setScentHPMultiplier(float scentHPMultiplier) {
      this.scentHPMultiplier = scentHPMultiplier;
   }

   public float getScentHPMultiplier() {
      return this.scentHPMultiplier;
   }

   public double scentHostHPCalculation() {
      return this.getAttribute(Attributes.MAX_HEALTH).getValue() * (double)this.getScentHPMultiplier();
   }

    public static AttributeModifierMap.MutableAttribute createDefaultParasiteAttributes() {
        return MonsterEntity.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.ATTACK_DAMAGE, 3.0D)
                .add(Attributes.FOLLOW_RANGE, 32.0D)
                .add(Attributes.ARMOR, 0.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.0D);
    }

    @Override
    protected void registerGoals() {
        this.wait = new EntityAIWait();
        this.jumpT = new EntityAIJumping(this);
        this.folow = new EntityAIParasiteFollow(this, 1.0D, 32.0D, 2.0D, false);
        this.aiWander = new EntityAIWanderStatus(this, 1.0D, 0.001F, false);
        this.goalSelector.addGoal(0, this.wait);
        this.goalSelector.addGoal(4, this.folow);
        this.goalSelector.addGoal(5, this.aiWander);
        this.goalSelector.addGoal(5, this.jumpT);
    }

    public abstract int getParasiteIDRegister();

   public int getAttackSpeed() {
      return (int)((float)this.attackSpeedT * this.geneAttackSpeed);
   }

   public void applyBonuses(SRPSaveData sabe, World world) {
      this.setCreatedPhase(sabe.getEvolutionPhase(SRPSaveData.getDimId(world)), sabe.getDeveLevel());
      int id = SRPSaveData.getDimId(world);
      this.applyGene(sabe.getGeneModi(id), sabe.getGeneModi2(id));
      if (SRPConfigWorld.nodesActivated || SRPConfigWorld.coloniesActivated || SRPConfigSystems.useEvolution) {
         this.phaseCreated = sabe.getEvolutionPhase(SRPSaveData.getDimId(world));
         if (this.phaseCreated >= SRPConfigSystems.evolutionAssimilatedDehiding) {
            this.targetSelector.addGoal(5, new EntityAINearestAttackableTargetStatus(this, VillagerEntity.class, true));
         }

         if (this.phaseCreated >= SRPConfigSystems.evolutionTotalKill) {
            this.targetSelector.addGoal(4, new EntityAINearestAttackableTargetStatus(this, LivingEntity.class, 0, false, false, (entity) -> !(entity instanceof PlayerEntity) && !ParasiteEventEntity.checkEntity(entity, SRPConfig.mobattackingBlackList, SRPConfig.mobattackingBlackListWhite), SRPConfig.adaptedSneakPen, SRPConfig.adaptedInviPen));
         }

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
         this.genePoisonHealing = goon[0];
         this.geneMobHealing = goon[1];
         this.geneAttackSpeed = goon[2];
      }
   }

    public void applyBonuses(int colony, int node, byte phase) {
        if (!this.spawnedByColo) {
            this.phaseCreated = phase;
            this.targetSelector.addGoal(2, new EntityAINearestAttackableTargetStatus<>(this, VillagerEntity.class, true));
            this.targetSelector.addGoal(3, new EntityAINearestAttackableTargetStatus<>(this, LivingEntity.class, true));
            this.setColonyBonus(colony);
            this.setNodeBonus(node);
            this.spawnedByColo = true;
        }
    }

    protected void setColonyBonus(int totalColonyPoints) {
        if (totalColonyPoints != 0) {
            double bonus = (double) ((float) totalColonyPoints / SRPConfigWorld.colonyExtraHealthPoint * SRPConfigWorld.colonyExtraHealthValue);
            ModifiableAttributeInstance healthAttr = this.getAttribute(Attributes.MAX_HEALTH);
            if (healthAttr != null) {
                healthAttr.setBaseValue(healthAttr.getBaseValue() + healthAttr.getBaseValue() * bonus);
                this.setHealth((float) healthAttr.getBaseValue());
            }

            bonus = (double) ((float) totalColonyPoints / SRPConfigWorld.colonyExtraArmorPoint * SRPConfigWorld.colonyExtraArmorValue);
            ModifiableAttributeInstance armorAttr = this.getAttribute(Attributes.ARMOR);
            if (armorAttr != null) {
                armorAttr.setBaseValue(armorAttr.getBaseValue() + armorAttr.getBaseValue() * bonus);
            }

            bonus = (double) ((float) totalColonyPoints / SRPConfigWorld.colonyExtraDamagePoint * SRPConfigWorld.colonyExtraDamageValue);
            ModifiableAttributeInstance damageAttr = this.getAttribute(Attributes.ATTACK_DAMAGE);

            if (damageAttr != null) {
                damageAttr.setBaseValue(damageAttr.getBaseValue() + damageAttr.getBaseValue() * bonus);
            }
            bonus = (double) ((float) totalColonyPoints / SRPConfigWorld.colonyExtraKDResPoint * SRPConfigWorld.colonyExtraKDResValue);
            ModifiableAttributeInstance kbAttr = this.getAttribute(Attributes.KNOCKBACK_RESISTANCE);
            if (kbAttr != null) {
                kbAttr.setBaseValue(kbAttr.getBaseValue() + kbAttr.getBaseValue() * bonus);
            }
            bonus = (double) ((float) totalColonyPoints / SRPConfigWorld.colonyDamageCapPoint * SRPConfigWorld.colonyDamageCapValue);
            this.damageCap = (int) ((double) this.damageCap + (double) this.damageCap * bonus);
        }
    }
    protected void setNodeBonus(int totalPoints) {
        if (totalPoints != 0) {
            for (String i : SRPConfigWorld.potionEffectForNodes) {
                if (i == null) continue;
                String[] here = i.split(";");
                if (here.length >= 3) {
                    int level = Integer.parseInt(here[0]);
                    if (totalPoints >= level) {
                        int amp = Integer.parseInt(here[2]);
                        Effect potion = ForgeRegistries.POTIONS.getValue(new ResourceLocation(here[1]));
                        if (potion != null) {
                            this.addEffect(new EffectInstance(potion, 7777, amp));
                        }
                    }
                }
            }
        }
    }

   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.define(SPECIAL, (byte)0);
      this.entityData.define(SELFE, -1);
      this.entityData.define(SKIN, (byte)0);
      this.entityData.define(COLD_L, false);
      this.entityData.define(DISLO15, false);
   }
    public void cannotDespawn(boolean in) {
        this.canD = in;
    }
    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return this.canD;
    }
    public void setApplyColonyB(boolean in) {
        this.spawnedByColo = in;
    }
    public boolean getApplyColonyB() {
        return this.spawnedByColo;
    }

   public void aiStep() {
      ++this.srpTicks;
      if (!this.isNoAi()) {
         if (this.getWait() > 0) {
            int j1 = this.getWait() - 1;
            if (j1 == 0) {
               this.setParasiteStatus(0);
            }

            this.setWait(j1);
         } else {
            super.aiStep();
         }

         if (this.hitboxes != null && this.hitboxes.length > 0) {
            this.updateHitboxes();
            this.resetHitboxes(this.func_70603_bj());
         }

         if (this.level.isClientSide) {
            if (this.hasEffect(SRPPotions.PARATE_E)) {
               if (this.level.random.nextInt(3) != 0) {
                  return;
               }

               for(int i = 0; i <= 1; ++i) {
                  this.spawnParticles(SRPEnumParticle.RHAPPY, 0, 0, 0);
               }
            }

            if (this.srpTicks > 20) {
               this.srpTicks = 0;
            }
         } else {
            if (this.targetNewCool >= 0) {
               --this.targetNewCool;
            }

            LivingEntity tgt = this.getTarget();
            if (tgt instanceof PlayerEntity && tgt.hasEffect(SRPPotions.THE_SIGN_E)) {
               super.setTarget((LivingEntity)null);
               this.setLastHurtByMob((LivingEntity)null);
               this.func_130011_c((Entity)null);
               this.getNavigation().stop();
            }

            if (this.disloNumberEleven >= 0) {
               --this.disloNumberEleven;
            }

            if (this.disloNumberFifteen >= 0) {
               --this.disloNumberFifteen;
               if (this.disloNumberFifteen <= 0) {
                  this.entityData.set(DISLO15, false);
               }
            }

            if (this.disloNumberSixteen >= 0) {
               this.field_82151_R = -10.0F;
               --this.disloNumberSixteen;
               if (this.disloNumberSixteen <= 0) {
                  this.field_82151_R = this.distanceWalkedOnStepModifiedDislo + 500.0F;
               }
            }

            if (this.disloNumberSeventeen >= 0) {
               --this.disloNumberSeventeen;
            }

            if (this.disloNumberNineteen >= 0) {
               --this.disloNumberNineteen;
            }

            this.handleParasiteStatus();
            if (this.srpTicks == 1) {
               this.handleWater(true);
               if (this.disloNumberNineteen > 0) {
                  this.killcount += this.disloNumberNineteenValue;
               }
            }

            if (this.srpTicks > 20) {
               this.srpTicks = 0;
               if (!this.inbBlockName.isEmpty() && this.random.nextInt(50) == 0) {
                  this.spawnCyst();
               }

               if (this.getTarget() instanceof PlayerEntity) {
                  this.fearPlayer(this.getTarget());
               }

               if (SRPConfigSystems.useEvolution && this.killcount >= (double)0.0F) {
                  switch (this.phaseCreated) {
                     case 1:
                        this.killcount += SRPConfigSystems.phaseKillCountPlusOne;
                        break;
                     case 2:
                        this.killcount += SRPConfigSystems.phaseKillCountPlusTwo;
                        break;
                     case 3:
                        this.killcount += SRPConfigSystems.phaseKillCountPlusThree;
                        break;
                     case 4:
                        this.killcount += SRPConfigSystems.phaseKillCountPlusFour;
                        break;
                     case 5:
                        this.killcount += SRPConfigSystems.phaseKillCountPlusFive;
                        break;
                     case 6:
                        this.killcount += SRPConfigSystems.phaseKillCountPlusSix;
                        break;
                     case 7:
                        this.killcount += SRPConfigSystems.phaseKillCountPlusSeven;
                        break;
                     case 8:
                        this.killcount += SRPConfigSystems.phaseKillCountPlusEight;
                        break;
                     case 9:
                        this.killcount += SRPConfigSystems.phaseKillCountPlusNine;
                        break;
                     case 10:
                        this.killcount += SRPConfigSystems.phaseKillCountPlusTen;
                  }
               } else if (this.level.getDifficulty() == Difficulty.HARD && this.killcount >= (double)0.0F) {
                  this.killcount += SRPConfig.killcountplus;
               }

               this.placeNidus();
            }

            this.handleWater(false);
         }

         if (this.getX() == this.xo && this.getZ() == this.zo) {
            ++this.stillTicks;
         } else {
            this.canBeStored = 55;
            this.stillTicks = 0;
            this.still = false;
         }

         if (this.stillTicks > 25) {
            this.still = true;
         }

         if (this.still) {
            this.aniticks += 0.0012F;
         } else {
            this.aniticks = 0.0F;
         }

         if (this.canBeStored > 0) {
            --this.canBeStored;
         }

      }
   }

   protected void handleWater(boolean check) {
      if (check && this.level.getBlockState(this.blockPosition()).getBlock() instanceof FlowingFluidBlock && this.getTarget() != null) {
         ++this.liquidLeap;
         if (this.liquidLeap > 4) {
            this.liquidLeap = 4;
         }
      }

      if (this.liquidLeap >= 1) {
         if (this.geneWaterleap) {
            double h = 0.1;
            double str = (double)0.5F;
            this.getNavigation().stop();
            LivingEntity entitylivingbase = this.getTarget();
            if (entitylivingbase != null) {
               Block bl = this.level.getBlockState(this.blockPosition()).getBlock();
               if (!bl.func_176205_b(this.level, this.blockPosition())) {
                  h = 0.3;
                  str = (double)1.0F;
               }

               --this.liquidLeap;
               double dd0 = entitylivingbase.getX() - this.getX();
               double dd1 = entitylivingbase.getZ() - this.getZ();
               float f = MathHelper.sqrt(dd0 * dd0 + dd1 * dd1);
               this.xd += dd0 / (double)f * str * (double)0.8F + this.xd * (double)0.2F;
               this.zd += dd1 / (double)f * str * (double)0.8F + this.zd * (double)0.2F;
               this.yd = h;
               this.lookAt(entitylivingbase);
            }
         } else {
            --this.liquidLeap;
         }
      }

   }

   protected void handleParasiteStatus() {
      int k = this.getParasiteStatus();
      if (this.getAttackCooldownAni() != 0 || k == 1 || k == 2) {
         if (this.getAttackCooldownAni() != 0) {
            int i = this.getAttackCooldownAni() - 1;
            this.setAttackCooldownAni(i);
         }

         if (k == 1 || k == 2) {
            if (this.getTarget() != null) {
               if (!this.getTarget().isAlive()) {
                  this.setTarget((LivingEntity)null);
                  this.setParasiteStatus(0);
               } else if (this.srpTicks == 10 && this.random.nextInt(10) == 0) {
                  double follo = this.getAttribute(Attributes.FOLLOW_RANGE).getValue();
                  if (this.distanceToSqr(this.getTarget()) > follo * follo) {
                     this.setTarget((LivingEntity)null);
                     this.setParasiteStatus(0);
                  }
               }
            } else {
               this.setParasiteStatus(0);
               this.setTarget((LivingEntity)null);
            }
         }
      }

   }
    protected void fearPlayer(LivingEntity player) {
    }

   public boolean checkPositionWander(double x, double y, double z) {
      return true;
   }

   protected void placeNidus() {
      if (SRPConfigSystems.evolutionNests >= this.getPhaseCreated() || SRPConfigSystems.deveNestsUse >= this.getLevelCreated()) {
         if (!SRPConfigSystems.useEvolution || this.phaseCreated > 0) {
            if (this.level.random.nextInt(350) == 0 && this.type >= 11) {
               if (!(this.killcount < (double)10.0F)) {
                  AxisAlignedBB axisalignedbb = (new AxisAlignedBB(this.getX(), this.getY(), this.getZ(), this.getX() + (double)1.0F, this.getY() + (double)1.0F, this.getZ() + (double)1.0F)).inflate(SRPConfig.nexussivFollow);
                  List<EntityParasiteBase> moblist = this.level.getEntitiesOfClass(EntityParasiteBase.class, axisalignedbb);
                  int collec = 0;

                  for(EntityParasiteBase mob : moblist) {
                     int idP = mob.getParasiteIDRegister();
                     if (idP == 73 || idP == 77 || idP == 78 || idP == 79) {
                        return;
                     }

                     collec += (int)mob.getKillC();
                  }

                  if (collec >= SRPConfig.reinforcerNidusStart) {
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
                     bomb.setType((byte)11);
                     bomb.copyPosition(this);
                     bomb.setMotion(d3, d4, d5, 0.1, (double)0.5F);
                     this.level.addFreshEntity(bomb);
                  }
               }
            }
         }
      }
   }

    public void setDodFatherID(int in) {
        this.dodFatherID = in;
    }

   public boolean getGeneMod(int id) {
      switch (id) {
         case 0:
            return this.geneMindam;
         case 1:
            return this.geneDamcap;
         case 2:
            return this.geneLookwall;
         case 3:
            return this.geneSprinting;
         case 4:
            return this.geneWaterleap;
         case 5:
            return this.geneSpecialmove;
         default:
            return false;
      }
   }
    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.getWait() > 0) {
            int j1 = this.getWait() - 1;
            if (j1 == 0) {
                this.setParasiteStatus(0);
            }
            this.setWait(j1);
        }
    }

   public boolean hurt(@Nonnull DamageSource source, float amount) {
      if (this.level.isClientSide) {
         return false;
      } else {
         this.canBeStored = 55;
         if (this.madeRng == -1) {
            this.madeRng = (byte)this.random.nextInt(2);
            if (this.madeRng == 0) {
               this.level.broadcastEntityEvent(this, (byte)40);
            }
         }

         if (source == DamageSource.MAGIC && this.hasEffect(Effects.POISON) && amount == 1.0F) {
            this.heal(1.0F * this.genePoisonHealing);
            return false;
         } else if (this.disloNumberTwentyone && !this.isOnFire() && source != DamageSource.OUT_OF_WORLD) {
            return super.hurt(source, 0.0F);
         } else if (source == DamageSource.OUT_OF_WORLD) {
            return super.hurt(source, amount);
         } else {
            if (source == DamageSource.IN_WALL) {
               this.skillBreakBlocks();
            }

            if (this.disloNumberSeven && this.random.nextInt(5) == 0) {
               this.particleStatus((byte)8);
            }

            if (this.disloNumberEight && this.random.nextInt(5) == 0) {
               this.particleStatus((byte)11);
            }

            if (this.disloNumberNine && this.random.nextInt(5) == 0) {
               this.particleStatus((byte)13);
            }

            if (this.random.nextDouble() < 0.1 && this.getHealth() > 0.0F) {
               this.attackEntityFromEffects(1, 1);
            }

            if (source.getEntity() != null && source.getEntity() instanceof PlayerEntity) {
               PlayerEntity playerIn = (PlayerEntity)source.getEntity();
               if (this.disloNumberSix) {
                  SRPSaveData data = SRPSaveData.get(this.level);
                  int count = data.getCurrentCode(SRPSaveData.getDimId(this.level), 6);
                  if (count >= 1) {
                     playerIn.getItemBySlot(EquipmentSlotType.MAINHAND).hurtAndBreak(count, playerIn);
                     playerIn.getItemBySlot(EquipmentSlotType.OFFHAND).hurtAndBreak(count, playerIn);
                  } else {
                     this.disloNumberSix = false;
                  }
               }

               if (playerIn.getItemBySlot(EquipmentSlotType.MAINHAND).getItem() instanceof WeaponToolMeleeBase) {
                  return super.hurt(source, amount);
               }
            }

            if (source != DamageSource.IN_FIRE && source != DamageSource.ON_FIRE) {
               if (this.notOwner != null) {
                  if (this.notOwner.isAlive()) {
                     EffectInstance pivot = this.getEffect(SRPPotions.PIVOT_E.get());
                     if (pivot != null) {
                        float redirected = (float)(pivot.getAmplifier() + 1) * SRPConfigSystems.pivotDamageRHost;
                        redirected = Math.min(redirected, 0.95F);
                        float remaining = 1.0F - redirected;
                        this.notOwner.hurt(source, amount * redirected);
                        return super.hurt(source, amount * remaining);
                     }

                     this.removeEffect(SRPPotions.PIVOT_E.get());
                     this.notOwner = null;
                  } else {
                     this.notOwner = null;
                  }
               }

               boolean flagWeak = SRPConfig.parasiteWeakToMobs.length > 0 || SRPConfig.parasiteWeakToItems.length > 0 || SRPConfig.parasiteWeakToElse.length > 0;
               boolean flagCap = this.damageCap > 1 && this.geneDamcap;
               String damageName = "";
               byte naniDesu = 0;
               if (flagWeak || flagCap) {
                  if (source.getEntity() instanceof PlayerEntity) {
                     damageName = ((PlayerEntity)Objects.requireNonNull(source.getEntity())).getItemBySlot(EquipmentSlotType.MAINHAND).getItem().getRegistryName().toString();
                     naniDesu = 1;
                  } else if (source.getEntity() instanceof LivingEntity) {
                     damageName = EntityList.getType(source.getEntity()).toString();
                     naniDesu = 2;
                  } else {
                     damageName = source.msgId;
                     naniDesu = 3;
                  }
               }

               if (flagWeak) {
                  switch (naniDesu) {
                     case 1:
                        for(int i = 0; i < SRPConfig.parasiteWeakToItems.length; ++i) {
                           if (SRPConfig.parasiteWeakToItems[i] != null) {
                              String[] here = SRPConfig.parasiteWeakToItems[i].split(";");
                              if (here[0].equals(damageName)) {
                                 amount *= Float.parseFloat(here[1]);
                              }
                           }
                        }
                        break;
                     case 2:
                        for(int i = 0; i < SRPConfig.parasiteWeakToMobs.length; ++i) {
                           if (SRPConfig.parasiteWeakToMobs[i] != null) {
                              String[] here = SRPConfig.parasiteWeakToMobs[i].split(";");
                              if (here[0].equals(damageName)) {
                                 amount *= Float.parseFloat(here[1]);
                              }
                           }
                        }
                        break;
                     case 3:
                        for(int i = 0; i < SRPConfig.parasiteWeakToElse.length; ++i) {
                           if (SRPConfig.parasiteWeakToElse[i] != null) {
                              String[] here = SRPConfig.parasiteWeakToElse[i].split(";");
                              if (here[0].equals(damageName)) {
                                 amount *= Float.parseFloat(here[1]);
                              }
                           }
                        }
                  }
               }

               if (flagCap) {
                  switch (naniDesu) {
                     case 1:
                        if (ParasiteEventEntity.checkName(damageName, SRPConfig.damageCapBlackListItem, SRPConfig.damageCapBlackListWhite)) {
                           return super.hurt(source, amount);
                        }
                        break;
                     case 2:
                        if (ParasiteEventEntity.checkName(damageName, SRPConfig.damageCapBlackListMob, SRPConfig.damageCapBlackListWhite)) {
                           return super.hurt(source, amount);
                        }
                        break;
                     case 3:
                        if (ParasiteEventEntity.checkName(damageName, SRPConfig.damageCapBlackListElse, SRPConfig.damageCapBlackListWhite)) {
                           return super.hurt(source, amount);
                        }
                  }

                  float damage = this.getMaxHealth() / (float)this.damageCap + this.getMaxHealth() % (float)this.damageCap * 0.5F;
                  if (amount >= damage) {
                     source.bypassArmor();
                     if (!this.hasEffect(SRPPotions.RAGE_E.get())) {
                        this.addEffect(new EffectInstance(SRPPotions.RAGE_E.get(), 200, 1, false, false));
                     }

                     if (this.random.nextDouble() < 0.3 && this.getHealth() > 0.0F) {
                        this.attackEntityFromEffects(1, 1);
                        this.attackEntityFromCap(1);
                     }
                  }

                  return super.hurt(source, Math.min(amount, damage));
               } else {
                  return super.hurt(source, amount);
               }
            } else if (!this.noCulling) {
               if (this.random.nextInt(5) == 0 && !this.hasEffect(SRPPotions.RAGE_E.get())) {
                  this.addEffect(new EffectInstance(SRPPotions.RAGE_E.get(), 200, 1, false, false));
               }

               return super.hurt(source, this.getSkin() == 120 ? amount * (SRPConfig.firemultyplier - SRPConfig.firemultyplier / 2.0F) : amount * SRPConfig.firemultyplier);
            } else {
               return false;
            }
         }
      }
   }

   protected void attackEntityFromEffects(int range, int count) {
   }

   protected void attackEntityFromCap(int go) {
   }

   public boolean doHurtTarget(@Nonnull Entity entityIn) {
      if (this.level.isClientSide) {
         return false;
      } else {
         this.canBeStored = 55;
         boolean green = entityIn instanceof LivingEntity;
         if (green) {
            this.attackEntityAsMobMinimum((LivingEntity)entityIn, this.MiniDamage);
         }

         boolean flag = super.doHurtTarget(entityIn);
         if (flag && green) {
            if (this.getSkin() == 120) {
               SRPPotions.applyStackPotion(Effects.MOVEMENT_SLOWDOWN, (LivingEntity)entityIn, 100, 1);
            }

            this.setAttackCooldownAni(100);
            if (this.disloNumberSix && entityIn instanceof PlayerEntity) {
               PlayerEntity playerIn = (PlayerEntity)entityIn;
               SRPSaveData data = SRPSaveData.get(this.level);
               int count = data.getCurrentCode(SRPSaveData.getDimId(this.level), 6);
               if (count >= 1) {
                  for(ItemStack itemstack : playerIn.inventory.armor) {
                     itemstack.hurtAndBreak(count, playerIn);
                  }
               } else {
                  this.disloNumberSix = false;
               }
            }

            if (this.random.nextDouble() < (double)this.cothSpread) {
               LivingEntity target = (LivingEntity)entityIn;
               if (!target.hasEffect(SRPPotions.COTH_E.get()) && !target.hasEffect(SRPPotions.EPEL_E.get())) {
                  target.addEffect(new EffectInstance(SRPPotions.COTH_E.get(), 3600, 0, false, false));
               }
            }

            this.attackEntityAsMobFood(entityIn, true, this.foodRootNumber, this.foodRott);
         }

         return flag;
      }
   }

   public boolean attackEntityAsMobMinimum(LivingEntity target, float MinimumDamage) {
      if (MinimumDamage <= 0.0F) {
         return false;
      } else if (!this.geneMindam) {
         return false;
      } else {
         float f1 = target.getHealth();
         if (!(f1 <= 0.0F) && (!(f1 <= this.miniCap) || !this.miniCapA)) {
            if (target instanceof PlayerEntity) {
               PlayerEntity entityplayer = (PlayerEntity)target;
               if (entityplayer.abilities.instabuild) {
                  return false;
               }

               entityplayer.causeFoodExhaustion(this.foodSteal);
               ItemStack itemstack1 = entityplayer.isUsingItem() ? entityplayer.getUseItem() : ItemStack.EMPTY;
               if (itemstack1.getItem() instanceof ItemShield && entityplayer.func_184585_cz() && !entityplayer.getCooldowns().isOnCooldown(itemstack1.getItem())) {
                  float f12 = 0.25F + (float)EnchantmentHelper.func_185293_e(this) * 0.05F;
                  if (this.random.nextFloat() < f12 && this.type >= 31 || this.disloNumberSeventeen > 0) {
                     entityplayer.getCooldowns().addCooldown(itemstack1.getItem(), 100);
                     this.level.broadcastEntityEvent(entityplayer, (byte)30);
                  }

                  this.func_184590_k(MinimumDamage);
                  return true;
               }
            }

            DamageSource s = DamageSource.mobAttack(this);
            float damage = 0.0F;
            if (target.hasEffect(SRPPotions.VIRA_E.get())) {
               damage = MinimumDamage * (float)(target.getEffect(SRPPotions.VIRA_E.get()).getAmplifier() + 1);
            }

            damage += MinimumDamage;

            try {
               if (target.func_110142_aN() != null && s != null) {
                  target.func_110142_aN().func_94547_a(s, f1, damage);
               }
            } catch (Exception var12) {
            }

            if (target.getAbsorptionAmount() > 0.0F) {
               target.setHealth(f1 - damage / 2.0F);
               target.func_110149_m(target.getAbsorptionAmount() - damage / 2.0F);
            } else {
               target.setHealth(f1 - damage);
            }

            this.level.broadcastEntityEvent(target, (byte)2);
            if (target.getHealth() <= 0.0F) {
               ItemStack itemstack = null;

               for(Hand enumhand : Hand.values()) {
                  ItemStack itemstack1 = target.getItemInHand(enumhand);
                  if (itemstack1.getItem() == Items.TOTEM_OF_UNDYING) {
                     itemstack = itemstack1.copy();
                     itemstack1.shrink(1);
                     break;
                  }
               }

               if (itemstack != null) {
                  if (target instanceof ServerPlayerEntity) {
                     ServerPlayerEntity entityplayermp = (ServerPlayerEntity)target;
                     entityplayermp.awardStat(Stats.func_188057_b(Items.TOTEM_OF_UNDYING));
                     CriteriaTriggers.USED_TOTEM.trigger(entityplayermp, itemstack);
                  }

                  target.setHealth(1.0F);
                  target.removeAllEffects();
                  target.addEffect(new EffectInstance(Effects.HUNGER, 900, 1));
                  target.addEffect(new EffectInstance(Effects.ABSORPTION, 100, 1));
                  target.level.broadcastEntityEvent(target, (byte)35);
               } else {
                  target.die(s);
                  ++this.killcount;
               }
            }

            return true;
         } else {
            return false;
         }
      }
   }

   public void setLastHurtByMob(@Nullable LivingEntity livingBase) {
      if (livingBase instanceof PlayerEntity && livingBase.hasEffect(SRPPotions.THE_SIGN_E)) {
         super.setLastHurtByMob((LivingEntity)null);
      } else {
         super.setLastHurtByMob(livingBase);
      }
   }

   public boolean attackEntityAsMobFood(Entity target, boolean hit, int foodnumber, double foodchance) {
      if (this.disloNumberSeventeen > 0) {
         foodnumber = 1;
         foodchance = (double)1.0F;
      }

      if (this.random.nextDouble() >= foodchance && hit) {
         return false;
      } else if (!(target instanceof PlayerEntity)) {
         return false;
      } else if (foodnumber <= 0) {
         return false;
      } else {
         PlayerEntity player = (PlayerEntity)target;
         if (player.abilities.instabuild) {
            return false;
         } else {
            for(int i = 0; i < player.inventory.items.size(); ++i) {
               if (((ItemStack)player.inventory.items.get(i)).getItem() instanceof Item) {
                  int amm = this.random.nextInt(foodnumber) + 1;
                  ((ItemStack)player.inventory.items.get(i)).shrink(amm);
                  ItemStack stack = new ItemStack(SRPItems.infected_drop.get(), amm);
                  ItemEntity entityitem = new ItemEntity(this.level, target.getX(), target.getY(), target.getZ(), stack);
                  entityitem.setDefaultPickUpDelay();
                  this.level.addFreshEntity(entityitem);
                  return true;
               }
            }

            if (player.getItemBySlot(EquipmentSlotType.OFFHAND).getItem() instanceof Item) {
               int amm = this.random.nextInt(foodnumber) + 1;
               player.getItemBySlot(EquipmentSlotType.OFFHAND).shrink(amm);
               ItemStack stack = new ItemStack(SRPItems.infected_drop.get(), amm);
               ItemEntity entityitem = new ItemEntity(this.level, target.getX(), target.getY(), target.getZ(), stack);
               entityitem.setDefaultPickUpDelay();
               this.level.addFreshEntity(entityitem);
               return true;
            } else {
               return false;
            }
         }
      }
   }
    public boolean attackEntityAsMobMinimum(LivingEntity target) {
        if (this.MiniDamage == 0.0F) return false;
        float currentHealth = target.getHealth();
        if (0.0F >= currentHealth || (this.miniCap >= currentHealth && this.miniCapA)) {
            return false;
        }
        if (target instanceof PlayerEntity) {
            PlayerEntity player = (PlayerEntity) target;
            if (player.abilities.invulnerable) return false;
            player.causeFoodExhaustion(this.foodSteal);
            ItemStack useItem = player.isUsingItem() ? player.getUseItem() : ItemStack.EMPTY;
            if (useItem.getItem() instanceof ShieldItem && player.isBlocking() && !player.getCooldowns().isOnCooldown(useItem.getItem())) {
                float disableChance = 0.25F + (float) EnchantmentHelper.getBlockEfficiency(this) * 0.05F;
                if (disableChance > this.random.nextFloat() && this.type >= 31) {
                    player.getCooldowns().addCooldown(useItem.getItem(), 100);
                    this.level.broadcastEntityEvent(player, (byte) 30);
                }
                this.blockUsingShield(target);
                return true;
            }
        }
        DamageSource source = DamageSource.mobAttack(this);
        float damage = 0.0F;
        if (target.hasEffect(SRPPotions.VIRA_E.get())) {
            EffectInstance vira = target.getEffect(SRPPotions.VIRA_E.get());
            damage = this.MiniDamage * (float) ((vira != null ? vira.getAmplifier() : 0) + 1);
        }
        damage += this.MiniDamage;
        if (target.getAbsorptionAmount() > 0.0F) {
            target.setHealth(currentHealth - damage / 2.0F);
            target.setAbsorptionAmount(Math.max(0.0F, target.getAbsorptionAmount() - damage / 2.0F));
        } else {
            target.setHealth(currentHealth - damage);
        }
        this.level.broadcastEntityEvent(target, (byte) 2);
        if (0.0F >= target.getHealth()) {
            ItemStack totem = ItemStack.EMPTY;
            for (Hand hand : Hand.values()) {
                ItemStack held = target.getItemInHand(hand);
                if (held.getItem() == Items.TOTEM_OF_UNDYING) {
                    totem = held.copy();
                    held.shrink(1);
                    break;
                }
            }
            if (!totem.isEmpty()) {
                if (target instanceof ServerPlayerEntity) {
                    ServerPlayerEntity serverPlayer = (ServerPlayerEntity) target;
                    serverPlayer.awardStat(Stats.ITEM_USED.get(Items.TOTEM_OF_UNDYING));
                    CriteriaTriggers.USED_TOTEM.trigger(serverPlayer, totem);
                }
                target.setHealth(1.0F);
                target.removeAllEffects();
                target.addEffect(new EffectInstance(Effects.REGENERATION, 900, 1));
                target.addEffect(new EffectInstance(Effects.ABSORPTION, 100, 1));
                target.level.broadcastEntityEvent(target, (byte) 35);
            } else {
                target.die(source);
                ++this.killcount;
            }
        }
        return true;
    }
    @Override
    public void killed(ServerWorld world, LivingEntity entityLivingIn) {
        super.killed(world, entityLivingIn);
        if (this.killcount >= 0.0D) {
            if (this.getSkin() != 120 || this.random.nextInt(3) == 0) {
                ++this.killcount;
            }
        }
        if (SRPConfigSystems.useEvolution) {
            int dimId = SRPSaveData.getDimId(this.level);
            if (this.hasEffect(SRPPotions.PIVOT_E.get())) {
                EffectInstance pivot = this.getEffect(SRPPotions.PIVOT_E.get());
                int amp = pivot != null ? pivot.getAmplifier() : 0;
               SRPSaveData.get(this.level).setTotalKills(SRPSaveData.getDimId(this.level), SRPConfigSystems.valueKill * SRPConfigSystems.pivotPointMultiplier * (amp + 1), true, this.level, true, 17);
            } else {
               SRPSaveData.get(this.level).setTotalKills(SRPSaveData.getDimId(this.level), SRPConfigSystems.valueKill, true, this.level, true, 16);
            }
         }

         if (SRPConfigWorld.originActivated) {
            ParasiteEventWorld.setOriginInHealth(this.level, this.blockPosition(), (int)((double)entityLivingIn.getMaxHealth() * SRPConfigWorld.originKillMultiplier), true);
            if (SRPConfigWorld.originTriggerKill > this.level.random.nextDouble()) {
               ParasiteEventWorld.placeOriginInWorld(this.level, new BlockPos(this.getX(), this.getY(), this.getZ()), SRPConfigWorld.originHealth, SRPConfigWorld.originRadius);
            }
        }
        if (entityLivingIn.hasEffect(SRPPotions.COTH_E.get()) && SRPConfigSystems.cothConvert > this.random.nextDouble()) {
            ParasiteEventEntity.convertEntity(entityLivingIn, entityLivingIn.getPersistentData(), true, SRPConfigSystems.COTHVictimParasite);
        }
         if (this.hasEffect(SRPPotions.PARATE_E)) {
            int bonuss = this.getEffect(SRPPotions.PARATE_E).getAmplifier() + 1;
            if (entityLivingIn.getAttribute(Attributes.MAX_HEALTH) != null) {
               this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(this.getAttribute(Attributes.MAX_HEALTH).getBaseValue() + entityLivingIn.getAttribute(Attributes.MAX_HEALTH).getBaseValue() * SRPConfigSystems.parateMuch * (double)bonuss);
            }

            if (entityLivingIn.getAttribute(Attributes.ARMOR) != null) {
               this.getAttribute(Attributes.ARMOR).setBaseValue(this.getAttribute(Attributes.ARMOR).getBaseValue() + entityLivingIn.getAttribute(Attributes.ARMOR).getBaseValue() * SRPConfigSystems.parateMuch * (double)bonuss);
            }

            if (entityLivingIn.getAttribute(Attributes.ATTACK_DAMAGE) != null) {
               this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(this.getAttribute(Attributes.ATTACK_DAMAGE).getBaseValue() + entityLivingIn.getAttribute(Attributes.ATTACK_DAMAGE).getBaseValue() * SRPConfigSystems.parateMuch * (double)bonuss);
            }
         }

         this.heal(entityLivingIn.getHealth() * this.geneMobHealing);
        this.setWait(10);
    }

   public boolean canBeAffected(EffectInstance potioneffectIn) {
      if (this.disloNumberEleven > 0 && potioneffectIn.getEffect().func_76398_f()) {
         return false;
      } else {
         Effect potion = potioneffectIn.getEffect();
         return potion != SRPPotions.COTH_E.get() && potion != SRPPotions.VIRA_E.get() && potion != SRPPotions.CORRO_E.get() && potion != SRPPotions.DLER_E.get() ? super.canBeAffected(potioneffectIn) : false;
      }
   }
    @Override
    public boolean startRiding(Entity entityIn, boolean force) {
        if (entityIn instanceof BoatEntity || entityIn instanceof AbstractMinecartEntity) {
            return false;
        }
        return super.startRiding(entityIn, force);
    }
    @Override
    public boolean canAttackType(EntityType<?> typeIn) {
        if (typeIn == EntityType.PLAYER) return true;
        ResourceLocation id = typeIn.getRegistryName();
        if (id == null) return true;
        String name = id.toString();
        if (name.contains("srparasites")) return false;
        return !SRPConfig.mobAttackingFull || !ParasiteEventEntity.checkName(name, SRPConfig.mobattackingBlackList, SRPConfig.mobattackingBlackListWhite);
    }
    @Override
    public CreatureAttribute getMobType() {
        return CreatureAttribute.UNDEAD;
    }
    @Override
    protected ActionResultType mobInteract(PlayerEntity player, Hand hand) {
      if (hand == Hand.MAIN_HAND && !this.level.isClientSide) {
            Item wea = player.getMainHandItem().getItem();
            if (wea == SRPItems.itemEvolve.get()) {
                this.killcount += 3.0E9D;
                return ActionResultType.SUCCESS;
            } else if (wea == SRPItems.itemDevolve.get()) {
                this.canChangeVariant = true;
                this.die(DamageSource.GENERIC);
                this.remove();
                return ActionResultType.SUCCESS;
            } else if (wea == SRPItems.itemVariant.get() && this.level instanceof IServerWorld) {
            this.cycleManualVariant();
         }

         return super.mobInteract(player, hand);
      } else {
         return super.mobInteract(player, hand);
                this.finalizeSpawn((IServerWorld) this.level, this.level.getCurrentDifficultyAt(this.blockPosition()), SpawnReason.SPAWN_EGG, null, null);
                return ActionResultType.SUCCESS;
            }
        }

   public void setTarget(@Nullable LivingEntity entitylivingbaseIn) {
      if (entitylivingbaseIn instanceof PlayerEntity && entitylivingbaseIn.hasEffect(SRPPotions.THE_SIGN_E)) {
         super.setTarget((LivingEntity)null);
      } else if (this.targetNewCool <= 0 || entitylivingbaseIn == null) {
         super.setTarget(entitylivingbaseIn);
         if (entitylivingbaseIn != null && entitylivingbaseIn != this.last) {
            this.doLast(entitylivingbaseIn);
            this.last = entitylivingbaseIn;
         }

      }
   }

   public void setAttackTarget(@Nullable LivingEntity entitylivingbaseIn, int negative) {
      this.setTarget(entitylivingbaseIn);
      this.targetNewCool = negative;
   }

   protected void doLast(LivingEntity entitylivingbaseIn) {
      if (entitylivingbaseIn != null) {
         SRPWorldData data = SRPWorldData.get(this.level);
         if (data != null) {
            if (data.nearestInfectionPosition(false, this.blockPosition()) != null) {
               entitylivingbaseIn.addEffect(new EffectInstance(SRPPotions.SPOT_E, 1200, 0, false, false));
               if (SRPConfigSystems.useOneMind) {
                  ParasiteEventEntity.alertOthers(this, entitylivingbaseIn, this.level, 7);
               }

            }
         }
      }
   }
    public int canBeStored() { return this.canBeStored; }
    public int getSelfeState() { return this.entityData.get(SELFE); }
    public void setSelfeState(int state) { this.entityData.set(SELFE, state); }
    public float getMiniDamage() { return this.MiniDamage; }
    public int getLLeap() { return this.liquidLeap; }
    public void setWorkTask(boolean in) { this.canWorkTask = in; }
    public boolean shouldWorkTask() { return this.canWorkTask; }
    public void setParasiteToFollow(@Nullable EntityParasiteBase in) {
        this.owner = in;
    }
    @Nullable
    public EntityParasiteBase getParasiteFollowing() {
        if (this.owner != null) {
            if (this.owner.isAlive()) return this.owner;
            this.setParasiteToFollow(null);
        }
        return null;
    }
    public void SetRooter(@Nullable EntityParasiteBase in) {
        this.notOwner = in;
    }
    @Nullable
    public EntityParasiteBase getRooter() {
        if (this.notOwner != null) {
            if (this.notOwner.isAlive()) return this.notOwner;
            this.SetRooter(null);
        }
        return null;
    }
    public byte getParasiteStatus() { return this.entityData.get(SPECIAL); }
    public void setParasiteStatus(int state) { this.entityData.set(SPECIAL, (byte) state); }
    public void setWait(int in) { this.waitInt = in; }
    public int getWait() { return this.waitInt; }
    public void resetIdleTime() { this.noActionTime = 0; }
    public byte getPhaseCreated() { return this.phaseCreated; }

   public byte getLevelCreated() {
      return this.levelCreated;
   }
    public int getSkin() { return this.entityData.get(SKIN).intValue(); }

   public int getMaxManualVariants() {
      return 10;
   }

   public void cycleManualVariant() {
      this.canChangeVariant = true;
      int next = this.getSkin() + 1;
      if (next >= this.getMaxManualVariants()) {
         next = 0;
      }

      this.setSkin(next);
      this.canChangeVariant = false;
   }
    public boolean getColdL() { return this.entityData.get(COLD_L); }

   public boolean getDislo15() {
      return (Boolean)this.entityData.get(DISLO15);
   }

   public void setDislo15(boolean in) {
      this.entityData.set(DISLO15, in);
   }

   public void setSkin(int texture) {
      if (this.getSkin() != 120 || this.canChangeVariant) {
         this.entityData.set(SKIN, (byte)texture);
      }
   }
    public int getCCDeathValue() { return this.oneMindDeathValue; }
    public void setAttackCooldownAni(int i) { this.attackCooldown = i; }
    public int getAttackCooldownAni() { return this.attackCooldown; }
    public void setKillC(double i) { this.killcount = i; }
    public double getKillC() { return this.killcount; }
    public byte getParasiteType() { return this.type; }

   public void func_70642_aH() {
      if (!(Boolean)this.entityData.get(DISLO15)) {
         super.func_70642_aH();
      }
   }

   public void die(DamageSource cause) {
      super.die(cause);
      if (!this.level.isClientSide) {
         if (this.onDeathDislo(cause)) {
            return;
         }

         this.spawnCyst();
         ParasiteEventEntity.spawnBeckon(this.level, cause, this);
         ParasiteEventEntity.leaveScent(this.level, cause, this);
         ParasiteEventWorld.setOriginInHealth(this.level, this.blockPosition(), (int)(-((double)this.getMaxHealth() * SRPConfigWorld.originParasiteDeath)), true);
         if (SRPConfigSystems.useEvolution && !this.hasEffect(SRPPotions.DEBAR_E.get())) {
            SRPSaveData.get(this.level).setTotalKills(SRPSaveData.getDimId(this.level), -this.valueEvDeath, true, this.level, false, 18);
         }

         if (cause.getEntity() != null && cause.getEntity() instanceof PlayerEntity) {
            this.checkWeapon((PlayerEntity)cause.getEntity());
         }
      }

   }

   protected boolean onDeathDislo(DamageSource cause) {
      ParasiteEventWorld.setDisloWorldPhase(this.level, SRPAttributes.EVENTPARADEATH, SRPConfigSystems.chanceEventParaDeath, 0, (BlockPos)null);
      SRPSaveData data = SRPSaveData.get(this.level);
      if (this.disloNumberTwo) {
         int count = data.getCurrentCode(SRPSaveData.getDimId(this.level), 2);
         if (count >= 1 && cause.getEntity() instanceof LivingEntity) {
            count = (int)((float)count + this.getMaxHealth());
            int furaa = data.getCurrentCodeDuration(SRPSaveData.getDimId(this.level), 2);
            SRPPotions.applyStackPotion(SRPPotions.JUGG_E, (LivingEntity)cause.getEntity(), furaa * 20 + 50, 1);
            data.setCurrentCode(SRPSaveData.getDimId(this.level), 2, count, furaa, (World)null, false, 0);
         }
      }

      if (this.disloNumberSeven) {
         int count = data.getCurrentCode(SRPSaveData.getDimId(this.level), 7);
         if (count >= 1) {
            AxisAlignedBB axisalignedbb = (new AxisAlignedBB(this.getX(), this.getY(), this.getZ(), this.getX() + (double)1.0F, this.getY() + (double)1.0F, this.getZ() + (double)1.0F)).inflate((double)7.0F);

            for(EntityParasiteBase mob : this.level.getEntitiesOfClass(EntityParasiteBase.class, axisalignedbb)) {
               mob.heal((float)count);
            }

            this.playSound(SRPSounds.RATHOL_BOOM.get(), 0.2F, 0.7F);
            this.particleStatus((byte)7);
         }
      }

      if (this.disloNumberEight) {
         int count = data.getCurrentCode(SRPSaveData.getDimId(this.level), 8);
         if (count >= 1) {
            AxisAlignedBB axisalignedbb = (new AxisAlignedBB(this.getX(), this.getY(), this.getZ(), this.getX() + (double)1.0F, this.getY() + (double)1.0F, this.getZ() + (double)1.0F)).inflate((double)7.0F);

            for(LivingEntity mob : this.level.getEntitiesOfClass(LivingEntity.class, axisalignedbb)) {
               if (!(mob instanceof EntityParasiteBase)) {
                  mob.hurt(DamageSource.mobAttack(this), (float)count);
               }
            }
         }

         this.playSound(SRPSounds.RATHOL_BOOM.get(), 0.2F, 0.7F);
         this.particleStatus((byte)7);
      }

      if (this.disloNumberNine) {
         int count = data.getCurrentCode(SRPSaveData.getDimId(this.level), 9);
         if (count >= 1) {
            AxisAlignedBB axisalignedbb = (new AxisAlignedBB(this.getX(), this.getY(), this.getZ(), this.getX() + (double)1.0F, this.getY() + (double)1.0F, this.getZ() + (double)1.0F)).inflate((double)7.0F);

            for(PlayerEntity mob : this.level.getEntitiesOfClass(PlayerEntity.class, axisalignedbb)) {
               mob.causeFoodExhaustion((float)count);
            }
         }

         this.playSound(SRPSounds.RATHOL_BOOM.get(), 0.2F, 0.7F);
         this.particleStatus((byte)7);
      }

      if (this.disloNumberEighteen && data.getCurrentCode(SRPSaveData.getDimId(this.level), 18) >= 1) {
         this.xpReward = 0;
      }

      return false;
   }
    private void checkWeapon(PlayerEntity playerIn) {
        if (SRPConfigSystems.useScent) {
         if (this.getLevelCreated() >= SRPConfigSystems.deveScentUse) {
            Item ga = playerIn.getMainHandItem().getItem();
            if ((ga instanceof WeaponToolMeleeBase || ga instanceof WeaponToolRangeBase) && this.random.nextInt(10) == 0) {
                playerIn.addEffect(new EffectInstance(SRPPotions.PREY_E.get(), 600, 0, false, false));
            }
        }
    }
   }
    @Override
    protected void tickDeath() {
        if (this.canModRender == 1) {
            if (this.madeRng == 0) {
                this.setSelfeState(1);
                this.setParasiteStatus(6);
                this.dyingBurst(true, 1);
            } else {
                this.onDeathUpdateOG();
            }
        } else if (this.canModRender == 2) {
            if (this.madeRng == 0) {
                this.selfExplode();
                this.OnDeathHelper();
            } else {
                this.onDeathUpdateOG();
            }
        } else {
            this.onDeathUpdateOG();
        }
    }
    protected void onDeathUpdateOG() {
        ++this.deathTime;
        if (this.deathTime == 20) {
            if (!this.level.isClientSide && (this.lastHurtByPlayerTime > 0 || this.isAlwaysExperienceDropper()) && !this.hasEffect(SRPPotions.DEBAR_E.get())) {
                boolean allowXp = !SRPConfigSystems.useEvolution
                        || SRPConfigSystems.evolutionPArasitesWithoutXP > SRPSaveData.get(this.level).getEvolutionPhase(SRPSaveData.getDimId(this.level));
                if (allowXp) {
                    int i = this.getExperienceReward(this.lastHurtByPlayer);
                    i = ForgeEventFactory.getExperienceDrop(this, this.lastHurtByPlayer, i);
                    while (i > 0) {
                        int j = ExperienceOrbEntity.getExperienceValue(i);
                        i -= j;
                        this.level.addFreshEntity(new ExperienceOrbEntity(this.level, this.getX(), this.getY(), this.getZ(), j));
                    }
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
    protected void dyingBurst(boolean fromDeath, int value) {
        int i = this.getSelfeState();
        this.timeSinceIgnited += i * value;
        if (0 > this.timeSinceIgnited) {
            this.timeSinceIgnited = 0;
        }
        if (this.timeSinceIgnited >= this.fuseTime) {
            this.timeSinceIgnited = this.fuseTime;
            this.selfExplode();
            if (fromDeath) {
                this.OnDeathHelper();
            }
        }
    }
    public void OnDeathHelper() {
        if (!this.level.isClientSide && (this.lastHurtByPlayerTime > 0 || this.isAlwaysExperienceDropper())) {
            int i = this.getExperienceReward(this.lastHurtByPlayer);
            i = ForgeEventFactory.getExperienceDrop(this, this.lastHurtByPlayer, i);
            while (i > 0) {
                int j = ExperienceOrbEntity.getExperienceValue(i);
                i -= j;
                this.level.addFreshEntity(new ExperienceOrbEntity(this.level, this.getX(), this.getY(), this.getZ(), j));
            }
        }
    }

   protected void selfExplode() {
      if (this.level.isClientSide) {
         this.spawnEffectsGore();
      }

      if (!this.level.isClientSide) {
         this.spawnGore();
         this.playSound(SRPSounds.MOBEXPLOTION.get(), 1.0F, 1.0F);
         this.dead = true;
         this.remove();
         EntityToxicCloud entityareaeffectcloud = new EntityToxicCloud(this.level, this.getX(), this.getY(), this.getZ());
         entityareaeffectcloud.setRadius(this.orbHeight * 1.5F, 0.5F);
         entityareaeffectcloud.setWaitTime(10);
         entityareaeffectcloud.setDuration(entityareaeffectcloud.getDuration() / 2);
         entityareaeffectcloud.setRadiusPerTick(-entityareaeffectcloud.getRadius() / (float)entityareaeffectcloud.getDuration());
         entityareaeffectcloud.addEffect(new EffectInstance(Effects.POISON, 300, 0));
         entityareaeffectcloud.addEffect(new EffectInstance(SRPPotions.COTH_E.get(), 3600, 0, false, false));
         this.level.addFreshEntity(entityareaeffectcloud);
      }

   }
    protected void spawnGore() {
    }

   public boolean checkSpawnRules() {
      if (SRPConfigSystems.useEvolution) {
         if (this.phaseCreated >= SRPConfigSystems.evolutionSpawningIgnoreSunlight || this.phaseCreated == -1 && SRPConfigSystems.phaseLightlessMinusOne) {
            BlockState iblockstate = this.level.getBlockState((new BlockPos(this)).below());
            return iblockstate.isValidSpawn(this) && this.level.getDifficulty() != Difficulty.PEACEFUL && this.isValidLightLevelTwo() && SRPConfig.spawnDays <= (int)this.level.getGameTime();
         } else {
            BlockState iblockstate = this.level.getBlockState((new BlockPos(this)).below());
            return iblockstate.isValidSpawn(this) && this.level.getDifficulty() != Difficulty.PEACEFUL && this.isValidLightLevelOne() && SRPConfig.spawnDays <= (int)this.level.getGameTime();
         }
      } else if (SRPConfig.ignoreL) {
         BlockState iblockstate = this.level.getBlockState((new BlockPos(this)).below());
         return iblockstate.isValidSpawn(this) && this.level.getDifficulty() != Difficulty.PEACEFUL && this.isValidLightLevelTwo() && SRPConfig.spawnDays <= (int)this.level.getGameTime();
      } else {
         BlockState iblockstate = this.level.getBlockState((new BlockPos(this)).below());
         return iblockstate.isValidSpawn(this) && this.level.getDifficulty() != Difficulty.PEACEFUL && this.isValidLightLevelOne() && SRPConfig.spawnDays <= (int)this.level.getGameTime();
      }
   }
    @Override
    public void checkDespawn() {
        Event.Result result;
        if (this.isPersistenceRequired()) {
            this.noActionTime = 0;
        } else if ((this.noActionTime & 31) == 31 && (result = ForgeEventFactory.canEntityDespawn(this)) != Event.Result.DEFAULT) {
            if (result == Event.Result.DENY) {
                this.noActionTime = 0;
            } else {
                this.spawnCyst();
                this.storeBefDes();
                this.remove();
            }
        } else {
            PlayerEntity entity = this.level.getNearestPlayer(this, -1.0D);
            if (entity != null) {
                double d3 = entity.distanceToSqr(this);
                if (this.removeWhenFarAway(d3) && d3 > 16384.0D) {
                    this.spawnCyst();
                    this.storeBefDes();
                    this.remove();
                }
                if (this.noActionTime > 600 && this.random.nextInt(800) == 0 && d3 > 1024.0D && this.removeWhenFarAway(d3)) {
                    this.spawnCyst();
                    this.storeBefDes();
                    this.remove();
                } else if (1024.0D > d3) {
                    this.noActionTime = 0;
                }
            }
        }
    }

   public void reduceIdleChance(int chance, int amount) {
      if (this.random.nextInt(chance) == 0) {
         this.noActionTime -= amount;
      }

   }
    protected void storeBefDes() {
        if (!this.level.isClientSide && this.dodFatherID != 0) {
            Entity parent = this.level.getEntity(this.dodFatherID);
            if (parent instanceof EntityPDispatcher) {
                ((EntityPDispatcher) parent).storeParasite(this);
            }
        }
    }

   protected boolean isValidLightLevelOne() {
      if (this.level.getBiome(this.blockPosition()) instanceof BiomeParasiteBase) {
         return this.isValidLightLevelTwo();
      } else {
         BlockPos blockpos = new BlockPos(this.getX(), this.getBoundingBox().minY, this.getZ());
         if (this.level.getBrightness(LightType.SKY, blockpos) > this.random.nextInt(32)) {
            return false;
         } else {
            int i = this.level.getMaxLocalRawBrightness(blockpos);
            if (this.level.func_72911_I()) {
               int j = this.level.func_175657_ab();
               this.level.func_175692_b(10);
               i = this.level.getMaxLocalRawBrightness(blockpos);
               this.level.func_175692_b(j);
            }

            return i <= this.random.nextInt(8) && this.getWalkTargetValue(new BlockPos(this.getX(), this.getBoundingBox().minY, this.getZ())) >= 0.0F;
         }
      }
   }
    protected boolean isValidLightLevelTwo() {
        BlockPos blockpos = new BlockPos(this.getX(), this.getBoundingBox().minY, this.getZ());
        int light = this.level.getBrightness(LightType.BLOCK, blockpos);
        if (light <= this.random.nextInt(1000) && light <= 7) {
            return this.random.nextInt(8) == 0;
        }
        return false;
    }

   public void lookAt(Entity in) {
      this.lookAt(in.getX(), in.getY(), in.getZ());
   }

   public void lookAt(double x, double y, double z) {
      double dx = x - this.getX();
      double dy = y - (this.getY() + (double)this.getStandingEyeHeight());
      double dz = z - this.getZ();
      double yaw = Math.atan2(dz, dx) * (180D / Math.PI) - (double)90.0F;
      double distance = Math.sqrt(dx * dx + dz * dz);
      double pitch = -Math.atan2(dy, distance) * (180D / Math.PI);
      this.yRot = (float)yaw;
      this.xRot = (float)pitch;
   }

   private boolean isInParasiteBiome() {
      return this.random.nextInt(8) == 0 && this.level.getBiome(this.blockPosition()) instanceof BiomeParasiteBase;
   }
    @Nullable
    @Override
    public ILivingEntityData finalizeSpawn(IServerWorld worldIn, DifficultyInstance difficultyIn, SpawnReason reason, @Nullable ILivingEntityData spawnDataIn, @Nullable CompoundNBT dataTag) {
        ILivingEntityData floo = super.finalizeSpawn(worldIn, difficultyIn, reason, spawnDataIn, dataTag);
      if (SRPConfigSystems.useEvolution && !this.level.isClientSide) {
            this.phaseCreated = SRPSaveData.get(this.level).getEvolutionPhase(SRPSaveData.getDimId(this.level));
            if (this.phaseCreated >= SRPConfigSystems.evolutionParasiteStatIncrease) {
                double mult = 1.0F + SRPConfigSystems.evolutionParasiteStatIncreaseValue;
                ModifiableAttributeInstance hp = this.getAttribute(Attributes.MAX_HEALTH);
                if (hp != null) {
                    hp.setBaseValue(hp.getBaseValue() * mult);
                    this.setHealth((float) hp.getBaseValue());
                }
                ModifiableAttributeInstance armor = this.getAttribute(Attributes.ARMOR);
                if (armor != null) armor.setBaseValue(armor.getBaseValue() * mult);
                ModifiableAttributeInstance dmg = this.getAttribute(Attributes.ATTACK_DAMAGE);
                if (dmg != null) dmg.setBaseValue(dmg.getBaseValue() * mult);
            }
        }
        return floo;
    }
    protected boolean applyColdBiome() {
        Biome c = this.level.getBiome(this.blockPosition());
      if (c == null) {
         return false;
      } else if (this.isBiomeBlacklistedForFrozen(c)) {
         return false;
      } else if (!(c.getTemperature(this.blockPosition()) <= (float)SRPConfigWorld.frozenVariantTempThreshold) && !c.getPrecipitation() && !this.canChangeVariant) {
            this.setSkin(120);
            ModifiableAttributeInstance spd = this.getAttribute(Attributes.MOVEMENT_SPEED);
            if (spd != null) spd.setBaseValue(spd.getBaseValue() * 0.6D);
            ModifiableAttributeInstance dmg = this.getAttribute(Attributes.ATTACK_DAMAGE);
            if (dmg != null) dmg.setBaseValue(dmg.getBaseValue() * 1.4D);
            ModifiableAttributeInstance flw = this.getAttribute(Attributes.FOLLOW_RANGE);
            if (flw != null) flw.setBaseValue(flw.getBaseValue() * 1.3D);
            return true;
        }
        return false;
    }

   private boolean isBiomeBlacklistedForFrozen(Biome biome) {
      if (biome != null && biome.getRegistryName() != null) {
         String biomeKey = biome.getRegistryName().toString();

         for(String raw : SRPConfigWorld.frozenVariantBiomeBlacklist) {
            if (raw != null && !raw.isEmpty() && biomeKey.equalsIgnoreCase(raw.trim())) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }
    @Override
    public void addAdditionalSaveData(CompoundNBT compound) {
        super.addAdditionalSaveData(compound);
      compound.putBoolean("dsltwo", this.disloNumberTwo);
      compound.putBoolean("dslthree", this.disloNumberThree);
      compound.putBoolean("dslfour", this.disloNumberFour);
      compound.putBoolean("dslsix", this.disloNumberSix);
      compound.putBoolean("dslseven", this.disloNumberSeven);
      compound.putBoolean("dsleight", this.disloNumberEight);
      compound.putBoolean("dslnine", this.disloNumberNine);
      compound.putInt("dsleleven", this.disloNumberEleven);
      compound.putInt("dslfifteen", this.disloNumberFifteen);
      compound.putBoolean("dslfifteenb", (Boolean)this.entityData.get(DISLO15));
      compound.putInt("dslsixteen", this.disloNumberSixteen);
      compound.putInt("dslseventeen", this.disloNumberSeventeen);
      compound.putBoolean("dsleighteen", this.disloNumberEighteen);
      compound.putInt("dslnineteen", this.disloNumberNineteen);
      compound.putDouble("dslnineteenv", this.disloNumberNineteenValue);
      compound.putBoolean("dsltyone", this.disloNumberTwentyone);
      compound.putBoolean("dsltytwo", this.disloNumberTwentytwo);
        compound.putInt("parasitetype", this.getSkin());
        compound.putBoolean("parasitedespawn", this.canD);
        compound.putFloat("parasitekills", (float) this.getKillC());
        compound.putBoolean("parasitecolob", this.getApplyColonyB());
        compound.putBoolean("parasitecoldl", this.entityData.get(COLD_L));
        compound.putByte("phasecreat", this.phaseCreated);
      compound.putByte("levelcreat", this.levelCreated);
      compound.putByte("paragener", this.paraGeneration);
        if (this.inbBlockName.size() == this.inbBlockNumber.size()) {
            ListNBT allResS = new ListNBT();
            ListNBT allResI = new ListNBT();
            for (int i = 0; i < this.inbBlockName.size(); ++i) {
                CompoundNBT resT = new CompoundNBT();
                resT.putString("blocks" + i, this.inbBlockName.get(i));
                allResS.add(resT);
                CompoundNBT resU = new CompoundNBT();
                resU.putInt("blocki" + i, this.inbBlockNumber.get(i));
                allResI.add(resU);
            }
            compound.put("srpinvblocksname", allResS);
            compound.put("srpinvblocksnumber", allResI);
        }
    }
    @Override
    public void readAdditionalSaveData(CompoundNBT compound) {
        super.readAdditionalSaveData(compound);
      if (compound.contains("dsltwo", 99)) {
         this.disloNumberTwo = compound.getBoolean("dsltwo");
      }

      if (compound.contains("dslthree", 99)) {
         this.disloNumberThree = compound.getBoolean("dslthree");
      }

      if (compound.contains("dslfour", 99)) {
         this.disloNumberFour = compound.getBoolean("dslfour");
      }

      if (compound.contains("dslsix", 99)) {
         this.disloNumberSix = compound.getBoolean("dslsix");
      }

      if (compound.contains("dslseven", 99)) {
         this.disloNumberSeven = compound.getBoolean("dslseven");
      }

      if (compound.contains("dsleight", 99)) {
         this.disloNumberEight = compound.getBoolean("dsleight");
      }

      if (compound.contains("dslnine", 99)) {
         this.disloNumberNine = compound.getBoolean("dslnine");
      }

      if (compound.contains("dsleleven", 99)) {
         this.disloNumberEleven = compound.getInt("dsleleven");
      }

      if (compound.contains("dslfifteen", 99)) {
         this.disloNumberFifteen = compound.getInt("dslfifteen");
      }

      if (compound.contains("dslfifteenb", 99)) {
         this.entityData.set(DISLO15, compound.getBoolean("dslfifteenb"));
      }

      if (compound.contains("dslsixteen", 99)) {
         this.disloNumberSixteen = compound.getInt("dslsixteen");
      }

      if (compound.contains("dslseventeen", 99)) {
         this.disloNumberSeventeen = compound.getInt("dslseventeen");
      }

      if (compound.contains("dsleighteen", 99)) {
         this.disloNumberEighteen = compound.getBoolean("dsleighteen");
      }

      if (compound.contains("dslnineteen", 99)) {
         this.disloNumberNineteen = compound.getInt("dslnineteen");
      }

      if (compound.contains("dslnineteenv", 99)) {
         this.disloNumberNineteenValue = compound.getDouble("dslnineteenv");
      }

      if (compound.contains("dsltyone", 99)) {
         this.disloNumberTwentyone = compound.getBoolean("dsltyone");
      }

      if (compound.contains("dsltytwo", 99)) {
         this.disloNumberTwentytwo = compound.getBoolean("dsltytwo");
      }
      if (compound.contains("levelcreat", 99)) {
         this.levelCreated = compound.getByte("levelcreat");
      }

      if (compound.contains("paragener", 99)) {
         this.paraGeneration = compound.getByte("paragener");
      }
        if (compound.contains("parasitetype")) this.setSkin(compound.getInt("parasitetype"));
        if (compound.contains("parasitedespawn")) this.cannotDespawn(compound.getBoolean("parasitedespawn"));
        if (compound.contains("parasitekills")) this.setKillC(compound.getFloat("parasitekills"));
        if (compound.contains("parasitecolob")) this.setApplyColonyB(compound.getBoolean("parasitecolob"));
        if (compound.contains("parasitecoldl")) this.entityData.set(COLD_L, compound.getBoolean("parasitecoldl"));
        if (compound.contains("phasecreat")) this.phaseCreated = compound.getByte("phasecreat");
        if (compound.contains("srpinvblocksname")) {
            ListNBT allResS = compound.getList("srpinvblocksname", 10);
            ListNBT allResI = compound.getList("srpinvblocksnumber", 10);
            if (allResS.size() == allResI.size()) {
                for (int i = 0; i < allResS.size(); ++i) {
                    this.inbBlockName.add(i, allResS.getCompound(i).getString("blocks" + i));
                    this.inbBlockNumber.add(i, allResI.getCompound(i).getInt("blocki" + i));
                }
            }
        }
    }
    public void particleStatus(byte id) {
        this.level.broadcastEntityEvent(this, id);
    }
    @OnlyIn(Dist.CLIENT)
    protected void spawnEffectsGore() {
    }

   @OnlyIn(Dist.CLIENT)
   public void handleEntityEvent(byte id) {
      switch (id) {
         case 5:
            for(int i = 0; i <= 10; ++i) {
               this.spawnParticles(SRPEnumParticle.RHAPPY, 0, 0, 0);
            }
            break;
         case 6:
            for(int i = 0; i <= 10; ++i) {
               this.spawnParticles(SRPEnumParticle.GCLOUD, 127, 0, 0);
            }
            break;
         case 7:
            for(int i = 0; i <= 10; ++i) {
               this.spawnParticles(ParticleTypes.EXPLOSION_LARGE);
            }
            break;
         case 8:
            for(int i = 0; i <= 10; ++i) {
               this.spawnParticles(SRPEnumParticle.BIOMASS, 0, 0, 0);
            }
            break;
         case 9:
         case 14:
         case 15:
         case 16:
         case 17:
         case 18:
         case 19:
         case 20:
         case 21:
         case 22:
         case 23:
         case 24:
         case 25:
         case 26:
         case 27:
         case 28:
         case 29:
         case 30:
         case 31:
         case 32:
         case 33:
         case 34:
         case 35:
         case 36:
         case 37:
         case 38:
         case 39:
         case 41:
         case 42:
         case 44:
         case 45:
         case 46:
         case 47:
         case 48:
         case 49:
         case 50:
         default:
            super.handleEntityEvent(id);
            break;
         case 10:
            for(int i = 0; i <= 40; ++i) {
               this.spawnParticles(ParticleTypes.CRIT_MAGIC);
            }
            break;
         case 11:
            for(int i = 0; i <= 10; ++i) {
               this.spawnParticles(SRPEnumParticle.GCLOUD, 0, 0, 0);
            }
            break;
         case 12:
            for(int i = 0; i <= 10; ++i) {
               this.spawnParticles(SRPEnumParticle.GCLOUD, 0, 0, 0);
            }
            break;
         case 13:
            for(int i = 0; i <= 10; ++i) {
               this.spawnParticles(SRPEnumParticle.GSPLASH, 4, -1, -1);
            }
            break;
         case 40:
            this.madeRng = 0;
            break;
         case 43:
            int iddd = Block.getId(this.level.getBlockState((new BlockPos(this.getX(), this.getY(), this.getZ())).below()));

            for(int i = 0; i <= 10; ++i) {
               this.level.addParticle(ParticleTypes.BLOCK_CRACK, this.getX() + (double)(this.random.nextFloat() * this.orbHeight * 2.0F) - (double)this.orbHeight, this.getY(), this.getZ() + (double)(this.random.nextFloat() * this.orbHeight * 2.0F) - (double)this.orbHeight, this.random.nextGaussian() * 0.02, this.random.nextGaussian() * 0.02, this.random.nextGaussian() * 0.02, new int[]{iddd});
            }
            break;
         case 51:
            for(int i = 0; i <= 60; ++i) {
               if (i % 4 == 0) {
                  this.spawnParticles(SRPEnumParticle.GCLOUD, 150, 0, 0);
               }

               if (i % 5 == 0) {
                  this.spawnParticles(SRPEnumParticle.GSPLASH, 2, -1, -1);
               }
            }
            break;
         case 52:
            for(int i = 0; i <= 80; ++i) {
               if (i % 3 == 0) {
                  this.spawnParticles(SRPEnumParticle.GCLOUD, 200, 200, 0);
               }

               if (i % 5 == 0) {
                  this.spawnParticles(SRPEnumParticle.GSPLASH, 3, -1, -1);
               }
            }
      }

   }
    @OnlyIn(Dist.CLIENT)
    public void spawnParticles(IParticleData particleType) {
        this.level.addParticle(particleType,
                this.getRandomX(1.0D),
                this.getY() + 0.5D + (double) (this.random.nextFloat() * this.getBbHeight()),
                this.getRandomZ(1.0D),
                this.random.nextGaussian() * 0.02D,
                this.random.nextGaussian() * 0.02D,
                this.random.nextGaussian() * 0.02D);
    }

    public void spawnParticles(SRPEnumParticle particle, int r, int g, int b) {
        if (this.level.isClientSide) {
            double d0 = this.getX() + (this.random.nextDouble() - 0.5D) * (double) this.getBbWidth();
            double d1 = this.getY() + this.random.nextDouble() * (double) this.getBbHeight();
            double d2 = this.getZ() + (this.random.nextDouble() - 0.5D) * (double) this.getBbWidth();
            ParticleSpawner.spawnParticle(particle, d0, d1, d2, 0.0D, 0.0D, 0.0D, r, g, b);
        }
    }

    public void spawnParticlesGoreBox(SRPEnumParticle particle, int r, int g, int b, double speed, double yOffset) {
        if (this.level.isClientSide) {
            double d0 = this.getX() + (this.random.nextDouble() - 0.5D) * (double) this.getBbWidth();
            double d1 = this.getY() + this.random.nextDouble() * (double) this.getBbHeight() + yOffset;
            double d2 = this.getZ() + (this.random.nextDouble() - 0.5D) * (double) this.getBbWidth();
            double vx = (this.random.nextDouble() - 0.5D) * speed;
            double vy = this.random.nextDouble() * speed;
            double vz = (this.random.nextDouble() - 0.5D) * speed;
            ParticleSpawner.spawnParticle(particle, d0, d1, d2, vx, vy, vz, r, g, b);
        }
    }

   @OnlyIn(Dist.CLIENT)
   public void spawnParticles(ParticleTypes particleType, double d0, double d1, double d2, double d3, double d4, double d5) {
      this.level.addParticle(particleType, d0, d1, d2, d3, d4, d5, new int[0]);
   }

    public void spawnParticlesGore(SRPEnumParticle particle, int r, int g, int b) {
        if (this.level.isClientSide) {
            double d0 = this.getX() + (double) (this.random.nextFloat() * this.getBbWidth() * 2.0F) - (double) this.getBbWidth();
            double d1 = this.getY() + 0.5D + (double) (this.random.nextFloat() * this.getBbHeight());
            double d2 = this.getZ() + (double) (this.random.nextFloat() * this.getBbWidth() * 2.0F) - (double) this.getBbWidth();
            double vx = this.random.nextGaussian() * 0.02D;
            double vy = this.random.nextGaussian() * 0.02D;
            double vz = this.random.nextGaussian() * 0.02D;
            ParticleSpawner.spawnParticle(particle, d0, d1, d2, vx, vy, vz, r, g, b);
        }
    }

    public void spawnParticlesGore(SRPEnumParticle particle, int r, int g, int b, double speed, double yOffset) {
        this.spawnParticlesGoreBox(particle, r, g, b, speed, yOffset);
    }

    public void spawnParticlesGoreMouth(SRPEnumParticle particle, int r, int g, int b, double speed, double yOffset) {
        this.spawnParticlesGoreBox(particle, r, g, b, speed, yOffset);
    }

    public void spawnParticles(SRPEnumParticle particle, int r, int g, int b, double x, double y, double z, double vx, double vy, double vz) {
        if (this.level.isClientSide) {
            ParticleSpawner.spawnParticle(particle, x, y, z, vx, vy, vz, r, g, b);
        }
    }
    @OnlyIn(Dist.CLIENT)
    public float getSelfeFlashIntensity(float partialTicks) {
        return ((float) this.lastActiveTime + (float) (this.timeSinceIgnited - this.lastActiveTime) * partialTicks) / (float) (this.fuseTime - 2);
    }
    @OnlyIn(Dist.CLIENT)
    public boolean isSwingingArms() { return false; }
    @OnlyIn(Dist.CLIENT)
    public float getscale(float partialTicks) { return 0.0F; }
    @OnlyIn(Dist.CLIENT)
    public boolean getStillAni() { return this.still; }
    @OnlyIn(Dist.CLIENT)
    public float getAniTick() { return this.aniticks; }
    public void doSpecialSkill(byte id) {
        switch (id) {
            case 13: this.skillBreakBlocks(); break;
            case 14: this.skillLeap(); break;
            default: break;
        }
    }
    public boolean getFinished(byte attID) {
        switch (attID) {
            case 13: return this.SkillBGflag;
            case 14: return this.SkillLeapFlag;
            default: return false;
        }
    }
    public void setFinished(byte attID, boolean in) {
        switch (attID) {
            case 13: this.SkillBGflag = in; break;
            case 14: this.SkillLeapFlag = in; break;
            default: break;
        }
    }
    public void setSkillBreakBlocksValues(float hardness, int heightIn, int rangeIn) {
        this.blockH = hardness;
        this.BGheight = heightIn;
        this.BGrange = rangeIn;
    }
    public float getBlockH() {
        if (this.getSkin() == 120) return this.blockH * 1.5F;
        return this.getSkin() == 7 ? this.blockH * 2.0F : this.blockH;
    }

   public void skillBreakBlocks() {
      if (!this.removed) {
         if (this.getBlockH() != 0.0F) {
            int blocksbroke = 0;
            if (ForgeEventFactory.getMobGriefingEvent(this.level, this)) {
               int i1 = MathHelper.floor(this.getY() + 0.1);
               double l1 = this.getX();
               double i2 = this.getZ();
               boolean flag = false;
               int Brangeatm = this.BGrange;
               int offsetT = 0;
               if (this.getTarget() != null) {
                  LivingEntity target = this.getTarget();
                  if (target.distanceToSqr(this.getX(), target.getY(), this.getZ()) < (double)9.0F) {
                     if (target.getY() - this.getY() < (double)-1.0F) {
                        offsetT -= 2;
                        if (!this.onGround) {
                           --offsetT;
                        }
                     } else if (target.getY() - this.getY() > (double)2.0F) {
                        ++offsetT;
                        this.BGrange = 0;
                     }
                  }
               }

               for(int k2 = -1 * this.BGrange; k2 <= this.BGrange; ++k2) {
                  for(int l2 = -1 * this.BGrange; l2 <= this.BGrange; ++l2) {
                     for(int j = 1 + offsetT; j <= this.BGheight + offsetT; ++j) {
                        double i3 = l1 + (double)k2;
                        double k = (double)(i1 + j);
                        double l = i2 + (double)l2;
                        BlockPos blockpos = new BlockPos(i3, k, l);
                        BlockState iblockstate = this.level.getBlockState(blockpos);
                        Block block = iblockstate.getBlock();
                        float bHard = iblockstate.getDestroySpeed(this.level, blockpos);
                        if (bHard <= this.getBlockH() && bHard >= 0.0F && (!(block instanceof IMetaName) || block == SRPBlocks.ParasiteCanister.get()) && block != SRPBlocks.BiomeHeart.get() && block != SRPBlocks.ColonyHeart.get() && block != SRPBlocks.ParasiteRubbleDense.get() && block != SRPBlocks.ParasiteCanisterActive.get() && block != SRPBlocks.dodN.get() && !(block instanceof FlowingFluidBlock) && !(block instanceof BlockPortal) && !(block instanceof BlockEndGateway) && !(block instanceof BlockEndPortalFrame) && iblockstate.getMaterial() != Material.field_151567_E) {
                           String name = block.getRegistryName().toString();
                           if (!this.blockException(name) && block != Blocks.AIR && block.canEntityDestroy(iblockstate, this.level, blockpos, this) && ForgeEventFactory.onEntityDestroyBlock(this, blockpos, iblockstate)) {
                              if (!SRPConfig.cystActive) {
                                 this.destroyBlockPos(blockpos, SRPConfig.doTileDrops);
                              } else {
                                 int meta = block.getValue(iblockstate);
                                 flag = this.destroyBlockPos(blockpos, false) || flag;
                                 if (SRPConfig.doTileDrops) {
                                    this.addToBlockInv(name + ";" + meta);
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
    protected boolean destroyBlockPos(BlockPos pos, boolean dropBlock) {
        BlockState blockstate = this.level.getBlockState(pos);
        if (blockstate.isAir()) return false;
        if (SRPConfig.blockParticleChance > this.random.nextDouble()) {
            this.level.levelEvent(2001, pos, Block.getId(blockstate));
        }
        if (SRPConfig.blockSoundChance > this.random.nextDouble()) {
            SoundType soundtype = blockstate.getSoundType(this.level, pos, null);
            this.level.playSound(null, pos, soundtype.getBreakSound(), SoundCategory.BLOCKS, (soundtype.getVolume() + 1.0F) / 2.0F, soundtype.getPitch() * 0.8F);
        }
        return this.level.destroyBlock(pos, dropBlock && SRPConfig.blockDropChance > this.random.nextDouble());
    }
    protected boolean blockException(String name) {
        return ParasiteEventEntity.checkName(name, SRPConfig.parasiteGriefingBlackList, SRPConfig.parasiteGriefingWhite);
    }
    public void addToBlockInv(String name) {
        for (int i = 0; i < this.inbBlockName.size(); ++i) {
            if (this.inbBlockName.get(i).equals(name) && this.inbBlockNumber.get(i) <= 64) {
                this.inbBlockNumber.set(i, this.inbBlockNumber.get(i) + 1);
                return;
            }
        }
        if (this.inbBlockName.size() >= 22) {
            this.spawnCyst();
        }
        this.inbBlockName.add(name);
        this.inbBlockNumber.add(1);
    }
    protected void spawnCyst() {
        if (!this.level.isClientSide && !this.inbBlockName.isEmpty()) {
            EntityGore gore = new EntityGore(this.level, this.getX(), this.getY() + 0.5D, this.getZ(), this, 0.0F);
            gore.setType((byte) 10);
            gore.inbBlockName.addAll(this.inbBlockName);
            gore.inbBlockNumber.addAll(this.inbBlockNumber);
            this.level.addFreshEntity(gore);
        }
        this.inbBlockName.clear();
        this.inbBlockNumber.clear();
    }
    public void setskillLeapValues(float leapY, double leapSpeed, int jumpRad) {
        this.leapMotionY = leapY;
        this.jumpSpeed = leapSpeed;
        this.jumpR = jumpRad;
    }
    protected void skillLeap() {
        if (this.leapMotionY == 0.0F) return;
        if (this.getTarget() != null && this.shouldWorkTask() && !this.hasEffect(Effects.MOVEMENT_SLOWDOWN) && this.getParasiteStatus() <= 2) {
            LivingEntity entitylivingbase = this.getTarget();
            if (this.attacking == 0) {
                ++this.attacking;
                this.targetX = entitylivingbase.getX();
                this.targetZ = entitylivingbase.getZ();
            }
        }
        if (this.attacking >= 1) {
            ++this.attacking;
            this.skillBreakBlocks();
            if (this.attacking == 2 && this.onGround) {
                this.setParasiteStatus(10);
                this.getNavigation().stop();
                double d0 = this.targetX - this.getX();
                double d1 = this.targetZ - this.getZ();
                double f = MathHelper.sqrt(d0 * d0 + d1 * d1);
                if (f > 0.001D) {
                    this.setDeltaMovement(
                            this.getDeltaMovement().x * 0.3D + (d0 / f) * this.jumpSpeed * 0.9D,
                            this.leapMotionY,
                            this.getDeltaMovement().z * 0.3D + (d1 / f) * this.jumpSpeed * 0.9D
                    );
                }
            }
            if (this.attacking > 2 && this.onGround) {
                if (this.jumpR != 0) {
                    AxisAlignedBB box = this.getBoundingBox().inflate(this.jumpR, 2.0D, this.jumpR);
                    for (LivingEntity mob : this.level.getEntitiesOfClass(LivingEntity.class, box)) {
                        if (mob != this && !(mob instanceof EntityParasiteBase)) {
                            mob.knockback(2.5F, this.getX() - mob.getX(), this.getZ() - mob.getZ());
                            this.doHurtTarget(mob);
                        }
                    }
                }
                this.setParasiteStatus(0);
                this.attacking = 0;
                if (this.type >= 31 && this.getBbHeight() > 2.0F) {
                    this.playSound(SRPSounds.HITGROUND.get(), 15.0F, 1.0F);
                }
                this.SkillLeapFlag = true;
            }
        }
    }

   public boolean func_70965_a(MultiPartEntityPart dragonPart, DamageSource source, float damage) {
      return damage > 0.0F;
   }

   public EntityParasiteBase getParent() {
      return this;
   }

   public void updateHitboxes() {
      for(EntityHitbox hb : this.hitboxes) {
         if (hb != null) {
            hb.tick();
         }
      }

   }

   public void resetHitboxes(float scale) {
      if (scale > this.prevHitboxScale) {
         this.prevHitboxScale = scale;

         for(EntityHitbox hb : this.hitboxes) {
            if (hb != null) {
               hb.resize(scale);
            }
         }
      }

   }

   private void clearHitboxes() {
      for(Entity hb : this.hitboxes) {
         if (hb != null) {
            hb.remove();
            this.level.remove(hb);
         }
      }

   }

   public void remove() {
      if (this.hitboxes != null) {
         this.clearHitboxes();
      }

      super.remove();
   }

   @Nonnull
   public World func_82194_d() {
      return this.level;
   }

   static {
      DISLO15 = EntityDataManager.defineId(EntityParasiteBase.class, DataSerializers.BOOLEAN);
      SPECIAL = EntityDataManager.defineId(EntityParasiteBase.class, DataSerializers.BYTE);
      SELFE = EntityDataManager.defineId(EntityParasiteBase.class, DataSerializers.INT);
      SKIN = EntityDataManager.defineId(EntityParasiteBase.class, DataSerializers.BYTE);
      COLD_L = EntityDataManager.defineId(EntityParasiteBase.class, DataSerializers.BOOLEAN);
   }
    class EntityAIWait extends Goal {
        public EntityAIWait() {
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK, Goal.Flag.JUMP));
        }
        @Override
        public boolean canUse() {
            return EntityParasiteBase.this.getWait() > 0;
        }
    }
   public static class EntityAIJumping extends Goal {
        private final MobEntity parent;
        private int secs;
        public EntityAIJumping(MobEntity parentIn) {
            this.parent = parentIn;
            this.setFlags(EnumSet.of(Goal.Flag.JUMP));
            if (parentIn.getNavigation() instanceof GroundPathNavigator) {
                ((GroundPathNavigator) parentIn.getNavigation()).setCanOpenDoors(true);
            } else if (parentIn.getNavigation() instanceof FlyingPathNavigator) {
                ((FlyingPathNavigator) parentIn.getNavigation()).setCanOpenDoors(true);
            }
        }
        @Override
        public boolean canUse() {
            ++this.secs;
            if (10 > this.secs) return false;
            this.secs = 0;
            LivingEntity target = this.parent.getTarget();
            if (target == null) return false;
            if (4.0D > target.distanceToSqr(this.parent.getX(), target.getY(), this.parent.getZ())
                    && target.getY() - (this.parent.getY() + (double) this.parent.getEyeHeight()) > 1.0D
                    && this.parent.isOnGround()) {
                this.parent.getNavigation().stop();
                double dd0 = target.getX() - this.parent.getX();
                double dd1 = target.getZ() - this.parent.getZ();
                float f = MathHelper.sqrt(dd0 * dd0 + dd1 * dd1);
                if (f > 0.001F) {
                    this.parent.setDeltaMovement(
                            this.parent.getDeltaMovement().x * 0.2D + (dd0 / (double) f) * 0.5D * 0.8D,
                            0.2D + (double) this.parent.getBbHeight() * 0.15D,
                            this.parent.getDeltaMovement().z * 0.2D + (dd1 / (double) f) * 0.5D * 0.8D
                    );
                }
            }
            return false;
        }
        @Override
        public void tick() {
            if (0.8F > this.parent.getRandom().nextFloat()) {
                this.parent.getJumpControl().jump();
            }
        }
    }
   protected int attackSpeedT;
}